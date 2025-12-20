package com.crowdfunding.controller;

import com.crowdfunding.dao.CampaignDAO;
import com.crowdfunding.dao.DatabaseHelper;
import com.crowdfunding.exception.AppException;
import com.crowdfunding.exception.DatabaseException;
import com.crowdfunding.model.Admin;
import com.crowdfunding.model.Campaign;
import com.crowdfunding.model.CampaignCategory;
import com.crowdfunding.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Servlet handling campaign-related operations.
 * Provides endpoints for viewing campaigns, creating campaigns, and admin
 * approval.
 * 
 * @author Crowdfunding Platform Team
 * @version 2.0
 */
@WebServlet(urlPatterns = { "/dashboard", "/campaign", "/create-campaign" })
public class CampaignServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(CampaignServlet.class);
    private CampaignDAO campaignDAO;

    @Override
    public void init() throws ServletException {
        try {
            DatabaseHelper.initialize();
            campaignDAO = new CampaignDAO();
            logger.info("CampaignServlet initialized successfully");
        } catch (DatabaseException e) {
            logger.error("Failed to initialize CampaignServlet", e);
            throw new ServletException("DB Init failed", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();

        try {
            if ("/dashboard".equals(path)) {
                handleDashboard(req, resp);
            } else if ("/campaign".equals(path)) {
                handleCampaignDetails(req, resp);
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (DatabaseException e) {
            logger.error("Error processing GET request", e);
            req.setAttribute("error", "Failed to load data. Please try again.");
            req.getRequestDispatcher("dashboard.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        User user = (User) req.getSession().getAttribute("user");

        if (user == null) {
            resp.sendRedirect("index.jsp");
            return;
        }

        try {
            if ("/create-campaign".equals(path)) {
                handleCreateCampaign(req, resp, user);
            } else if ("/campaign".equals(path) && "approve".equals(req.getParameter("action"))) {
                handleApproveCampaign(req, resp, user);
            } else {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
        } catch (AppException e) {
            logger.error("Error processing POST request", e);
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("dashboard").forward(req, resp);
        }
    }

    /**
     * Handles dashboard view - shows all campaigns.
     */
    private void handleDashboard(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException, DatabaseException {
        List<Campaign> campaigns = campaignDAO.listAll();
        req.setAttribute("campaigns", campaigns);
        req.getRequestDispatcher("dashboard.jsp").forward(req, resp);
    }

    /**
     * Handles campaign details view.
     */
    private void handleCampaignDetails(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException, DatabaseException {
        int id = Integer.parseInt(req.getParameter("id"));
        Campaign campaign = campaignDAO.getById(id);
        req.setAttribute("campaign", campaign);
        req.setAttribute("donations", campaignDAO.getDonationsForCampaign(id));
        req.getRequestDispatcher("campaign-details.jsp").forward(req, resp);
    }

    /**
     * Handles campaign creation.
     */
    private void handleCreateCampaign(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException, AppException {
        campaignDAO.create(
                req.getParameter("title"),
                req.getParameter("description"),
                Double.parseDouble(req.getParameter("goal")),
                CampaignCategory.valueOf(req.getParameter("category")),
                user.getId());
        logger.info("Campaign created by user: {}", user.getEmail());
        resp.sendRedirect("dashboard");
    }

    /**
     * Handles campaign approval (admin only).
     */
    private void handleApproveCampaign(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException, DatabaseException {
        if (user instanceof Admin) {
            int id = Integer.parseInt(req.getParameter("id"));
            ((Admin) user).approveCampaign(campaignDAO, id);
            logger.info("Campaign {} approved by admin: {}", id, user.getEmail());
            resp.sendRedirect("campaign?id=" + id);
        } else {
            logger.warn("Non-admin user attempted to approve campaign: {}", user.getEmail());
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }
}

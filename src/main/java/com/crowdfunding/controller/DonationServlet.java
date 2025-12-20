package com.crowdfunding.controller;

import com.crowdfunding.dao.CampaignDAO;
import com.crowdfunding.dao.DatabaseHelper;
import com.crowdfunding.exception.AppException;
import com.crowdfunding.exception.DatabaseException;
import com.crowdfunding.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Servlet handling donation operations.
 * Allows authenticated users to donate to campaigns.
 * 
 * @author Crowdfunding Platform Team
 * @version 2.0
 */
@WebServlet("/donate")
public class DonationServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(DonationServlet.class);
    private CampaignDAO campaignDAO;

    @Override
    public void init() throws ServletException {
        try {
            DatabaseHelper.initialize();
            campaignDAO = new CampaignDAO();
            logger.info("DonationServlet initialized successfully");
        } catch (DatabaseException e) {
            logger.error("Failed to initialize DonationServlet", e);
            throw new ServletException("DB Init failed", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");

        if (user == null) {
            resp.sendRedirect("index.jsp");
            return;
        }

        try {
            int campaignId = Integer.parseInt(req.getParameter("campaignId"));
            double amount = Double.parseDouble(req.getParameter("amount"));

            campaignDAO.addDonation(campaignId, user.getId(), amount);

            logger.info("Donation of ${} made by user {} to campaign {}",
                    amount, user.getEmail(), campaignId);

            req.getSession().setAttribute("message",
                    String.format("Thank you for your donation of $%.2f!", amount));
            resp.sendRedirect("campaign?id=" + campaignId);

        } catch (NumberFormatException e) {
            logger.warn("Invalid donation amount format", e);
            req.setAttribute("error", "Invalid amount. Please enter a valid number.");
            req.getRequestDispatcher("dashboard").forward(req, resp);
        } catch (AppException e) {
            logger.error("Donation failed", e);
            req.setAttribute("error", "Donation failed: " + e.getMessage());
            req.getRequestDispatcher("dashboard").forward(req, resp);
        }
    }
}

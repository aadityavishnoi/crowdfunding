package com.crowdfunding.controller;

import com.crowdfunding.dao.DatabaseHelper;
import com.crowdfunding.dao.UserDAO;
import com.crowdfunding.exception.AppException;
import com.crowdfunding.exception.DatabaseException;
import com.crowdfunding.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Optional;

/**
 * Servlet handling user authentication and registration.
 * Provides endpoints for login, logout, and user registration.
 * 
 * @author Crowdfunding Platform Team
 * @version 2.0
 */
@WebServlet("/auth")
public class AuthServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(AuthServlet.class);
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        try {
            DatabaseHelper.initialize();
            userDAO = new UserDAO();
            logger.info("AuthServlet initialized successfully");
        } catch (DatabaseException e) {
            logger.error("Failed to initialize AuthServlet", e);
            throw new ServletException("DB Init failed", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        try {
            if ("login".equals(action)) {
                handleLogin(req, resp);
            } else if ("register".equals(action)) {
                handleRegister(req, resp);
            } else {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
            }
        } catch (Exception e) {
            logger.error("Error processing request", e);
            req.setAttribute("error", "An error occurred. Please try again.");
            req.getRequestDispatcher("index.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("logout".equals(req.getParameter("action"))) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                User user = (User) session.getAttribute("user");
                if (user != null) {
                    logger.info("User logged out: {}", user.getEmail());
                }
                session.invalidate();
            }
            resp.sendRedirect("index.jsp");
        }
    }

    /**
     * Handles user login requests.
     */
    private void handleLogin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String email = req.getParameter("email");
            String password = req.getParameter("password");

            Optional<User> userOpt = userDAO.authenticate(email, password);

            if (userOpt.isPresent()) {
                User user = userOpt.get();
                req.getSession().setAttribute("user", user);
                logger.info("User logged in successfully: {}", email);
                resp.sendRedirect("dashboard");
            } else {
                req.setAttribute("error", "Invalid credentials");
                req.getRequestDispatcher("index.jsp").forward(req, resp);
            }
        } catch (DatabaseException e) {
            logger.error("Login failed", e);
            req.setAttribute("error", "Login failed. Please try again.");
            req.getRequestDispatcher("index.jsp").forward(req, resp);
        }
    }

    /**
     * Handles user registration requests.
     */
    private void handleRegister(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            userDAO.createUser(
                    req.getParameter("name"),
                    req.getParameter("email"),
                    req.getParameter("password"),
                    false);
            req.setAttribute("message", "Registration successful! Please login.");
            req.getRequestDispatcher("index.jsp").forward(req, resp);
        } catch (AppException e) {
            logger.warn("Registration failed: {}", e.getMessage());
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("register.jsp").forward(req, resp);
        }
    }
}

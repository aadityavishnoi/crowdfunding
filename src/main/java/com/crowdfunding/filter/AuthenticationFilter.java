package com.crowdfunding.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Authentication filter that protects routes requiring user login.
 * Redirects unauthenticated users to the login page.
 * 
 * @author Crowdfunding Platform Team
 * @version 1.0
 */
@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationFilter.class);

    // URLs that don't require authentication
    private static final List<String> PUBLIC_URLS = Arrays.asList(
            "/index.jsp",
            "/register.jsp",
            "/auth",
            "/css/",
            "/js/",
            "/images/");

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("AuthenticationFilter initialized");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI();
        String contextPath = req.getContextPath();

        // Remove context path to get the actual path
        if (path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        // Check if the path is public
        boolean isPublic = PUBLIC_URLS.stream().anyMatch(path::startsWith);

        if (isPublic) {
            // Allow access to public resources
            chain.doFilter(request, response);
        } else {
            // Check if user is logged in
            HttpSession session = req.getSession(false);
            boolean isLoggedIn = (session != null && session.getAttribute("user") != null);

            if (isLoggedIn) {
                // User is authenticated, allow access
                chain.doFilter(request, response);
            } else {
                // User is not authenticated, redirect to login
                logger.debug("Unauthorized access attempt to: {}", path);
                resp.sendRedirect(contextPath + "/index.jsp");
            }
        }
    }

    @Override
    public void destroy() {
        logger.info("AuthenticationFilter destroyed");
    }
}

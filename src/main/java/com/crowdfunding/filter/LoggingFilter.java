package com.crowdfunding.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Logging filter that logs all HTTP requests with timing information.
 * Useful for monitoring application performance and debugging.
 * 
 * @author Crowdfunding Platform Team
 * @version 1.0
 */
@WebFilter("/*")
public class LoggingFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("LoggingFilter initialized");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        long startTime = System.currentTimeMillis();

        try {
            // Continue the request
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            String method = req.getMethod();
            String uri = req.getRequestURI();
            String query = req.getQueryString();
            int status = resp.getStatus();

            String fullUri = query != null ? uri + "?" + query : uri;

            logger.info("[{}] {} - {} - {}ms", method, fullUri, status, duration);
        }
    }

    @Override
    public void destroy() {
        logger.info("LoggingFilter destroyed");
    }
}

package com.crowdfunding.dao;

import com.crowdfunding.exception.AppException;
import com.crowdfunding.exception.AuthenticationException;
import com.crowdfunding.exception.DatabaseException;
import com.crowdfunding.exception.ErrorCode;
import com.crowdfunding.factory.UserFactory;
import com.crowdfunding.model.User;
import com.crowdfunding.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for User entities.
 * Handles user authentication, creation, and retrieval operations.
 * 
 * <p>
 * This DAO uses the ConnectionPool for database access and implements
 * proper resource management with try-with-resources.
 * 
 * @author Crowdfunding Platform Team
 * @version 2.0
 */
public class UserDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);

    /**
     * Authenticates a user with email and password.
     * 
     * @param email    User's email address
     * @param password User's password (will be hashed)
     * @return Optional containing the authenticated User, or empty if
     *         authentication fails
     * @throws DatabaseException if database error occurs
     */
    public Optional<User> authenticate(String email, String password) throws DatabaseException {
        String sql = "SELECT id, name, email, is_admin FROM users WHERE email = ? AND password_hash = ?";

        try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, email);
            pst.setString(2, ValidationUtil.hashPassword(password));

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    boolean isAdmin = rs.getInt("is_admin") == 1;

                    User user = UserFactory.createUser(id, name, email, isAdmin);
                    logger.info("User authenticated successfully: {}", email);
                    return Optional.of(user);
                }
            }

            logger.warn("Authentication failed for email: {}", email);
            return Optional.empty();

        } catch (SQLException e) {
            logger.error("Database error during authentication", e);
            throw new DatabaseException(ErrorCode.AUTH_INVALID_CREDENTIALS,
                    "Authentication failed", e);
        }
    }

    /**
     * Creates a new user in the database.
     * 
     * @param name     User's full name (2-100 characters)
     * @param email    User's email address (must be unique)
     * @param password User's password (6-100 characters, will be hashed)
     * @param isAdmin  Whether the user should have admin privileges
     * @return The ID of the newly created user
     * @throws AppException if validation fails or user creation fails
     */
    public int createUser(String name, String email, String password, boolean isAdmin)
            throws AppException {
        // Validate inputs
        ValidationUtil.validateString(name, "Name", 2, 100);
        ValidationUtil.validateEmail(email);
        ValidationUtil.validateString(password, "Password", 6, 100);

        String sql = "INSERT INTO users (name, email, password_hash, is_admin) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, ValidationUtil.hashPassword(password));
            pst.setInt(4, isAdmin ? 1 : 0);
            pst.executeUpdate();

            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    int userId = rs.getInt(1);
                    logger.info("User created successfully: {} (ID: {})", email, userId);
                    return userId;
                }
            }

            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "Create user failed: no id returned");

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE")) {
                logger.warn("Attempted to create user with duplicate email: {}", email);
                throw new AppException("Email already registered");
            }
            logger.error("Failed to create user", e);
            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "Create user failed", e);
        }
    }

    /**
     * Retrieves all users from the database, ordered by name.
     * 
     * @return List of all users
     * @throws DatabaseException if database error occurs
     */
    public List<User> listUsers() throws DatabaseException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name, email, is_admin FROM users ORDER BY name";

        try (Connection conn = ConnectionPool.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                boolean isAdmin = rs.getInt("is_admin") == 1;

                users.add(UserFactory.createUser(id, name, email, isAdmin));
            }

            logger.debug("Retrieved {} users", users.size());
            return users;

        } catch (SQLException e) {
            logger.error("Failed to list users", e);
            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "List users failed", e);
        }
    }

    /**
     * Finds a user by their ID.
     * 
     * @param userId The user's ID
     * @return Optional containing the User if found, empty otherwise
     * @throws DatabaseException if database error occurs
     */
    public Optional<User> findById(int userId) throws DatabaseException {
        String sql = "SELECT id, name, email, is_admin FROM users WHERE id = ?";

        try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    boolean isAdmin = rs.getInt("is_admin") == 1;

                    return Optional.of(UserFactory.createUser(userId, name, email, isAdmin));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            logger.error("Failed to find user by ID: {}", userId, e);
            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "Find user failed", e);
        }
    }
}

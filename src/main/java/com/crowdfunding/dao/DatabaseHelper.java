package com.crowdfunding.dao;

import com.crowdfunding.exception.AppException;
import com.crowdfunding.exception.DatabaseException;
import com.crowdfunding.exception.ErrorCode;
import com.crowdfunding.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

/**
 * Database initialization and schema management utility.
 * Handles database schema creation, indexing, and initial data seeding.
 * 
 * <p>
 * This class uses the ConnectionPool for database connections instead of
 * maintaining a singleton connection, improving thread safety and scalability.
 * 
 * @author Crowdfunding Platform Team
 * @version 2.0
 */
public class DatabaseHelper {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseHelper.class);
    private static boolean initialized = false;
    private static final Object initLock = new Object();

    /**
     * Private constructor to prevent instantiation.
     */
    private DatabaseHelper() {
    }

    /**
     * Initializes the database schema and seeds initial data.
     * This method is idempotent and can be safely called multiple times.
     * 
     * @throws DatabaseException if initialization fails
     */
    public static void initialize() throws DatabaseException {
        synchronized (initLock) {
            if (initialized) {
                logger.info("Database already initialized");
                return;
            }

            try (Connection conn = ConnectionPool.getConnection()) {
                logger.info("Initializing database schema...");

                createTables(conn);
                createIndexes(conn);
                seedInitialData(conn);

                initialized = true;
                logger.info("Database initialized successfully");

            } catch (SQLException e) {
                logger.error("Database initialization failed", e);
                throw new DatabaseException(ErrorCode.DATABASE_INITIALIZATION_FAILED,
                        "Failed to initialize database", e);
            }
        }
    }

    /**
     * Creates all required database tables.
     */
    private static void createTables(Connection conn) throws SQLException {
        String createUsers = "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "password_hash TEXT NOT NULL, " +
                "is_admin INTEGER DEFAULT 0, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        String createCampaigns = "CREATE TABLE IF NOT EXISTS campaigns (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "goal REAL NOT NULL CHECK(goal > 0), " +
                "funded REAL DEFAULT 0 CHECK(funded >= 0), " +
                "approved INTEGER DEFAULT 0, " +
                "category TEXT NOT NULL, " +
                "creator_id INTEGER NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(creator_id) REFERENCES users(id))";

        String createDonations = "CREATE TABLE IF NOT EXISTS donations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "campaign_id INTEGER NOT NULL, " +
                "user_id INTEGER NOT NULL, " +
                "amount REAL NOT NULL CHECK(amount > 0), " +
                "time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(campaign_id) REFERENCES campaigns(id), " +
                "FOREIGN KEY(user_id) REFERENCES users(id))";

        try (Statement st = conn.createStatement()) {
            st.execute(createUsers);
            st.execute(createCampaigns);
            st.execute(createDonations);
            logger.debug("Database tables created successfully");
        }
    }

    /**
     * Creates indexes for better query performance.
     */
    private static void createIndexes(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE INDEX IF NOT EXISTS idx_campaigns_category ON campaigns(category)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_campaigns_approved ON campaigns(approved)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_campaigns_creator ON campaigns(creator_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_donations_campaign ON donations(campaign_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_donations_user ON donations(user_id)");
            st.execute("CREATE INDEX IF NOT EXISTS idx_users_email ON users(email)");
            logger.debug("Database indexes created successfully");
        }
    }

    /**
     * Seeds initial data (admin and demo user) if database is empty.
     */
    private static void seedInitialData(Connection conn) throws SQLException {
        String countQuery = "SELECT COUNT(*) FROM users";

        try (PreparedStatement pst = conn.prepareStatement(countQuery);
                ResultSet rs = pst.executeQuery()) {

            if (rs.next() && rs.getInt(1) == 0) {
                logger.info("Seeding initial data...");

                // Create admin user
                String adminPass = ValidationUtil.hashPassword("admin123");
                insertUser(conn, "Administrator", "admin@platform.local", adminPass, true);

                // Create demo user
                String userPass = ValidationUtil.hashPassword("user123");
                insertUser(conn, "Demo User", "user@platform.local", userPass, false);

                logger.info("Initial data seeded successfully");
            }
        }
    }

    /**
     * Helper method to insert a user.
     */
    private static void insertUser(Connection conn, String name, String email,
            String passwordHash, boolean isAdmin) throws SQLException {
        String sql = "INSERT INTO users (name, email, password_hash, is_admin) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, passwordHash);
            pst.setInt(4, isAdmin ? 1 : 0);
            pst.executeUpdate();
        }
    }

    /**
     * Checks if the database is initialized.
     * 
     * @return true if initialized, false otherwise
     */
    public static boolean isInitialized() {
        return initialized;
    }
}

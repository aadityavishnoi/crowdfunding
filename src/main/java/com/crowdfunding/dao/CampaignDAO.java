package com.crowdfunding.dao;

import com.crowdfunding.exception.AppException;
import com.crowdfunding.exception.DatabaseException;
import com.crowdfunding.exception.ErrorCode;
import com.crowdfunding.model.Campaign;
import com.crowdfunding.model.CampaignCategory;
import com.crowdfunding.model.Donation;
import com.crowdfunding.util.TransactionManager;
import com.crowdfunding.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Data Access Object for Campaign entities.
 * Provides CRUD operations, analytics, and advanced querying capabilities.
 * 
 * <p>
 * This DAO uses ConnectionPool for database access, implements Java Streams
 * for data processing, and provides batch operations for better performance.
 * 
 * @author Crowdfunding Platform Team
 * @version 2.0
 */
public class CampaignDAO {

    private static final Logger logger = LoggerFactory.getLogger(CampaignDAO.class);

    /**
     * Creates a new campaign in the database.
     * 
     * @param title     Campaign title (5-200 characters)
     * @param desc      Campaign description (10-2000 characters)
     * @param goal      Funding goal (must be positive)
     * @param category  Campaign category
     * @param creatorId ID of the user creating the campaign
     * @return The created Campaign object
     * @throws AppException if validation fails or database error occurs
     */
    public Campaign create(String title, String desc, double goal, CampaignCategory category, int creatorId)
            throws AppException {
        ValidationUtil.validateString(title, "Title", 5, 200);
        ValidationUtil.validateString(desc, "Description", 10, 2000);
        ValidationUtil.validateAmount(goal);

        String sql = "INSERT INTO campaigns (title, description, goal, funded, approved, category, creator_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, title);
            pst.setString(2, desc);
            pst.setDouble(3, goal);
            pst.setDouble(4, 0.0);
            pst.setInt(5, 0);
            pst.setString(6, category.name());
            pst.setInt(7, creatorId);
            pst.executeUpdate();

            try (ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    Campaign campaign = new Campaign(id, title, desc, goal, 0.0, false, category,
                            creatorId, new Timestamp(System.currentTimeMillis()));
                    logger.info("Campaign created successfully: {} (ID: {})", title, id);
                    return campaign;
                }
            }

            throw new DatabaseException(ErrorCode.CAMPAIGN_CREATION_FAILED,
                    "Create campaign failed: no id returned");

        } catch (SQLException e) {
            logger.error("Failed to create campaign", e);
            throw new DatabaseException(ErrorCode.CAMPAIGN_CREATION_FAILED,
                    "Create campaign failed", e);
        }
    }

    /**
     * Retrieves all campaigns from the database, ordered by creation date (newest
     * first).
     * 
     * @return List of all campaigns
     * @throws DatabaseException if database error occurs
     */
    public List<Campaign> listAll() throws DatabaseException {
        String sql = "SELECT id, title, description, goal, funded, approved, category, creator_id, created_at " +
                "FROM campaigns ORDER BY created_at DESC";

        List<Campaign> campaigns = new ArrayList<>();

        try (Connection conn = ConnectionPool.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                campaigns.add(mapResultSetToCampaign(rs));
            }

            logger.debug("Retrieved {} campaigns", campaigns.size());
            return campaigns;

        } catch (SQLException e) {
            logger.error("Failed to list campaigns", e);
            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "List campaigns failed", e);
        }
    }

    /**
     * Retrieves a campaign by its ID.
     * 
     * @param id Campaign ID
     * @return The campaign
     * @throws DatabaseException if campaign not found or database error occurs
     */
    public Campaign getById(int id) throws DatabaseException {
        String sql = "SELECT * FROM campaigns WHERE id = ?";

        try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCampaign(rs);
                }
            }

            throw new DatabaseException(ErrorCode.CAMPAIGN_NOT_FOUND,
                    "Campaign not found with ID: " + id);

        } catch (SQLException e) {
            logger.error("Failed to get campaign by ID: {}", id, e);
            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "Get campaign failed", e);
        }
    }

    /**
     * Adds a donation to a campaign within a transaction.
     * Updates both the donations table and the campaign's funded amount atomically.
     * 
     * @param campaignId Campaign ID
     * @param userId     User ID making the donation
     * @param amount     Donation amount (must be positive)
     * @throws AppException if validation fails or database error occurs
     */
    public void addDonation(int campaignId, int userId, double amount) throws AppException {
        ValidationUtil.validateAmount(amount);

        try (Connection conn = ConnectionPool.getConnection()) {
            TransactionManager.executeInTransaction(conn, c -> {
                // Insert donation
                String insertSql = "INSERT INTO donations (campaign_id, user_id, amount) VALUES (?, ?, ?)";
                try (PreparedStatement pst = c.prepareStatement(insertSql)) {
                    pst.setInt(1, campaignId);
                    pst.setInt(2, userId);
                    pst.setDouble(3, amount);
                    pst.executeUpdate();
                }

                // Update campaign funded amount
                String updateSql = "UPDATE campaigns SET funded = funded + ? WHERE id = ?";
                try (PreparedStatement pst2 = c.prepareStatement(updateSql)) {
                    pst2.setDouble(1, amount);
                    pst2.setInt(2, campaignId);
                    pst2.executeUpdate();
                }

                logger.info("Donation of ${} added to campaign {} by user {}", amount, campaignId, userId);
            });

        } catch (SQLException e) {
            logger.error("Failed to add donation", e);
            throw new DatabaseException(ErrorCode.DONATION_FAILED, "Donation failed", e);
        }
    }

    /**
     * Sets the approval status of a campaign.
     * 
     * @param campaignId Campaign ID
     * @param approved   true to approve, false to unapprove
     * @throws DatabaseException if database error occurs
     */
    public void setApproved(int campaignId, boolean approved) throws DatabaseException {
        String sql = "UPDATE campaigns SET approved = ? WHERE id = ?";

        try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, approved ? 1 : 0);
            pst.setInt(2, campaignId);
            pst.executeUpdate();

            logger.info("Campaign {} approval status set to: {}", campaignId, approved);

        } catch (SQLException e) {
            logger.error("Failed to set campaign approval", e);
            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "Approve failed", e);
        }
    }

    /**
     * Retrieves all donations for a specific campaign.
     * 
     * @param campaignId Campaign ID
     * @return List of donations, ordered by time (newest first)
     * @throws DatabaseException if database error occurs
     */
    public List<Donation> getDonationsForCampaign(int campaignId) throws DatabaseException {
        List<Donation> donations = new ArrayList<>();
        String sql = "SELECT * FROM donations WHERE campaign_id = ? ORDER BY time DESC";

        try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, campaignId);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    donations.add(new Donation(
                            rs.getInt("id"),
                            rs.getInt("campaign_id"),
                            rs.getInt("user_id"),
                            rs.getDouble("amount"),
                            rs.getTimestamp("time")));
                }
            }

            logger.debug("Retrieved {} donations for campaign {}", donations.size(), campaignId);
            return donations;

        } catch (SQLException e) {
            logger.error("Failed to get donations for campaign", e);
            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "Failed to get donations", e);
        }
    }

    /**
     * Retrieves all campaigns created by a specific user.
     * 
     * @param userId User ID
     * @return List of campaigns created by the user
     * @throws DatabaseException if database error occurs
     */
    public List<Campaign> getUserCampaigns(int userId) throws DatabaseException {
        List<Campaign> campaigns = new ArrayList<>();
        String sql = "SELECT * FROM campaigns WHERE creator_id = ? ORDER BY created_at DESC";

        try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    campaigns.add(mapResultSetToCampaign(rs));
                }
            }

            logger.debug("Retrieved {} campaigns for user {}", campaigns.size(), userId);
            return campaigns;

        } catch (SQLException e) {
            logger.error("Failed to get user campaigns", e);
            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "Failed to get user campaigns", e);
        }
    }

    /**
     * Retrieves all donations made by a specific user.
     * 
     * @param userId User ID
     * @return List of donations made by the user
     * @throws DatabaseException if database error occurs
     */
    public List<Donation> getUserDonations(int userId) throws DatabaseException {
        List<Donation> donations = new ArrayList<>();
        String sql = "SELECT * FROM donations WHERE user_id = ? ORDER BY time DESC";

        try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    donations.add(new Donation(
                            rs.getInt("id"),
                            rs.getInt("campaign_id"),
                            rs.getInt("user_id"),
                            rs.getDouble("amount"),
                            rs.getTimestamp("time")));
                }
            }

            logger.debug("Retrieved {} donations for user {}", donations.size(), userId);
            return donations;

        } catch (SQLException e) {
            logger.error("Failed to get user donations", e);
            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "Failed to get user donations", e);
        }
    }

    // ========== JAVA STREAMS API METHODS ==========

    /**
     * Gets all approved campaigns using Java Streams.
     * 
     * @return List of approved campaigns
     * @throws DatabaseException if database error occurs
     */
    public List<Campaign> getApprovedCampaigns() throws DatabaseException {
        return listAll().stream()
                .filter(Campaign::isApproved)
                .collect(Collectors.toList());
    }

    /**
     * Groups campaigns by category using Java Streams.
     * 
     * @return Map of category to list of campaigns
     * @throws DatabaseException if database error occurs
     */
    public Map<CampaignCategory, List<Campaign>> groupByCategory() throws DatabaseException {
        return listAll().stream()
                .collect(Collectors.groupingBy(Campaign::getCategory));
    }

    /**
     * Gets campaigns filtered by category.
     * 
     * @param category The category to filter by
     * @return List of campaigns in the specified category
     * @throws DatabaseException if database error occurs
     */
    public List<Campaign> getCampaignsByCategory(CampaignCategory category) throws DatabaseException {
        return listAll().stream()
                .filter(c -> c.getCategory() == category)
                .collect(Collectors.toList());
    }

    /**
     * Gets top N campaigns by funding amount.
     * 
     * @param limit Number of campaigns to return
     * @return List of top funded campaigns
     * @throws DatabaseException if database error occurs
     */
    public List<Campaign> getTopFundedCampaigns(int limit) throws DatabaseException {
        return listAll().stream()
                .sorted(Comparator.comparingDouble(Campaign::getFunded).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Calculates total funding across all campaigns.
     * 
     * @return Total amount funded
     * @throws DatabaseException if database error occurs
     */
    public double getTotalFunding() throws DatabaseException {
        return listAll().stream()
                .mapToDouble(Campaign::getFunded)
                .sum();
    }

    /**
     * Gets campaign statistics.
     * 
     * @param campaignId Campaign ID
     * @return Map containing statistics (donor_count, avg_donation, max_donation,
     *         min_donation)
     * @throws DatabaseException if database error occurs
     */
    public Map<String, Object> getCampaignStatistics(int campaignId) throws DatabaseException {
        String sql = "SELECT " +
                "COUNT(d.id) as donor_count, " +
                "COALESCE(AVG(d.amount), 0) as avg_donation, " +
                "COALESCE(MAX(d.amount), 0) as max_donation, " +
                "COALESCE(MIN(d.amount), 0) as min_donation " +
                "FROM campaigns c " +
                "LEFT JOIN donations d ON c.id = d.campaign_id " +
                "WHERE c.id = ? " +
                "GROUP BY c.id";

        try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, campaignId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> stats = new HashMap<>();
                    stats.put("donor_count", rs.getInt("donor_count"));
                    stats.put("avg_donation", rs.getDouble("avg_donation"));
                    stats.put("max_donation", rs.getDouble("max_donation"));
                    stats.put("min_donation", rs.getDouble("min_donation"));
                    return stats;
                }
            }

            return new HashMap<>();

        } catch (SQLException e) {
            logger.error("Failed to get campaign statistics", e);
            throw new DatabaseException(ErrorCode.DATABASE_QUERY_FAILED,
                    "Failed to get statistics", e);
        }
    }

    /**
     * Helper method to map ResultSet to Campaign object.
     */
    private Campaign mapResultSetToCampaign(ResultSet rs) throws SQLException {
        return new Campaign(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getDouble("goal"),
                rs.getDouble("funded"),
                rs.getInt("approved") == 1,
                CampaignCategory.fromString(rs.getString("category")),
                rs.getInt("creator_id"),
                rs.getTimestamp("created_at"));
    }
}

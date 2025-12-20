package com.crowdfunding.model;

import com.crowdfunding.dao.CampaignDAO;
import com.crowdfunding.exception.DatabaseException;

/**
 * Admin user with elevated privileges.
 * Can approve campaigns and perform administrative tasks.
 * 
 * @author Crowdfunding Platform Team
 * @version 1.0
 */
public class Admin extends User {
    public Admin(int id, String name, String email) {
        super(id, name, email);
    }

    @Override
    public String role() {
        return "Admin";
    }

    /**
     * Approves a campaign.
     * 
     * @param dao        Campaign DAO
     * @param campaignId Campaign ID to approve
     * @throws DatabaseException if approval fails
     */
    public void approveCampaign(CampaignDAO dao, int campaignId) throws DatabaseException {
        dao.setApproved(campaignId, true);
    }
}

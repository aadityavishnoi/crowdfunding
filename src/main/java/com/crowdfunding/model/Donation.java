package com.crowdfunding.model;

import java.sql.Timestamp;

public class Donation {
    private final int id;
    private final int campaignId;
    private final int userId;
    private final double amount;
    private final Timestamp time;

    public Donation(int id, int campaignId, int userId, double amount, Timestamp time) {
        this.id = id;
        this.campaignId = campaignId;
        this.userId = userId;
        this.amount = amount;
        this.time = time;
    }

    public int getId() { return id; }
    public int getCampaignId() { return campaignId; }
    public int getUserId() { return userId; }
    public double getAmount() { return amount; }
    public Timestamp getTime() { return time; }
}

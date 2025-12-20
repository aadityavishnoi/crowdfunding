package com.crowdfunding.model;

import java.sql.Timestamp;

public class Campaign {
    private final int id;
    private final String title;
    private final String description;
    private final double goal;
    private double funded;
    private boolean approved;
    private final CampaignCategory category;
    private final int creatorId;
    private final Timestamp createdAt;

    public Campaign(int id, String title, String description, double goal, double funded, 
                   boolean approved, CampaignCategory category, int creatorId, Timestamp createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.goal = goal;
        this.funded = funded;
        this.approved = approved;
        this.category = category;
        this.creatorId = creatorId;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getGoal() { return goal; }
    public CampaignCategory getCategory() { return category; }
    public int getCreatorId() { return creatorId; }
    public Timestamp getCreatedAt() { return createdAt; }
    public boolean isApproved() { return approved; }

    public synchronized double getFunded() { return funded; }

    public synchronized void addFunds(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Donation must be positive");
        this.funded += amount;
    }

    public synchronized double percentComplete() {
        return Math.min(100.0, (funded / goal) * 100.0);
    }

    public boolean isFullyFunded() {
        return funded >= goal;
    }
}

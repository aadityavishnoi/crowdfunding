package com.crowdfunding.model;

import java.awt.Color;

public enum CampaignCategory {
    TECHNOLOGY("Technology", new Color(59, 130, 246)),
    ARTS("Arts & Culture", new Color(236, 72, 153)),
    COMMUNITY("Community", new Color(34, 197, 94)),
    EDUCATION("Education", new Color(251, 146, 60)),
    HEALTH("Health & Medical", new Color(239, 68, 68)),
    ENVIRONMENT("Environment", new Color(16, 185, 129)),
    OTHER("Other", new Color(107, 114, 128));

    private final String displayName;
    private final Color color;

    CampaignCategory(String displayName, Color color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() { return displayName; }
    public Color getColor() { return color; }

    public static CampaignCategory fromString(String str) {
        for (CampaignCategory cat : values()) {
            if (cat.name().equalsIgnoreCase(str)) return cat;
        }
        return OTHER;
    }
}

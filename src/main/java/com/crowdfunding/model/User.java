package com.crowdfunding.model;

import com.crowdfunding.util.Notifiable;
import com.crowdfunding.dao.CampaignDAO;
import com.crowdfunding.exception.AppException;

public abstract class User implements Notifiable {
    protected int id;
    protected String name;
    protected String email;

    public User(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public abstract String role();

    @Override
    public void notify(String message) {
        System.out.println("[NOTIFICATION] To: " + name + " (" + role() + ") - " + message);
    }
}

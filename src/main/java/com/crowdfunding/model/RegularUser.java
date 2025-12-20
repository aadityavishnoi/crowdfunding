package com.crowdfunding.model;

public class RegularUser extends User {
    public RegularUser(int id, String name, String email) {
        super(id, name, email);
    }
    
    @Override
    public String role() {
        return "User";
    }
}

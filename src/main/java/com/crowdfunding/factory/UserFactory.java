package com.crowdfunding.factory;

import com.crowdfunding.model.Admin;
import com.crowdfunding.model.RegularUser;
import com.crowdfunding.model.User;

/**
 * Factory class for creating User instances.
 * Implements the Factory design pattern to centralize user object creation
 * logic.
 * 
 * <p>
 * This factory determines whether to create an Admin or RegularUser based on
 * the isAdmin flag, encapsulating the creation logic in one place.
 * 
 * @author Crowdfunding Platform Team
 * @version 1.0
 */
public class UserFactory {

    /**
     * Private constructor to prevent instantiation.
     */
    private UserFactory() {
    }

    /**
     * Creates a User instance (either Admin or RegularUser) based on the isAdmin
     * flag.
     * 
     * @param id      User's unique identifier
     * @param name    User's full name
     * @param email   User's email address
     * @param isAdmin true to create an Admin, false to create a RegularUser
     * @return The created User instance
     */
    public static User createUser(int id, String name, String email, boolean isAdmin) {
        if (isAdmin) {
            return new Admin(id, name, email);
        } else {
            return new RegularUser(id, name, email);
        }
    }
}

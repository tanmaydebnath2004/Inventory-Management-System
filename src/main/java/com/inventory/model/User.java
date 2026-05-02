package com.inventory.model;

import java.io.Serializable;

/**
 * User JavaBean - stores login credentials locally.
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;
    private String password;   // stored as plain-text for college demo; hash in production

    public User() {}

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername()               { return username; }
    public void   setUsername(String u)       { this.username = u; }

    public String getPassword()               { return password; }
    public void   setPassword(String p)       { this.password = p; }

    /** Simple credential check. */
    public boolean matches(String user, String pass) {
        return username.equals(user) && password.equals(pass);
    }
}

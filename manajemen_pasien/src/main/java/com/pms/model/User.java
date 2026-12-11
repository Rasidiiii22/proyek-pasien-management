package com.pms.model;

public final class User {
    private final int id;
    private final Integer dokterId;
    private final String username;
    private final String role;

    public User(int id, Integer dokterId, String username, String role) {
        this.id = id;
        this.dokterId = dokterId;
        this.username = username;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public Integer getDokterId() {
        return dokterId;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }
}

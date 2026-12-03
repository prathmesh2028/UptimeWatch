package com.uptimewatch.dto;

public class MeResponse {

    private boolean authenticated;
    private UserResponse user;

    public MeResponse() {
    }

    public MeResponse(boolean authenticated, UserResponse user) {
        this.authenticated = authenticated;
        this.user = user;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setAuthenticated(boolean authenticated) {
        this.authenticated = authenticated;
    }

    public UserResponse getUser() {
        return user;
    }

    public void setUser(UserResponse user) {
        this.user = user;
    }
}

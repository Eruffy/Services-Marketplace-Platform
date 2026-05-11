package com.marketplace.user.dto;

public class ProviderRegistrationRequest {
    private String username;
    private String password;
    private String profession;

    public ProviderRegistrationRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }
}

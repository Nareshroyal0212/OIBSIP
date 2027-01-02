package com.oasis.exam;

public class Student {
    private final String username;
    private String displayName;
    private String password;

    public Student(String username, String displayName, String password) {
        this.username = username;
        this.displayName = displayName;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean verifyPassword(String candidate) {
        return candidate != null && password.equals(candidate);
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }
}

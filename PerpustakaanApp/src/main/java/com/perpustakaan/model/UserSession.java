package com.perpustakaan.model;

/**
 * Menyimpan informasi sesi pengguna yang sedang login.
 */
public class UserSession {
    private final String username;
    private final String displayName;
    private final String roleLabel;
    private final boolean demoMode;

    public UserSession(String username, String displayName, String roleLabel, boolean demoMode) {
        this.username = username;
        this.displayName = displayName;
        this.roleLabel = roleLabel;
        this.demoMode = demoMode;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getRoleLabel() {
        return roleLabel;
    }

    public boolean isDemoMode() {
        return demoMode;
    }

    public String getAvatarInitial() {
        if (displayName == null || displayName.isBlank()) {
            return "U";
        }
        return displayName.substring(0, 1).toUpperCase();
    }
}

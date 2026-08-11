package com.simpleac.anticheat;

public class BanEntry {

    private final String playerName;
    private final String reason;
    private final String staff;
    private final long bannedAt;
    private final long expiresAt; // -1 = permanent

    public BanEntry(String playerName, String reason, String staff, long bannedAt, long expiresAt) {
        this.playerName = playerName;
        this.reason = reason;
        this.staff = staff;
        this.bannedAt = bannedAt;
        this.expiresAt = expiresAt;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getReason() {
        return reason;
    }

    public String getStaff() {
        return staff;
    }

    public long getBannedAt() {
        return bannedAt;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public boolean isPermanent() {
        return expiresAt < 0;
    }

    public boolean isExpired() {
        return !isPermanent() && System.currentTimeMillis() >= expiresAt;
    }
}

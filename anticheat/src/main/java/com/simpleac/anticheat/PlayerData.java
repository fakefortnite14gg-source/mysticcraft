package com.simpleac.anticheat;

import org.bukkit.Location;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private double violationLevel = 0;

    // Movement tracking
    private Location lastLocation;
    private long lastMoveTime;
    private int airTicks = 0;
    private boolean wasOnGround = true;

    // Fall tracking
    private double fallDistanceTracked = 0;
    private boolean fallDamageExpected = false;

    // Block break tracking
    private long breakStartTime = 0;

    // Click tracking (AutoClicker check)
    private final Deque<Long> clickTimestamps = new ArrayDeque<>();

    // Scaffold tracking
    private final Deque<Long> blockPlaceTimestamps = new ArrayDeque<>();

    // Timer tracking (movement packet rate)
    private final Deque<Long> moveTimestamps = new ArrayDeque<>();

    // NoSlow tracking (blocking/eating/drinking in progress)
    private boolean eating = false;

    // FastConsume tracking (eating/drinking started)
    private long eatStartTime = 0;

    // Inventory click tracking (FastInventory / GUI macro clicking)
    private final Deque<Long> inventoryClickTimestamps = new ArrayDeque<>();

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.lastMoveTime = System.currentTimeMillis();
    }

    public UUID getUuid() {
        return uuid;
    }

    public double getViolationLevel() {
        return violationLevel;
    }

    public void addViolation(double amount) {
        this.violationLevel += amount;
    }

    public void decay(double amount) {
        this.violationLevel = Math.max(0, this.violationLevel - amount);
    }

    public void resetViolation() {
        this.violationLevel = 0;
    }

    public Location getLastLocation() {
        return lastLocation;
    }

    public void setLastLocation(Location lastLocation) {
        this.lastLocation = lastLocation;
    }

    public long getLastMoveTime() {
        return lastMoveTime;
    }

    public void setLastMoveTime(long lastMoveTime) {
        this.lastMoveTime = lastMoveTime;
    }

    public int getAirTicks() {
        return airTicks;
    }

    public void setAirTicks(int airTicks) {
        this.airTicks = airTicks;
    }

    public void incrementAirTicks() {
        this.airTicks++;
    }

    public boolean isWasOnGround() {
        return wasOnGround;
    }

    public void setWasOnGround(boolean wasOnGround) {
        this.wasOnGround = wasOnGround;
    }

    public double getFallDistanceTracked() {
        return fallDistanceTracked;
    }

    public void setFallDistanceTracked(double fallDistanceTracked) {
        this.fallDistanceTracked = fallDistanceTracked;
    }

    public boolean isFallDamageExpected() {
        return fallDamageExpected;
    }

    public void setFallDamageExpected(boolean fallDamageExpected) {
        this.fallDamageExpected = fallDamageExpected;
    }

    public long getBreakStartTime() {
        return breakStartTime;
    }

    public void setBreakStartTime(long breakStartTime) {
        this.breakStartTime = breakStartTime;
    }

    public Deque<Long> getClickTimestamps() {
        return clickTimestamps;
    }

    public Deque<Long> getBlockPlaceTimestamps() {
        return blockPlaceTimestamps;
    }

    public Deque<Long> getMoveTimestamps() {
        return moveTimestamps;
    }

    public boolean isEating() {
        return eating;
    }

    public void setEating(boolean eating) {
        this.eating = eating;
    }

    public long getEatStartTime() {
        return eatStartTime;
    }

    public void setEatStartTime(long eatStartTime) {
        this.eatStartTime = eatStartTime;
    }

    public Deque<Long> getInventoryClickTimestamps() {
        return inventoryClickTimestamps;
    }
}

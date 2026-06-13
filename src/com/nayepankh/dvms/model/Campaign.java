package com.nayepankh.dvms.model;

import java.time.LocalDate;

/**
 * A fundraising drive run by the foundation. NayePankh's real-world work is
 * organised into drives such as Food Distribution, Menstrual Hygiene, Winter
 * Clothes and Education Support, so a campaign carries a category that mirrors
 * those programmes.
 */
public class Campaign {

    /** Allowed campaign categories, mirroring NayePankh's actual programmes. */
    public static final String[] CATEGORIES =
            {"Food", "Hygiene", "Clothing", "Education", "Health", "Other"};

    /** Allowed lifecycle states for a campaign. */
    public static final String[] STATUSES = {"Active", "Completed", "Paused"};

    private int id;
    private String name;
    private String category;
    private double goalAmount;
    private LocalDate startDate;
    private String status;
    private String description;

    public Campaign() {
    }

    public Campaign(int id, String name, String category, double goalAmount,
                    LocalDate startDate, String status, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.goalAmount = goalAmount;
        this.startDate = startDate;
        this.status = status;
        this.description = description;
    }

    public Campaign(String name, String category, double goalAmount,
                    LocalDate startDate, String status, String description) {
        this(0, name, category, goalAmount, startDate, status, description);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getGoalAmount() {
        return goalAmount;
    }

    public void setGoalAmount(double goalAmount) {
        this.goalAmount = goalAmount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return name;
    }
}

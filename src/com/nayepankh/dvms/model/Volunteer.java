package com.nayepankh.dvms.model;

import java.time.LocalDate;

/**
 * A volunteer or intern of the foundation. NayePankh is a student-led
 * organisation that has trained tens of thousands of interns, so tracking who
 * is volunteering, what they are skilled at, and which campaign they support is
 * a core need.
 */
public class Volunteer {

    /** Common volunteer skill areas. */
    public static final String[] SKILLS =
            {"Teaching", "Fundraising", "Field Work", "Social Media",
             "Content Writing", "Event Management", "Medical", "Logistics"};

    public static final String[] STATUSES = {"Active", "Inactive"};

    private int id;
    private String name;
    private String email;
    private String phone;
    private String city;
    private String skill;
    private int campaignId;     // 0 means "unassigned"
    private LocalDate joinDate;
    private String status;

    // Display-only field populated by a join.
    private String campaignName;

    public Volunteer() {
    }

    public Volunteer(int id, String name, String email, String phone, String city,
                     String skill, int campaignId, LocalDate joinDate, String status) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.city = city;
        this.skill = skill;
        this.campaignId = campaignId;
        this.joinDate = joinDate;
        this.status = status;
    }

    public Volunteer(String name, String email, String phone, String city,
                     String skill, int campaignId, LocalDate joinDate, String status) {
        this(0, name, email, phone, city, skill, campaignId, joinDate, status);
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getSkill() {
        return skill;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public int getCampaignId() {
        return campaignId;
    }

    public void setCampaignId(int campaignId) {
        this.campaignId = campaignId;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCampaignName() {
        return campaignName;
    }

    public void setCampaignName(String campaignName) {
        this.campaignName = campaignName;
    }

    @Override
    public String toString() {
        return name;
    }
}

package com.nayepankh.dvms.dao;

import java.time.LocalDate;

/**
 * Holds the optional filters used when searching donations. Any field left
 * {@code null} is simply ignored, which lets the UI combine filters freely
 * (e.g. "donations to campaign #2 above Rs.5000 in March").
 */
public class DonationSearchCriteria {

    private String keyword;        // matches donor name or receipt no
    private Integer campaignId;    // exact campaign
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private Double minAmount;
    private Double maxAmount;

    public String getKeyword() {
        return keyword;
    }

    public DonationSearchCriteria keyword(String keyword) {
        this.keyword = keyword;
        return this;
    }

    public Integer getCampaignId() {
        return campaignId;
    }

    public DonationSearchCriteria campaignId(Integer campaignId) {
        this.campaignId = campaignId;
        return this;
    }

    public LocalDate getDateFrom() {
        return dateFrom;
    }

    public DonationSearchCriteria dateFrom(LocalDate dateFrom) {
        this.dateFrom = dateFrom;
        return this;
    }

    public LocalDate getDateTo() {
        return dateTo;
    }

    public DonationSearchCriteria dateTo(LocalDate dateTo) {
        this.dateTo = dateTo;
        return this;
    }

    public Double getMinAmount() {
        return minAmount;
    }

    public DonationSearchCriteria minAmount(Double minAmount) {
        this.minAmount = minAmount;
        return this;
    }

    public Double getMaxAmount() {
        return maxAmount;
    }

    public DonationSearchCriteria maxAmount(Double maxAmount) {
        this.maxAmount = maxAmount;
        return this;
    }
}

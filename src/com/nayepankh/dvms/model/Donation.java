package com.nayepankh.dvms.model;

import java.time.LocalDate;

/**
 * A single contribution made by a {@link Donor} towards a {@link Campaign}.
 * Each donation carries an auto-generated receipt number so it can later be
 * referenced on an 80G tax-deduction receipt.
 */
public class Donation {

    /** Accepted payment channels. */
    public static final String[] PAYMENT_MODES =
            {"UPI", "Card", "Net Banking", "Cash", "Cheque"};

    private int id;
    private int donorId;
    private int campaignId;
    private double amount;
    private LocalDate date;
    private String paymentMode;
    private String receiptNo;

    // Display-only fields populated by joins (not stored as columns).
    private String donorName;
    private String campaignName;

    public Donation() {
    }

    public Donation(int id, int donorId, int campaignId, double amount,
                    LocalDate date, String paymentMode, String receiptNo) {
        this.id = id;
        this.donorId = donorId;
        this.campaignId = campaignId;
        this.amount = amount;
        this.date = date;
        this.paymentMode = paymentMode;
        this.receiptNo = receiptNo;
    }

    public Donation(int donorId, int campaignId, double amount,
                    LocalDate date, String paymentMode) {
        this(0, donorId, campaignId, amount, date, paymentMode, null);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDonorId() {
        return donorId;
    }

    public void setDonorId(int donorId) {
        this.donorId = donorId;
    }

    public int getCampaignId() {
        return campaignId;
    }

    public void setCampaignId(int campaignId) {
        this.campaignId = campaignId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getReceiptNo() {
        return receiptNo;
    }

    public void setReceiptNo(String receiptNo) {
        this.receiptNo = receiptNo;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getCampaignName() {
        return campaignName;
    }

    public void setCampaignName(String campaignName) {
        this.campaignName = campaignName;
    }
}

package com.nayepankh.dvms.service;

import com.nayepankh.dvms.model.Campaign;

/** Pairs a campaign with how much it has raised and its progress toward goal. */
public class CampaignProgress {

    private final Campaign campaign;
    private final double raised;

    public CampaignProgress(Campaign campaign, double raised) {
        this.campaign = campaign;
        this.raised = raised;
    }

    public Campaign getCampaign() {
        return campaign;
    }

    public double getRaised() {
        return raised;
    }

    /** Percentage of goal reached, capped at 100 for display purposes. */
    public double getPercent() {
        if (campaign.getGoalAmount() <= 0) {
            return 0;
        }
        return Math.min(100.0, raised / campaign.getGoalAmount() * 100.0);
    }
}

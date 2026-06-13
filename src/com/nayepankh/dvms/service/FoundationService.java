package com.nayepankh.dvms.service;

import com.nayepankh.dvms.dao.CampaignDAO;
import com.nayepankh.dvms.dao.DonationDAO;
import com.nayepankh.dvms.dao.DonationSearchCriteria;
import com.nayepankh.dvms.dao.DonorDAO;
import com.nayepankh.dvms.dao.VolunteerDAO;
import com.nayepankh.dvms.model.Campaign;
import com.nayepankh.dvms.model.Donation;
import com.nayepankh.dvms.model.Donor;
import com.nayepankh.dvms.model.Volunteer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Single entry point the user interface talks to. It hides the DAO layer behind
 * meaningful operations and adds the cross-entity calculations the dashboard and
 * reports need (campaign progress, top donors, totals by month/category, ...).
 */
public class FoundationService {

    private final CampaignDAO campaignDAO = new CampaignDAO();
    private final DonorDAO donorDAO = new DonorDAO();
    private final DonationDAO donationDAO = new DonationDAO();
    private final VolunteerDAO volunteerDAO = new VolunteerDAO();

    // ----- Campaigns -----
    public List<Campaign> listCampaigns() {
        return campaignDAO.findAll();
    }

    public Campaign getCampaign(int id) {
        return campaignDAO.findById(id);
    }

    public int addCampaign(Campaign c) {
        return campaignDAO.insert(c);
    }

    public void updateCampaign(Campaign c) {
        campaignDAO.update(c);
    }

    public void deleteCampaign(int id) {
        campaignDAO.delete(id);
    }

    // ----- Donors -----
    public List<Donor> listDonors() {
        return donorDAO.findAll();
    }

    public List<Donor> searchDonors(String keyword) {
        return donorDAO.search(keyword);
    }

    public Donor getDonor(int id) {
        return donorDAO.findById(id);
    }

    public int addDonor(Donor d) {
        return donorDAO.insert(d);
    }

    public void updateDonor(Donor d) {
        donorDAO.update(d);
    }

    public void deleteDonor(int id) {
        donorDAO.delete(id);
    }

    // ----- Donations -----
    public List<Donation> listDonations() {
        return donationDAO.findAll();
    }

    public List<Donation> searchDonations(DonationSearchCriteria c) {
        return donationDAO.search(c);
    }

    public Donation getDonation(int id) {
        return donationDAO.findById(id);
    }

    public int addDonation(Donation d) {
        return donationDAO.insert(d);
    }

    public void deleteDonation(int id) {
        donationDAO.delete(id);
    }

    // ----- Volunteers -----
    public List<Volunteer> listVolunteers() {
        return volunteerDAO.findAll();
    }

    public List<Volunteer> searchVolunteers(String keyword, String skill, String status) {
        return volunteerDAO.search(keyword, skill, status);
    }

    public int addVolunteer(Volunteer v) {
        return volunteerDAO.insert(v);
    }

    public void updateVolunteer(Volunteer v) {
        volunteerDAO.update(v);
    }

    public void deleteVolunteer(int id) {
        volunteerDAO.delete(id);
    }

    // ----- Dashboard & analytics -----
    public double totalRaised() {
        return donationDAO.totalRaised();
    }

    public int donationCount() {
        return donationDAO.countAll();
    }

    public int donorCount() {
        return donorDAO.findAll().size();
    }

    public int volunteerCount() {
        return volunteerDAO.findAll().size();
    }

    public long activeCampaignCount() {
        return campaignDAO.findAll().stream()
                .filter(c -> "Active".equalsIgnoreCase(c.getStatus()))
                .count();
    }

    public Map<String, Double> totalsByCampaign() {
        return donationDAO.totalsByCampaign();
    }

    public Map<String, Double> totalsByCategory() {
        return donationDAO.totalsByCategory();
    }

    public Map<String, Double> totalsByMonth() {
        return donationDAO.totalsByMonth();
    }

    /** Progress (raised vs goal) for every campaign. */
    public List<CampaignProgress> campaignProgress() {
        List<CampaignProgress> list = new ArrayList<>();
        for (Campaign c : campaignDAO.findAll()) {
            list.add(new CampaignProgress(c, donationDAO.raisedForCampaign(c.getId())));
        }
        return list;
    }

    /** Top donors by total contribution, highest first. */
    public Map<String, Double> topDonors(int limit) {
        Map<String, Double> totals = new LinkedHashMap<>();
        for (Donation d : donationDAO.findAll()) {
            totals.merge(d.getDonorName(), d.getAmount(), Double::sum);
        }
        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(limit)
                .collect(LinkedHashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), Map::putAll);
    }
}

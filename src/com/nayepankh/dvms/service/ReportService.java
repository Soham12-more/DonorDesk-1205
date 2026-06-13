package com.nayepankh.dvms.service;

import com.nayepankh.dvms.model.Donation;
import com.nayepankh.dvms.model.Donor;
import com.nayepankh.dvms.model.Volunteer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Produces human-readable reports and 80G donation receipts, and can export
 * them to the {@code reports/} folder as .txt or .csv files.
 */
public class ReportService {

    private static final String OUT_DIR = "reports";
    private static final DateTimeFormatter NICE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final String LINE = "=".repeat(64);
    private static final String THIN = "-".repeat(64);

    private final FoundationService service;

    public ReportService(FoundationService service) {
        this.service = service;
    }

    // ------------------------------------------------------------------
    // Reports
    // ------------------------------------------------------------------

    public String donationSummaryReport() {
        StringBuilder sb = new StringBuilder();
        header(sb, "DONATION SUMMARY REPORT");
        sb.append("Total funds raised : ").append(CurrencyUtil.format(service.totalRaised())).append("\n");
        sb.append("Total donations    : ").append(service.donationCount()).append("\n");
        sb.append("Registered donors  : ").append(service.donorCount()).append("\n\n");

        sb.append("RAISED BY CAMPAIGN\n").append(THIN).append("\n");
        service.totalsByCampaign().forEach((name, amt) ->
                sb.append(pad(name, 42)).append(CurrencyUtil.format(amt)).append("\n"));

        sb.append("\nRAISED BY CATEGORY\n").append(THIN).append("\n");
        service.totalsByCategory().forEach((cat, amt) ->
                sb.append(pad(cat, 42)).append(CurrencyUtil.format(amt)).append("\n"));

        sb.append("\nRAISED BY MONTH\n").append(THIN).append("\n");
        service.totalsByMonth().forEach((m, amt) ->
                sb.append(pad(m, 42)).append(CurrencyUtil.format(amt)).append("\n"));

        sb.append("\nTOP DONORS\n").append(THIN).append("\n");
        service.topDonors(5).forEach((name, amt) ->
                sb.append(pad(name, 42)).append(CurrencyUtil.format(amt)).append("\n"));

        footer(sb);
        return sb.toString();
    }

    public String campaignProgressReport() {
        StringBuilder sb = new StringBuilder();
        header(sb, "CAMPAIGN PROGRESS REPORT");
        for (CampaignProgress cp : service.campaignProgress()) {
            sb.append(cp.getCampaign().getName())
              .append("  [").append(cp.getCampaign().getStatus()).append("]\n");
            sb.append("  Goal   : ").append(CurrencyUtil.format(cp.getCampaign().getGoalAmount())).append("\n");
            sb.append("  Raised : ").append(CurrencyUtil.format(cp.getRaised())).append("\n");
            sb.append("  ").append(progressBar(cp.getPercent()))
              .append(String.format("  %.1f%%", cp.getPercent())).append("\n");
            sb.append(THIN).append("\n");
        }
        footer(sb);
        return sb.toString();
    }

    public String volunteerRosterReport() {
        StringBuilder sb = new StringBuilder();
        header(sb, "VOLUNTEER ROSTER REPORT");
        List<Volunteer> volunteers = service.listVolunteers();
        sb.append("Total volunteers: ").append(volunteers.size()).append("\n\n");
        sb.append(pad("NAME", 20)).append(pad("SKILL", 16))
          .append(pad("CITY", 14)).append(pad("CAMPAIGN", 28)).append("STATUS\n");
        sb.append(THIN).append("\n");
        for (Volunteer v : volunteers) {
            sb.append(pad(nv(v.getName()), 20))
              .append(pad(nv(v.getSkill()), 16))
              .append(pad(nv(v.getCity()), 14))
              .append(pad(v.getCampaignName() == null ? "(unassigned)" : v.getCampaignName(), 28))
              .append(nv(v.getStatus())).append("\n");
        }
        footer(sb);
        return sb.toString();
    }

    /**
     * Generates a formatted 80G tax-deduction receipt for a single donation.
     * NayePankh is an 80G & 12A certified NGO, so donors can claim a deduction.
     */
    public String eightyGReceipt(Donation donation, Donor donor) {
        StringBuilder sb = new StringBuilder();
        sb.append(LINE).append("\n");
        sb.append(center("NAYEPANKH FOUNDATION")).append("\n");
        sb.append(center("UP Govt. Registered NGO  |  80G & 12A Certified")).append("\n");
        sb.append(center("Kanpur, Uttar Pradesh, India")).append("\n");
        sb.append(LINE).append("\n");
        sb.append(center("DONATION RECEIPT (u/s 80G of the Income Tax Act, 1961)")).append("\n");
        sb.append(LINE).append("\n\n");

        sb.append(pad("Receipt No :", 16)).append(donation.getReceiptNo()).append("\n");
        sb.append(pad("Date :", 16)).append(donation.getDate().format(NICE)).append("\n\n");

        sb.append("Received with sincere thanks from:\n");
        sb.append("  Name  : ").append(donor.getName()).append("\n");
        sb.append("  PAN   : ").append(donor.getPan() == null ? "Not provided" : donor.getPan()).append("\n");
        sb.append("  City  : ").append(nv(donor.getCity())).append("\n\n");

        long whole = Math.round(donation.getAmount());
        sb.append("  the sum of ").append(CurrencyUtil.format(donation.getAmount())).append("\n");
        sb.append("  (").append(CurrencyUtil.inWords(whole)).append(")\n\n");
        sb.append("  towards : ").append(donation.getCampaignName()).append("\n");
        sb.append("  paid via: ").append(donation.getPaymentMode()).append("\n\n");

        sb.append(THIN).append("\n");
        sb.append("Donations to NayePankh Foundation are eligible for 50% tax\n");
        sb.append("deduction under Section 80G of the Income Tax Act, 1961.\n");
        sb.append("Please retain this receipt for your tax records.\n");
        sb.append(THIN).append("\n\n");

        sb.append("                                   For NayePankh Foundation\n\n\n");
        sb.append("                                   ____________________\n");
        sb.append("                                   Authorised Signatory\n");
        sb.append(LINE).append("\n");
        sb.append(center("Thank you for spreading kindness")).append("\n");
        sb.append(LINE).append("\n");
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // CSV export
    // ------------------------------------------------------------------

    public String donationsCsv(List<Donation> donations) {
        StringBuilder sb = new StringBuilder();
        sb.append("Receipt No,Date,Donor,Campaign,Amount,Payment Mode\n");
        for (Donation d : donations) {
            sb.append(csv(d.getReceiptNo())).append(',')
              .append(d.getDate()).append(',')
              .append(csv(d.getDonorName())).append(',')
              .append(csv(d.getCampaignName())).append(',')
              .append(d.getAmount()).append(',')
              .append(csv(d.getPaymentMode())).append('\n');
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // File output
    // ------------------------------------------------------------------

    /** Writes content to reports/&lt;filename&gt; and returns the absolute path. */
    public Path saveToFile(String content, String filename) throws IOException {
        Path dir = Paths.get(OUT_DIR);
        Files.createDirectories(dir);
        Path file = dir.resolve(filename);
        Files.writeString(file, content);
        return file.toAbsolutePath();
    }

    // ------------------------------------------------------------------
    // Formatting helpers
    // ------------------------------------------------------------------

    private void header(StringBuilder sb, String title) {
        sb.append(LINE).append("\n");
        sb.append(center("NAYEPANKH FOUNDATION")).append("\n");
        sb.append(center(title)).append("\n");
        sb.append(center("Generated on " + LocalDate.now().format(NICE))).append("\n");
        sb.append(LINE).append("\n\n");
    }

    private void footer(StringBuilder sb) {
        sb.append("\n").append(center("-- End of report --")).append("\n");
    }

    private String progressBar(double percent) {
        int filled = (int) Math.round(percent / 5);   // 20 cells = 100%
        return "[" + "#".repeat(filled) + "-".repeat(20 - filled) + "]";
    }

    private String pad(String s, int width) {
        if (s == null) {
            s = "";
        }
        if (s.length() >= width) {
            return s.substring(0, width - 1) + " ";
        }
        return s + " ".repeat(width - s.length());
    }

    private String center(String s) {
        int width = 64;
        if (s.length() >= width) {
            return s;
        }
        int left = (width - s.length()) / 2;
        return " ".repeat(left) + s;
    }

    private String nv(String s) {
        return s == null ? "" : s;
    }

    private String csv(String s) {
        if (s == null) {
            return "";
        }
        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}

import com.nayepankh.dvms.service.*;
import com.nayepankh.dvms.dao.*;
import com.nayepankh.dvms.model.*;
import java.time.LocalDate;
import java.util.List;

public class SmokeTest {
    public static void main(String[] args) throws Exception {
        FoundationService svc = new FoundationService();
        ReportService reports = new ReportService(svc);

        System.out.println("Total raised   : " + CurrencyUtil.format(svc.totalRaised()));
        System.out.println("Donations      : " + svc.donationCount());
        System.out.println("Donors         : " + svc.donorCount());
        System.out.println("Volunteers     : " + svc.volunteerCount());
        System.out.println("Active drives  : " + svc.activeCampaignCount());

        System.out.println("\n-- Filtered search: donations >= 10000 --");
        List<Donation> big = svc.searchDonations(new DonationSearchCriteria().minAmount(10000.0));
        for (Donation d : big)
            System.out.printf("  %s | %s -> %s | %s%n",
                d.getReceiptNo(), d.getDonorName(), d.getCampaignName(), CurrencyUtil.format(d.getAmount()));

        System.out.println("\n-- Add a new donation (tests insert + receipt gen) --");
        int id = svc.addDonation(new Donation(2, 1, 9999, LocalDate.now(), "UPI"));
        Donation fresh = svc.getDonation(id);
        System.out.println("  New receipt no: " + fresh.getReceiptNo());

        System.out.println("\n-- 80G RECEIPT --");
        Donor donor = svc.getDonor(fresh.getDonorId());
        System.out.println(reports.eightyGReceipt(fresh, donor));

        System.out.println("-- Amount in words checks --");
        System.out.println("  125000 -> " + CurrencyUtil.inWords(125000));
        System.out.println("  10500000 -> " + CurrencyUtil.inWords(10500000));
        System.out.println("  9999 -> " + CurrencyUtil.inWords(9999));

        // clean up the test donation so seed data stays tidy
        svc.deleteDonation(id);
    }
}

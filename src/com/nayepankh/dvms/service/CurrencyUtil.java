package com.nayepankh.dvms.service;

import java.text.NumberFormat;
import java.util.Locale;

/** Formats money the Indian way and spells amounts out for receipts. */
public final class CurrencyUtil {

    private static final Locale INDIA = Locale.of("en", "IN");
    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(INDIA);

    private static final String[] ONES = {
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
            "Seventeen", "Eighteen", "Nineteen"
    };
    private static final String[] TENS = {
            "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    };

    private CurrencyUtil() {
    }

    /** e.g. 125000.0 -> "₹1,25,000.00" (Indian grouping). */
    public static String format(double amount) {
        return CURRENCY.format(amount);
    }

    /** Compact form without decimals, e.g. "₹1,25,000". */
    public static String formatShort(double amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(INDIA);
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    /** Spells a whole-rupee amount using the Indian numbering system. */
    public static String inWords(long rupees) {
        if (rupees == 0) {
            return "Zero Rupees Only";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(segment((int) (rupees / 10000000), "Crore"));   // crores
        rupees %= 10000000;
        sb.append(segment((int) (rupees / 100000), "Lakh"));      // lakhs
        rupees %= 100000;
        sb.append(segment((int) (rupees / 1000), "Thousand"));    // thousands
        rupees %= 1000;
        sb.append(segment((int) (rupees / 100), "Hundred"));      // hundreds
        rupees %= 100;
        if (rupees > 0) {
            sb.append(twoDigits((int) rupees)).append(" ");
        }
        return sb.toString().trim().replaceAll("\\s+", " ") + " Rupees Only";
    }

    private static String segment(int value, String label) {
        if (value == 0) {
            return "";
        }
        return twoDigits(value) + " " + label + " ";
    }

    private static String twoDigits(int n) {
        if (n < 20) {
            return ONES[n];
        }
        if (n < 100) {
            return (TENS[n / 10] + " " + ONES[n % 10]).trim();
        }
        // values 100..999 reaching here come from the hundreds segment
        return (ONES[n / 100] + " Hundred " + twoDigits(n % 100)).trim();
    }
}

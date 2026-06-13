package com.nayepankh.dvms.db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Owns the single SQLite connection used by the whole application, creates the
 * schema on first launch and seeds realistic sample data so the app is useful
 * the moment it opens.
 *
 * <p>SQLite stores the entire database in one file ({@code data/nayepankh.db}),
 * which keeps the project completely self-contained and portable.</p>
 */
public final class DatabaseManager {

    private static final String DB_DIR = "data";
    private static final String DB_FILE = DB_DIR + File.separator + "nayepankh.db";
    private static final String URL = "jdbc:sqlite:" + DB_FILE;

    private static Connection connection;

    private DatabaseManager() {
    }

    /** Opens the connection (if needed), creates the schema and seeds data. */
    public static synchronized Connection getConnection() {
        if (connection == null) {
            try {
                new File(DB_DIR).mkdirs();
                connection = DriverManager.getConnection(URL);
                try (Statement st = connection.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON");
                }
                createSchema();
                seedIfEmpty();
            } catch (SQLException e) {
                throw new RuntimeException("Unable to initialise the database", e);
            }
        }
        return connection;
    }

    private static void createSchema() throws SQLException {
        String campaigns = """
                CREATE TABLE IF NOT EXISTS campaigns (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    name        TEXT    NOT NULL,
                    category    TEXT    NOT NULL,
                    goal_amount REAL    NOT NULL,
                    start_date  TEXT    NOT NULL,
                    status      TEXT    NOT NULL,
                    description TEXT
                )""";

        String donors = """
                CREATE TABLE IF NOT EXISTS donors (
                    id    INTEGER PRIMARY KEY AUTOINCREMENT,
                    name  TEXT NOT NULL,
                    email TEXT,
                    phone TEXT,
                    pan   TEXT,
                    city  TEXT
                )""";

        String donations = """
                CREATE TABLE IF NOT EXISTS donations (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    donor_id     INTEGER NOT NULL,
                    campaign_id  INTEGER NOT NULL,
                    amount       REAL    NOT NULL,
                    donation_date TEXT   NOT NULL,
                    payment_mode TEXT    NOT NULL,
                    receipt_no   TEXT,
                    FOREIGN KEY (donor_id)    REFERENCES donors(id)    ON DELETE CASCADE,
                    FOREIGN KEY (campaign_id) REFERENCES campaigns(id) ON DELETE CASCADE
                )""";

        String volunteers = """
                CREATE TABLE IF NOT EXISTS volunteers (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    name        TEXT NOT NULL,
                    email       TEXT,
                    phone       TEXT,
                    city        TEXT,
                    skill       TEXT,
                    campaign_id INTEGER,
                    join_date   TEXT,
                    status      TEXT,
                    FOREIGN KEY (campaign_id) REFERENCES campaigns(id) ON DELETE SET NULL
                )""";

        try (Statement st = connection.createStatement()) {
            st.execute(campaigns);
            st.execute(donors);
            st.execute(donations);
            st.execute(volunteers);
        }
    }

    private static void seedIfEmpty() throws SQLException {
        boolean empty;
        try (Statement st = connection.createStatement();
             var rs = st.executeQuery("SELECT COUNT(*) FROM campaigns")) {
            empty = rs.next() && rs.getInt(1) == 0;
        }
        if (!empty) {
            return;
        }

        try (Statement st = connection.createStatement()) {
            // --- Campaigns (mirroring NayePankh's real programme areas) ---
            st.executeUpdate("INSERT INTO campaigns(name,category,goal_amount,start_date,status,description) VALUES "
                    + "('Mid-Day Meal Drive','Food',200000,'2026-01-10','Active','Daily cooked meals for underprivileged children'),"
                    + "('Project Garima - Menstrual Hygiene','Hygiene',150000,'2026-02-01','Active','Sanitary pad distribution and awareness camps'),"
                    + "('Winter Warmth Clothes Drive','Clothing',100000,'2025-11-15','Completed','Blankets and warm clothes for the homeless'),"
                    + "('Shiksha - Education Support','Education',300000,'2026-03-05','Active','School kits, uniforms and tuition for slum children'),"
                    + "('Aarogya Health Camp','Health',120000,'2026-04-01','Active','Free medical check-ups and medicines')");

            // --- Donors (PAN captured for 80G receipts) ---
            st.executeUpdate("INSERT INTO donors(name,email,phone,pan,city) VALUES "
                    + "('Rohan Mehta','rohan.mehta@gmail.com','9811023456','ABCPM1234K','Kanpur'),"
                    + "('Ananya Sharma','ananya.s@outlook.com','9820114567','AAAPS5678L','Lucknow'),"
                    + "('Vikram Patel','vikram.patel@yahoo.com','9712233445','BNZPP9087M','Mumbai'),"
                    + "('Priya Nair','priya.nair@gmail.com','9900112233','CDEPN4321Q','Bengaluru'),"
                    + "('Infosys Foundation','csr@infyfoundation.org','08041234567','AABCI1111R','Bengaluru'),"
                    + "('Sandeep Verma','sandeep.v@gmail.com','9876501234','DEFPV2222S','Delhi'),"
                    + "('Meera Iyer','meera.iyer@gmail.com','9445567788','FGHPI3333T','Chennai'),"
                    + "('Tata Trusts','grants@tatatrusts.org','02266778899','AAATT4444U','Mumbai')");

            // --- Donations ---
            st.executeUpdate("INSERT INTO donations(donor_id,campaign_id,amount,donation_date,payment_mode) VALUES "
                    + "(1,1,5000,'2026-01-12','UPI'),"
                    + "(2,1,2500,'2026-01-15','Card'),"
                    + "(5,4,100000,'2026-03-08','Net Banking'),"
                    + "(3,2,7500,'2026-02-05','UPI'),"
                    + "(4,2,3000,'2026-02-09','Card'),"
                    + "(6,3,1500,'2025-11-20','Cash'),"
                    + "(7,4,12000,'2026-03-11','Net Banking'),"
                    + "(8,5,50000,'2026-04-03','Net Banking'),"
                    + "(1,5,2000,'2026-04-06','UPI'),"
                    + "(2,4,4500,'2026-03-18','UPI'),"
                    + "(3,1,6000,'2026-01-22','Cheque'),"
                    + "(4,3,2200,'2025-11-25','Card'),"
                    + "(6,2,1800,'2026-02-14','UPI'),"
                    + "(7,5,3300,'2026-04-10','Card'),"
                    + "(5,1,25000,'2026-01-28','Net Banking'),"
                    + "(8,4,40000,'2026-03-25','Net Banking'),"
                    + "(1,2,1200,'2026-02-20','UPI'),"
                    + "(3,5,5500,'2026-04-12','UPI')");

            // Receipt numbers in the format NPF/<year>/<6-digit id>
            st.executeUpdate("UPDATE donations SET receipt_no = "
                    + "'NPF/' || strftime('%Y', donation_date) || '/' || printf('%06d', id)");

            // --- Volunteers (NayePankh is student/intern-led) ---
            st.executeUpdate("INSERT INTO volunteers(name,email,phone,city,skill,campaign_id,join_date,status) VALUES "
                    + "('Aditya Singh','aditya.singh@gmail.com','9123456780','Kanpur','Teaching',4,'2026-01-05','Active'),"
                    + "('Sneha Gupta','sneha.g@gmail.com','9234567801','Lucknow','Fundraising',1,'2026-01-08','Active'),"
                    + "('Karan Malhotra','karan.m@gmail.com','9345678012','Delhi','Social Media',2,'2026-02-02','Active'),"
                    + "('Ishita Rao','ishita.rao@gmail.com','9456780123','Bengaluru','Content Writing',4,'2026-02-10','Active'),"
                    + "('Mohit Yadav','mohit.y@gmail.com','9567801234','Kanpur','Field Work',1,'2026-01-15','Active'),"
                    + "('Tanya Bhatt','tanya.b@gmail.com','9678012345','Mumbai','Event Management',5,'2026-04-02','Active'),"
                    + "('Rahul Dubey','rahul.d@gmail.com','9780123456','Kanpur','Logistics',3,'2025-11-12','Inactive'),"
                    + "('Pooja Reddy','pooja.r@gmail.com','9801234567','Hyderabad','Medical',5,'2026-04-04','Active'),"
                    + "('Arjun Kapoor','arjun.k@gmail.com','9012345678','Pune','Teaching',4,'2026-03-01','Active'),"
                    + "('Nisha Jain','nisha.j@gmail.com','9101234567','Kanpur','Fundraising',2,'2026-02-06','Active')");
        }
    }

    /** Closes the shared connection. Safe to call on application exit. */
    public static synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // closing on shutdown; nothing useful to do
            } finally {
                connection = null;
            }
        }
    }
}

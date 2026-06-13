package com.nayepankh.dvms.model;

/**
 * A person or organisation that contributes money to the foundation.
 * The PAN field is captured because NayePankh is an 80G-certified NGO and
 * tax-deduction receipts require the donor's PAN.
 */
public class Donor {

    private int id;          // primary key, 0 until persisted
    private String name;
    private String email;
    private String phone;
    private String pan;      // optional, needed for 80G receipts
    private String city;

    public Donor() {
    }

    public Donor(int id, String name, String email, String phone, String pan, String city) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.pan = pan;
        this.city = city;
    }

    public Donor(String name, String email, String phone, String pan, String city) {
        this(0, name, email, phone, pan, city);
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

    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    @Override
    public String toString() {
        return name + " (#" + id + ")";
    }
}

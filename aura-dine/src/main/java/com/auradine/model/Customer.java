package com.auradine.model;

/** Base customer POJO: private fields, default constructor, getters/setters. */
public class Customer {

    private String customerId;
    private String name;
    private String phone;
    private String password;
    private double totalSpent;

    public Customer() { }

    public Customer(String customerId, String name, String phone, String password, double totalSpent) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.password = password;
        this.totalSpent = totalSpent;
    }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(double totalSpent) { this.totalSpent = totalSpent; }
}

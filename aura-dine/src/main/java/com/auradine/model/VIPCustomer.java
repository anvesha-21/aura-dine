package com.auradine.model;

/** Inheritance: a VIPCustomer IS a Customer with an extra loyalty tier. */
public class VIPCustomer extends Customer {

    private VipTier tier;

    public VIPCustomer() { }

    public VIPCustomer(Customer base, VipTier tier) {
        super(base.getCustomerId(), base.getName(), base.getPhone(), base.getPassword(), base.getTotalSpent());
        this.tier = tier;
    }

    public VipTier getTier() { return tier; }
    public void setTier(VipTier tier) { this.tier = tier; }

    public double getDiscountRate() { return tier == null ? 0.0 : tier.getDiscountRate(); }

    public String getBadge() { return tier == VipTier.PLATINUM ? "PLATINUM VIP" : "GOLD VIP"; }
}

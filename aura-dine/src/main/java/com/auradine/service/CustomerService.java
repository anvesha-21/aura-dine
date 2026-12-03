package com.auradine.service;

import com.auradine.model.Customer;
import com.auradine.model.VIPCustomer;
import com.auradine.model.VipTier;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Customer registration, login, spend tracking and VIP classification. */
@Service
public class CustomerService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");

    private final AtomicInteger idSequence = new AtomicInteger(101);
    private final Map<String, Customer> customersById = new LinkedHashMap<>();

    public synchronized Customer signUp(String name, String phone, String password) {
        validate(name, phone, password);
        if (findByPhone(phone).isPresent()) {
            throw new IllegalArgumentException("This phone number is already registered.");
        }
        Customer customer = new Customer("CUST-" + idSequence.getAndIncrement(), name.trim(), phone, password, 0);
        customersById.put(customer.getCustomerId(), customer);
        return customer;
    }

    /** NOTE: passwords are stored in plain text for this demo. Use BCrypt in production. */
    public synchronized Optional<Customer> login(String phone, String password) {
        return findByPhone(phone).filter(c -> c.getPassword().equals(password));
    }

    public synchronized Optional<Customer> findById(String customerId) {
        return Optional.ofNullable(customersById.get(customerId));
    }

    public synchronized Optional<Customer> findByPhone(String phone) {
        return customersById.values().stream()
                .filter(c -> c.getPhone().equals(phone))
                .findFirst();
    }

    /** Adds spend and upgrades the customer to a VIP tier when a threshold is crossed. */
    public synchronized Customer recordSpend(String customerId, double amount) {
        Customer customer = customersById.get(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Unknown customer: " + customerId);
        }
        customer.setTotalSpent(customer.getTotalSpent() + amount);

        VipTier tier = VipTier.forSpend(customer.getTotalSpent());
        if (tier != null) {
            if (customer instanceof VIPCustomer) {
                ((VIPCustomer) customer).setTier(tier);
            } else {
                customer = new VIPCustomer(customer, tier);   // inheritance: promote Customer -> VIPCustomer
                customersById.put(customerId, customer);
            }
        }
        return customer;
    }

    /** Java 8 streams: VIP members sorted by lifetime spend, highest first. */
    public synchronized List<VIPCustomer> getVipMembers() {
        return customersById.values().stream()
                .filter(c -> c instanceof VIPCustomer)
                .map(VIPCustomer.class::cast)
                .sorted(Comparator.comparingDouble(Customer::getTotalSpent).reversed())
                .collect(Collectors.toList());
    }

    private void validate(String name, String phone, String password) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required.");
        }
        if (name.trim().length() > 20) {
            throw new IllegalArgumentException("Name must be 20 characters or fewer.");
        }
        if (phone == null || !PHONE_PATTERN.matcher(phone).matches()) {
            throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
    }
}

package com.auradine.service;

import com.auradine.model.CartItem;
import com.auradine.model.Customer;
import com.auradine.model.Order;
import com.auradine.model.VIPCustomer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/** Zero-wait ordering: reserves the table, applies VIP discounts and records spend. */
@Service
public class OrderService {

    private final AtomicInteger sequence = new AtomicInteger(1001);
    private final List<Order> orders = new CopyOnWriteArrayList<>();

    @Autowired
    private CustomerService customerService;

    @Autowired
    private TableService tableService;

    public synchronized Order placeOrder(Customer sessionCustomer, List<CartItem> cart, int tableNumber) {
        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty.");
        }

        // Trust the stored record, not the session copy, so VIP tier changes are honoured.
        Customer customer = customerService.findById(sessionCustomer.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer account not found."));

        if (!tableService.reserve(tableNumber)) {
            throw new IllegalArgumentException("Table " + tableNumber + " is not available.");
        }

        double subtotal = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
        double rate = customer instanceof VIPCustomer ? ((VIPCustomer) customer).getDiscountRate() : 0.0;
        double discount = Math.round(subtotal * rate * 100.0) / 100.0;

        Order order = new Order();
        order.setOrderId("AD-" + sequence.getAndIncrement());
        order.setCustomerId(customer.getCustomerId());
        order.setCustomerName(customer.getName());
        order.setTableNumber(tableNumber);
        order.setItems(new ArrayList<>(cart));
        order.setSubtotal(subtotal);
        order.setDiscount(discount);
        order.setTotal(subtotal - discount);
        order.setPlacedAt(LocalDateTime.now());
        order.setStatus("PREPARING");

        orders.add(order);
        customerService.recordSpend(customer.getCustomerId(), order.getTotal());
        return order;
    }
}

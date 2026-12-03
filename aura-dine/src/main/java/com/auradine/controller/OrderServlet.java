package com.auradine.controller;

import com.auradine.model.CartItem;
import com.auradine.model.Customer;
import com.auradine.model.Order;
import com.auradine.service.CustomerService;
import com.auradine.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

@WebServlet("/order")
public class OrderServlet extends BaseServlet {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CustomerService customerService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        Customer customer = currentCustomer(req);
        List<CartItem> cart = getCart(session);
        try {
            int table = Integer.parseInt(req.getParameter("table"));
            Order order = orderService.placeOrder(customer, cart, table);
            cart.clear();

            // Refresh the session copy so tier/spend changes show immediately
            customerService.findById(customer.getCustomerId())
                    .ifPresent(updated -> session.setAttribute(SESSION_CUSTOMER, updated));

            req.setAttribute("order", order);
            req.getRequestDispatcher("/WEB-INF/views/order.jsp").forward(req, resp);
        } catch (IllegalArgumentException ex) {
            resp.sendRedirect(req.getContextPath() + "/menu?error="
                    + URLEncoder.encode(ex.getMessage(), "UTF-8"));
        }
    }
}

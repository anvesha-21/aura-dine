package com.auradine.controller;

import com.auradine.model.CartItem;
import com.auradine.model.MenuItem;
import com.auradine.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;
import java.util.Optional;

/** Session-based cart: add, update quantity, remove, clear. */
@WebServlet("/cart")
public class CartServlet extends BaseServlet {

    private static final int MAX_QUANTITY = 20;

    @Autowired
    private MenuService menuService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<CartItem> cart = getCart(req.getSession());
        String action = req.getParameter("action");
        try {
            if ("add".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                MenuItem item = menuService.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Dish not found."));
                Optional<CartItem> existing = findInCart(cart, id);
                if (existing.isPresent()) {
                    existing.get().setQuantity(existing.get().getQuantity() + 1);
                } else {
                    cart.add(new CartItem(item, 1));
                }
            } else if ("update".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                int quantity = Integer.parseInt(req.getParameter("quantity"));
                if (quantity > MAX_QUANTITY) {
                    throw new IllegalArgumentException("Maximum " + MAX_QUANTITY + " of a dish per order.");
                }
                findInCart(cart, id).ifPresent(ci -> {
                    if (quantity <= 0) cart.remove(ci);
                    else ci.setQuantity(quantity);
                });
            } else if ("remove".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                cart.removeIf(ci -> ci.getItem().getId() == id);
            } else if ("clear".equals(action)) {
                cart.clear();
            } else {
                throw new IllegalArgumentException("Unknown cart action.");
            }
            resp.sendRedirect(req.getContextPath() + "/menu");
        } catch (IllegalArgumentException ex) {   // NumberFormatException is a subclass
            resp.sendRedirect(req.getContextPath() + "/menu?error="
                    + URLEncoder.encode(ex.getMessage(), "UTF-8"));
        }
    }

    private Optional<CartItem> findInCart(List<CartItem> cart, int id) {
        return cart.stream().filter(ci -> ci.getItem().getId() == id).findFirst();
    }
}

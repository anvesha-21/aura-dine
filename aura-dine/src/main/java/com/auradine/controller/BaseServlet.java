package com.auradine.controller;

import com.auradine.config.AppContextListener;
import com.auradine.model.CartItem;
import com.auradine.model.Customer;
import org.springframework.context.ApplicationContext;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

/**
 * Base controller. Servlets are created by Tomcat, not Spring, so init() asks the
 * Spring container to inject @Autowired dependencies into this instance.
 */
public abstract class BaseServlet extends HttpServlet {

    public static final String SESSION_CUSTOMER = "customer";
    public static final String SESSION_CART = "cart";

    @Override
    public void init() throws ServletException {
        ApplicationContext ctx =
                (ApplicationContext) getServletContext().getAttribute(AppContextListener.CONTEXT_KEY);
        if (ctx == null) {
            throw new ServletException("Spring context is not initialised.");
        }
        ctx.getAutowireCapableBeanFactory().autowireBean(this);
    }

    @SuppressWarnings("unchecked")
    protected List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(SESSION_CART);
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute(SESSION_CART, cart);
        }
        return cart;
    }

    protected Customer currentCustomer(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (Customer) session.getAttribute(SESSION_CUSTOMER);
    }
}

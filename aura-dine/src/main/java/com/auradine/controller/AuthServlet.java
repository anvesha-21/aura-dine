package com.auradine.controller;

import com.auradine.model.Customer;
import com.auradine.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;

/** Sign-up, login (with a remember-me cookie) and logout. */
@WebServlet("/auth")
public class AuthServlet extends BaseServlet {

    private static final int SESSION_TIMEOUT_SECONDS = 30 * 60;
    private static final int REMEMBER_SECONDS = 30 * 24 * 60 * 60;

    @Autowired
    private CustomerService customerService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("signup".equals(action)) {
            handleSignUp(req, resp);
        } else if ("login".equals(action)) {
            handleLogin(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("logout".equals(req.getParameter("action"))) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
        } else {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
        }
    }

    private void handleSignUp(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String name = req.getParameter("name");
        String phone = req.getParameter("phone");
        String password = req.getParameter("password");
        try {
            Customer customer = customerService.signUp(name, phone, password);
            startSession(req, customer);
            resp.sendRedirect(req.getContextPath() + "/menu");
        } catch (IllegalArgumentException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("prevName", name);
            req.setAttribute("prevPhone", phone);
            req.getRequestDispatcher("/signup.jsp").forward(req, resp);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String phone = req.getParameter("phone");
        String password = req.getParameter("password");
        Optional<Customer> customer = customerService.login(phone, password);

        if (customer.isPresent()) {
            startSession(req, customer.get());

            Cookie remember = new Cookie("auraDineLastPhone", customer.get().getPhone());
            remember.setMaxAge(REMEMBER_SECONDS);
            remember.setHttpOnly(true);
            remember.setPath(req.getContextPath() + "/");
            resp.addCookie(remember);

            resp.sendRedirect(req.getContextPath() + "/menu");
        } else {
            req.setAttribute("error", "Invalid phone number or password.");
            req.setAttribute("prevPhone", phone);
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }

    /** Rotates the session id on login (prevents session fixation), then stores the customer. */
    private void startSession(HttpServletRequest req, Customer customer) {
        if (req.getSession(false) != null) {
            req.changeSessionId();
        }
        HttpSession session = req.getSession(true);
        session.setAttribute(SESSION_CUSTOMER, customer);
        session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
    }
}

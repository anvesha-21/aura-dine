package com.auradine.controller;

import com.auradine.model.VIPCustomer;
import com.auradine.model.VipTier;
import com.auradine.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** VIP dashboard: tier counts computed with Java 8 streams and lambdas. */
@WebServlet("/vip")
public class VipServlet extends BaseServlet {

    @Autowired
    private CustomerService customerService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<VIPCustomer> members = customerService.getVipMembers();

        int goldCount = (int) members.stream().filter(m -> m.getTier() == VipTier.GOLD).count();
        int platinumCount = (int) members.stream().filter(m -> m.getTier() == VipTier.PLATINUM).count();

        req.setAttribute("vipMembers", members);
        req.setAttribute("goldCount", goldCount);
        req.setAttribute("platinumCount", platinumCount);
        req.getRequestDispatcher("/WEB-INF/views/vip.jsp").forward(req, resp);
    }
}

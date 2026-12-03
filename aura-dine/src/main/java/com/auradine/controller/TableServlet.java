package com.auradine.controller;

import com.auradine.service.TableService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

@WebServlet("/tables")
public class TableServlet extends BaseServlet {

    @Autowired
    private TableService tableService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("tableStates", tableService.getTableStates());
        req.getRequestDispatcher("/WEB-INF/views/tables.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        String message;
        try {
            int table = Integer.parseInt(req.getParameter("table"));
            if ("reserve".equals(action)) {
                message = tableService.reserve(table)
                        ? "Table " + table + " is now occupied."
                        : "Table " + table + " is already occupied.";
            } else if ("release".equals(action)) {
                message = tableService.release(table)
                        ? "Table " + table + " is now available."
                        : "Table " + table + " was already available.";
            } else {
                message = "Unknown action.";
            }
        } catch (IllegalArgumentException ex) {
            message = ex.getMessage();
        }
        resp.sendRedirect(req.getContextPath() + "/tables?notice=" + URLEncoder.encode(message, "UTF-8"));
    }
}

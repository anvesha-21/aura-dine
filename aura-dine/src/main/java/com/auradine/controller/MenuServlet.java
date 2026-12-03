package com.auradine.controller;

import com.auradine.service.MenuService;
import com.auradine.service.TableService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/menu")
public class MenuServlet extends BaseServlet {

    @Autowired
    private MenuService menuService;

    @Autowired
    private TableService tableService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("items", menuService.getAll());
        req.setAttribute("categories", menuService.getCategories());
        req.setAttribute("tableStates", tableService.getTableStates());
        req.getRequestDispatcher("/WEB-INF/views/menu.jsp").forward(req, resp);
    }
}

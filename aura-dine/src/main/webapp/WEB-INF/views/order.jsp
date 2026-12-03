<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.auradine.model.*, com.auradine.util.HtmlUtil, java.time.format.DateTimeFormatter" %>
<%
    String pageTitle = "Order Confirmed";
    Order order = (Order) request.getAttribute("order");
%>
<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-light py-5">
    <div class="container" style="max-width: 680px;">
        <p class="eyebrow text-center" style="color:#D4AF37">Order Placed</p>
        <h2 class="text-center fw-bold mb-4">Thank you, <%= HtmlUtil.escape(order.getCustomerName()) %></h2>

        <div class="card-light">
            <div class="d-flex justify-content-between flex-wrap mb-3">
                <div><strong>Order ID:</strong> <%= order.getOrderId() %></div>
                <div><strong>Table:</strong> <%= order.getTableNumber() %></div>
                <div><strong>Status:</strong> <span class="badge bg-warning text-dark"><%= order.getStatus() %></span></div>
            </div>
            <small class="text-muted">Placed <%= order.getPlacedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")) %></small>

            <table class="table mt-3 align-middle">
                <thead><tr><th>Dish</th><th class="text-center">Qty</th><th class="text-end">Amount</th></tr></thead>
                <tbody>
                <% for (CartItem ci : order.getItems()) { %>
                    <tr>
                        <td><%= HtmlUtil.escape(ci.getItem().getName()) %></td>
                        <td class="text-center"><%= ci.getQuantity() %></td>
                        <td class="text-end"><%= HtmlUtil.money(ci.getSubtotal()) %></td>
                    </tr>
                <% } %>
                </tbody>
            </table>

            <div class="d-flex justify-content-between"><span>Subtotal</span><span><%= HtmlUtil.money(order.getSubtotal()) %></span></div>
            <% if (order.getDiscount() > 0) { %>
            <div class="d-flex justify-content-between text-success"><span>VIP discount</span><span>&minus;<%= HtmlUtil.money(order.getDiscount()) %></span></div>
            <% } %>
            <div class="d-flex justify-content-between fw-bold fs-5 border-top pt-2 mt-2">
                <span>Total</span><span style="color:#FF6B00"><%= HtmlUtil.money(order.getTotal()) %></span>
            </div>
        </div>

        <div class="text-center mt-4">
            <a class="btn btn-aura btn-lg" href="<%= ctx %>/menu">Order More</a>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.auradine.model.*, com.auradine.util.HtmlUtil" %>
<%!
    // DECLARATIVE TAG: helper method on the generated servlet class.
    private double cartTotal(List<CartItem> cart) {
        double total = 0;
        if (cart != null) {
            for (CartItem ci : cart) total += ci.getSubtotal();
        }
        return total;
    }
%>
<%
    // SCRIPTLET: read model data forwarded by MenuServlet and the session cart.
    String pageTitle = "Menu";
    List<MenuItem> items = (List<MenuItem>) request.getAttribute("items");
    List<String> categories = (List<String>) request.getAttribute("categories");
    int[] tableStates = (int[]) request.getAttribute("tableStates");
    List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
    String error = request.getParameter("error");
    double total = cartTotal(cart);
    boolean anyTableFree = false;
    for (int s : tableStates) if (s == 0) anyTableFree = true;
%>
<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-dark py-5">
    <div class="container">
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4">
            <div>
                <p class="eyebrow mb-1">Zero-Wait Digital Menu</p>
                <h2 class="text-gold mb-0">Pure Vegetarian Menu</h2>
            </div>
            <div class="d-flex flex-wrap gap-2">
                <button type="button" class="btn btn-sm btn-outline-gold filter-btn active" data-filter="all">All</button>
                <% for (String category : categories) { %>
                    <button type="button" class="btn btn-sm btn-outline-gold filter-btn"
                            data-filter="<%= HtmlUtil.escape(category) %>"><%= HtmlUtil.escape(category) %></button>
                <% } %>
            </div>
        </div>

        <% if (error != null) { %>
            <div class="alert alert-warning"><%= HtmlUtil.escape(error) %></div>
        <% } %>

        <div class="row g-4">
            <div class="col-lg-8">
                <div class="row g-4">
                    <% for (MenuItem item : items) { %>
                    <div class="col-md-6 dish-item" data-category="<%= HtmlUtil.escape(item.getCategory()) %>">
                        <div class="card-dark h-100 d-flex flex-column">
                            <div class="dish-media mb-3">
                                <span class="dish-fallback"><%= HtmlUtil.escape(item.getName()) %></span>
                                <img src="<%= ctx %>/<%= HtmlUtil.escape(item.getImageUrl()) %>"
                                     alt="<%= HtmlUtil.escape(item.getName()) %>" loading="lazy">
                            </div>
                            <div class="d-flex justify-content-between align-items-start gap-2">
                                <h5 class="mb-1"><span class="veg-badge me-2" title="Pure vegetarian"></span><%= HtmlUtil.escape(item.getName()) %></h5>
                                <span class="dish-price"><%= HtmlUtil.money(item.getPrice()) %></span>
                            </div>
                            <p class="small text-light-soft flex-grow-1"><%= HtmlUtil.escape(item.getDescription()) %></p>
                            <form method="post" action="<%= ctx %>/cart" class="mt-auto">
                                <input type="hidden" name="action" value="add">
                                <input type="hidden" name="id" value="<%= item.getId() %>">
                                <button type="submit" class="btn btn-aura w-100">Add to Cart</button>
                            </form>
                        </div>
                    </div>
                    <% } %>
                </div>
            </div>

            <div class="col-lg-4">
                <div class="card-dark cart-sticky">
                    <h4 class="text-gold">Your Order</h4>

                    <% if (navCustomer == null) { %>
                        <p class="text-light-soft">Please <a href="<%= ctx %>/login.jsp" class="text-gold">log in</a> to place an order.</p>
                    <% } else if (cart == null || cart.isEmpty()) { %>
                        <p class="text-light-soft">Your cart is empty. Add a dish to begin.</p>
                    <% } else { %>
                        <% for (CartItem ci : cart) { %>
                        <div class="d-flex justify-content-between align-items-center mb-3 gap-2">
                            <div>
                                <div><%= HtmlUtil.escape(ci.getItem().getName()) %></div>
                                <small class="text-light-soft"><%= HtmlUtil.money(ci.getItem().getPrice()) %> each</small>
                            </div>
                            <div class="d-flex align-items-center gap-2">
                                <form method="post" action="<%= ctx %>/cart" class="d-flex align-items-center gap-2 mb-0">
                                    <input type="hidden" name="action" value="update">
                                    <input type="hidden" name="id" value="<%= ci.getItem().getId() %>">
                                    <button type="submit" name="quantity" value="<%= ci.getQuantity() - 1 %>" class="btn btn-sm btn-outline-gold">&minus;</button>
                                    <span class="px-1"><%= ci.getQuantity() %></span>
                                    <button type="submit" name="quantity" value="<%= ci.getQuantity() + 1 %>" class="btn btn-sm btn-outline-gold">+</button>
                                </form>
                                <span class="dish-price small"><%= HtmlUtil.money(ci.getSubtotal()) %></span>
                            </div>
                        </div>
                        <% } %>

                        <div class="d-flex justify-content-between border-top border-secondary pt-3 mb-1">
                            <strong>Subtotal</strong>
                            <span class="dish-price"><%= HtmlUtil.money(total) %></span>
                        </div>
                        <p class="small text-light-soft">VIP members receive an automatic discount at checkout.</p>

                        <form method="post" action="<%= ctx %>/order" class="mt-3">
                            <label class="form-label">Choose an available table</label>
                            <select name="table" class="form-select form-control-dark mb-3" required <%= anyTableFree ? "" : "disabled" %>>
                                <% for (int i = 0; i < tableStates.length; i++) {
                                       if (tableStates[i] == 0) { %>
                                    <option value="<%= i + 1 %>">Table <%= i + 1 %></option>
                                <%     }
                                   } %>
                            </select>
                            <button type="submit" class="btn btn-aura w-100 btn-lg" <%= anyTableFree ? "" : "disabled" %>>
                                <%= anyTableFree ? "Place Zero-Wait Order" : "No tables free" %>
                            </button>
                        </form>
                    <% } %>
                </div>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

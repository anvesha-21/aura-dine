<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.auradine.model.*, com.auradine.util.HtmlUtil" %>
<%
    String pageTitle = "VIP Members";
    List<VIPCustomer> members = (List<VIPCustomer>) request.getAttribute("vipMembers");
    int goldCount = (Integer) request.getAttribute("goldCount");
    int platinumCount = (Integer) request.getAttribute("platinumCount");
%>
<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-dark py-5">
    <div class="container">
        <p class="eyebrow mb-1">Loyalty Programme</p>
        <h2 class="text-gold mb-4">VIP Members</h2>

        <div class="row g-4 mb-4">
            <div class="col-md-4"><div class="card-dark text-center"><h3 class="text-gold mb-0"><%= goldCount %></h3><small>Gold members</small></div></div>
            <div class="col-md-4"><div class="card-dark text-center"><h3 class="mb-0"><%= platinumCount %></h3><small>Platinum members</small></div></div>
            <div class="col-md-4"><div class="card-dark text-center"><h3 class="mb-0"><%= members.size() %></h3><small>Total VIPs</small></div></div>
        </div>

        <div class="row g-4 mb-4">
            <% for (VipTier tier : VipTier.values()) { %>
            <div class="col-md-6">
                <div class="card-dark">
                    <h5 class="text-gold mb-1"><%= tier.name() %></h5>
                    <p class="text-light-soft mb-0">Spend <%= HtmlUtil.money(tier.getThreshold()) %>+ lifetime &middot;
                        <%= Math.round(tier.getDiscountRate() * 100) %>% off every order</p>
                </div>
            </div>
            <% } %>
        </div>

        <div class="card-dark p-0 overflow-hidden">
            <div class="table-responsive">
                <table class="table table-dark table-hover mb-0 align-middle">
                    <thead><tr><th>ID</th><th>Name</th><th>Tier</th><th class="text-end">Lifetime spend</th></tr></thead>
                    <tbody>
                    <% if (members.isEmpty()) { %>
                        <tr><td colspan="4" class="text-center text-light-soft py-4">No VIP members yet. Dine with us to qualify.</td></tr>
                    <% } %>
                    <% for (VIPCustomer m : members) { %>
                        <tr>
                            <td><%= m.getCustomerId() %></td>
                            <td><%= HtmlUtil.escape(m.getName()) %></td>
                            <td><span class="badge <%= m.getTier() == VipTier.PLATINUM ? "badge-platinum" : "badge-gold" %>"><%= m.getBadge() %></span></td>
                            <td class="text-end"><%= HtmlUtil.money(m.getTotalSpent()) %></td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

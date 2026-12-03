<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.auradine.util.HtmlUtil" %>
<%
    String pageTitle = "Tables";
    int[] tableStates = (int[]) request.getAttribute("tableStates");
    String notice = request.getParameter("notice");
%>
<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-dark py-5">
    <div class="container">
        <p class="eyebrow mb-1">Live Floor Plan</p>
        <h2 class="text-gold">Table Status</h2>
        <p class="text-light-soft mb-1">
            <span class="legend-dot legend-available"></span> Available &nbsp;&nbsp;
            <span class="legend-dot legend-occupied"></span> Occupied
        </p>

        <% if (notice != null) { %>
            <div class="alert alert-dark border-warning mt-3"><%= HtmlUtil.escape(notice) %></div>
        <% } %>

        <div class="row g-4 mt-1">
            <% for (int i = 0; i < tableStates.length; i++) {
                   int tableNo = i + 1;
                   boolean occupied = tableStates[i] == 1; %>
            <div class="col-6 col-md-4 col-lg">
                <div class="table-tile <%= occupied ? "occupied" : "available" %>">
                    <div class="table-number">T<%= tableNo %></div>
                    <div class="status fw-semibold mb-3"><%= occupied ? "Occupied" : "Available" %></div>
                    <% if (occupied) { %>
                        <form method="post" action="<%= ctx %>/tables" data-confirm="Mark table <%= tableNo %> as available?">
                            <input type="hidden" name="action" value="release">
                            <input type="hidden" name="table" value="<%= tableNo %>">
                            <button type="submit" class="btn btn-sm btn-outline-gold w-100">Release</button>
                        </form>
                    <% } else { %>
                        <form method="post" action="<%= ctx %>/tables">
                            <input type="hidden" name="action" value="reserve">
                            <input type="hidden" name="table" value="<%= tableNo %>">
                            <button type="submit" class="btn btn-sm btn-aura w-100">Reserve</button>
                        </form>
                    <% } %>
                </div>
            </div>
            <% } %>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

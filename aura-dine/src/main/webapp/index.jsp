<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="org.springframework.context.ApplicationContext, com.auradine.service.TableService, com.auradine.util.HtmlUtil" %>
<%!
    // DECLARATIVE TAG <%! %>: fields and methods compiled into the generated servlet class.
    private static final double SIGNATURE_PRICE = 250;

    private String greeting(boolean newVisitor, String name) {
        if (name != null) return "Welcome back, " + HtmlUtil.escape(name) + ".";
        return newVisitor ? "Welcome to Aura Dine." : "Welcome back.";
    }
%>
<%
    // SCRIPTLET <% %>: Java logic executed on every request, using implicit objects.
    String pageTitle = "Home";
    response.setHeader("X-Aura-Dine", "1.0");                                       // response
    ApplicationContext appCtx = (ApplicationContext) application.getAttribute("auraDineContext"); // application
    TableService tableService = appCtx.getBean(TableService.class);                 // Spring bean lookup
    int[] states = tableService.getTableStates();
    int available = 0;
    for (int state : states) {
        if (state == 0) available++;
    }
    boolean newVisitor = session.isNew();                                           // session
    com.auradine.model.Customer visitor = (com.auradine.model.Customer) session.getAttribute("customer");
    String welcome = greeting(newVisitor, visitor == null ? null : visitor.getName());
%>
<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-dark hero">
    <div class="container text-center">
        <p class="eyebrow">100% Pure Vegetarian · Fine Dining</p>
        <h1 class="display-4 text-gold">Aura Dine</h1>
        <p class="lead">Zero-wait ordering, a live table grid and VIP rewards, all in one place.</p>
        <p class="text-light-soft"><%= welcome %></p>
        <div class="d-flex gap-3 justify-content-center flex-wrap mt-4">
            <a class="btn btn-aura btn-lg" href="<%= ctx %>/menu">Explore the Menu</a>
            <a class="btn btn-outline-gold btn-lg" href="<%= ctx %>/tables">View Tables</a>
        </div>
    </div>
</section>

<section class="section-light py-5">
    <div class="container">
        <div class="row g-4 text-center">
            <div class="col-md-4">
                <div class="stat-card">
                    <h3 class="fw-bold"><%= available %> / <%= states.length %></h3>
                    <p class="mb-0">Tables available right now</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="stat-card">
                    <h3 class="fw-bold">Zero Wait</h3>
                    <p class="mb-0">Order from your table and it goes straight to the kitchen</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="stat-card">
                    <h3 class="fw-bold">From <%= HtmlUtil.money(SIGNATURE_PRICE) %></h3>
                    <p class="mb-0">Signature vegetarian dishes, prepared fresh</p>
                </div>
            </div>
        </div>
    </div>
</section>

<section class="section-dark py-5">
    <div class="container">
        <div class="row g-4">
            <div class="col-md-4">
                <div class="card-dark h-100">
                    <h5 class="text-gold">Interactive Floor Plan</h5>
                    <p class="text-light-soft mb-0">Five tables tracked live. Green and gold are open, orange is seated.</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card-dark h-100">
                    <h5 class="text-gold">Digital Menu</h5>
                    <p class="text-light-soft mb-0">Browse pure-vegetarian dishes, build a cart and place an order instantly.</p>
                </div>
            </div>
            <div class="col-md-4">
                <div class="card-dark h-100">
                    <h5 class="text-gold">VIP Tiers</h5>
                    <p class="text-light-soft mb-0">Gold and Platinum members earn automatic order discounts as they dine with us.</p>
                </div>
            </div>
        </div>
    </div>
</section>

<% out.println("<!-- Rendered by JSP at " + new java.util.Date() + " -->"); %>
<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.auradine.util.HtmlUtil" %>
<%
    String pageTitle = "Login";
    String prevPhone = (String) request.getAttribute("prevPhone");
    String error = (String) request.getAttribute("error");
    if (error == null) error = request.getParameter("error");

    // Remember-me: read the cookie set at last login
    String rememberedPhone = "";
    Cookie[] cookies = request.getCookies();
    if (cookies != null) {
        for (Cookie c : cookies) {
            if ("auraDineLastPhone".equals(c.getName())) rememberedPhone = c.getValue();
        }
    }
    if (prevPhone != null) rememberedPhone = prevPhone;
%>
<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-dark py-5">
    <div class="container" style="max-width: 460px;">
        <p class="eyebrow text-center">Member Access</p>
        <h2 class="text-gold text-center mb-4">Welcome Back</h2>

        <% if (error != null) { %>
            <div class="alert alert-warning"><%= HtmlUtil.escape(error) %></div>
        <% } %>

        <form method="post" action="<%= ctx %>/auth" class="card-dark">
            <input type="hidden" name="action" value="login">
            <div class="mb-3">
                <label class="form-label">Phone number</label>
                <input type="tel" name="phone" class="form-control form-control-dark" required
                       pattern="\d{10}" maxlength="10" placeholder="10-digit mobile"
                       value="<%= HtmlUtil.escape(rememberedPhone) %>">
            </div>
            <div class="mb-4">
                <label class="form-label">Password</label>
                <input type="password" name="password" class="form-control form-control-dark" required minlength="8">
            </div>
            <button type="submit" class="btn btn-aura w-100 btn-lg">Log In</button>
            <p class="text-center small mt-3 mb-0 text-light-soft">
                New here? <a href="<%= ctx %>/signup.jsp" class="text-gold">Create an account</a>
            </p>
        </form>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.auradine.util.HtmlUtil" %>
<%
    String pageTitle = "Sign Up";
    String error = (String) request.getAttribute("error");
    String prevName = (String) request.getAttribute("prevName");
    String prevPhone = (String) request.getAttribute("prevPhone");
%>
<%@ include file="/WEB-INF/views/partials/header.jspf" %>

<section class="section-dark py-5">
    <div class="container" style="max-width: 460px;">
        <p class="eyebrow text-center">Join Aura Dine</p>
        <h2 class="text-gold text-center mb-4">Create Your Account</h2>

        <% if (error != null) { %>
            <div class="alert alert-warning"><%= HtmlUtil.escape(error) %></div>
        <% } %>

        <form method="post" action="<%= ctx %>/auth" class="card-dark">
            <input type="hidden" name="action" value="signup">
            <div class="mb-3">
                <label class="form-label">Full name <small class="text-light-soft">(max 20 characters)</small></label>
                <input type="text" name="name" class="form-control form-control-dark" required maxlength="20"
                       value="<%= HtmlUtil.escape(prevName) %>">
            </div>
            <div class="mb-3">
                <label class="form-label">Phone number <small class="text-light-soft">(10 digits)</small></label>
                <input type="tel" name="phone" class="form-control form-control-dark" required
                       pattern="\d{10}" maxlength="10" value="<%= HtmlUtil.escape(prevPhone) %>">
            </div>
            <div class="mb-4">
                <label class="form-label">Password <small class="text-light-soft">(min 8 characters)</small></label>
                <input type="password" name="password" class="form-control form-control-dark" required minlength="8">
            </div>
            <button type="submit" class="btn btn-aura w-100 btn-lg">Create Account</button>
            <p class="text-center small mt-3 mb-0 text-light-soft">
                Already a member? <a href="<%= ctx %>/login.jsp" class="text-gold">Log in</a>
            </p>
        </form>
    </div>
</section>

<%@ include file="/WEB-INF/views/partials/footer.jspf" %>

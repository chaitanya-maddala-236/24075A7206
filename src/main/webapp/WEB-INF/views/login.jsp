<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.expensetracker.util.HtmlUtils" %>
<%
    String nameValue = (String) request.getAttribute("nameValue");
    String emailValue = (String) request.getAttribute("emailValue");
    String nameError = (String) request.getAttribute("nameError");
    String emailError = (String) request.getAttribute("emailError");
    String message = request.getParameter("message");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Expense Tracker</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body class="auth-page">
<div class="page-shell auth-shell">
    <section class="auth-hero">
        <p class="eyebrow">Welcome back</p>
        <h1>Sign in to Expense Tracker</h1>
        <p class="lead">Enter your name and email to save your profile in SQLite and continue to the expense dashboard.</p>
    </section>

    <section class="panel auth-panel">
        <div class="panel-heading">
            <h2>Login details</h2>
            <p>The form validates both fields before saving them.</p>
        </div>

        <% if (message != null && !message.isBlank()) { %>
        <div class="flash"><%= HtmlUtils.escape(message) %></div>
        <% } %>

        <form class="expense-form auth-form" action="<%= request.getContextPath() %>/login" method="post" id="loginForm" novalidate>
            <label class="full-width">
                <span>Name</span>
                <input type="text" name="name" id="name" maxlength="80" placeholder="Your full name" value="<%= HtmlUtils.escape(nameValue) %>" required>
                <% if (nameError != null && !nameError.isBlank()) { %>
                <small class="field-error"><%= HtmlUtils.escape(nameError) %></small>
                <% } %>
            </label>

            <label class="full-width">
                <span>Email</span>
                <input type="email" name="email" id="email" placeholder="name@example.com" value="<%= HtmlUtils.escape(emailValue) %>" required>
                <% if (emailError != null && !emailError.isBlank()) { %>
                <small class="field-error"><%= HtmlUtils.escape(emailError) %></small>
                <% } %>
            </label>

            <div class="form-actions full-width auth-actions">
                <p class="form-hint">We store your name and email in the local SQLite database.</p>
                <button type="submit">Continue</button>
            </div>
        </form>
    </section>
</div>

<script src="<%= request.getContextPath() %>/assets/js/app.js"></script>
</body>
</html>
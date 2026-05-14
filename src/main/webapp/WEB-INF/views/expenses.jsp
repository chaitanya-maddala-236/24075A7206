<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.expensetracker.model.Expense" %>
<%@ page import="com.expensetracker.model.ExpenseSummary" %>
<%@ page import="com.expensetracker.util.HtmlUtils" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="java.util.List" %>
<%
    List<Expense> expenses = (List<Expense>) request.getAttribute("expenses");
    ExpenseSummary summary = (ExpenseSummary) request.getAttribute("summary");
    String message = request.getParameter("message");
    String today = LocalDate.now().toString();
    String userName = (String) request.getAttribute("userName");
    String userEmail = (String) request.getAttribute("userEmail");
    BigDecimal totalAmount = summary != null && summary.getTotalAmount() != null ? summary.getTotalAmount() : BigDecimal.ZERO;
    long transactionCount = summary != null ? summary.getTransactionCount() : 0L;
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Expense Tracker</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body>
<div class="page-shell">
    <header class="hero">
        <div>
            <p class="eyebrow">Personal finance</p>
            <h1>Expense Tracker</h1>
            <p class="lead">Track spending, keep receipts organized, and review your totals in one simple Tomcat app.</p>
            <% if (userName != null && !userName.isBlank()) { %>
            <p class="user-line">Signed in as <strong><%= HtmlUtils.escape(userName) %></strong><% if (userEmail != null && !userEmail.isBlank()) { %> (<%= HtmlUtils.escape(userEmail) %>)<% } %></p>
            <% } %>
        </div>
        <div class="hero-card">
            <span>Total spent</span>
            <strong>$<%= totalAmount.setScale(2, BigDecimal.ROUND_HALF_UP) %></strong>
            <small><%= transactionCount %> transaction<%= transactionCount == 1 ? "" : "s" %></small>
        </div>
    </header>

    <% if (message != null && !message.isBlank()) { %>
    <div class="flash"><%= HtmlUtils.escape(message) %></div>
    <% } %>

    <main class="layout">
        <section class="panel form-panel">
            <div class="panel-heading">
                <h2>Add expense</h2>
                <p>Capture each purchase as soon as you make it.</p>
            </div>
            <form class="expense-form" action="<%= request.getContextPath() %>/expenses" method="post" id="expenseForm" novalidate>
                <input type="hidden" name="action" value="add">

                <label>
                    <span>Date</span>
                    <input type="date" name="expenseDate" id="expenseDate" value="<%= today %>" required>
                </label>

                <label>
                    <span>Category</span>
                    <input type="text" name="category" id="category" placeholder="Food, transport, bills" maxlength="80" required>
                </label>

                <label class="full-width">
                    <span>Description</span>
                    <textarea name="description" id="description" rows="3" placeholder="Optional note about the purchase"></textarea>
                </label>

                <label>
                    <span>Amount</span>
                    <input type="number" name="amount" id="amount" step="0.01" min="0" placeholder="0.00" required>
                </label>

                <div class="form-actions full-width">
                    <p class="form-hint">Tip: add the exact amount so the dashboard stays accurate.</p>
                    <button type="submit">Save expense</button>
                </div>
            </form>
        </section>

        <section class="panel list-panel">
            <div class="panel-heading">
                <h2>Recent expenses</h2>
                <p>Delete entries you no longer need.</p>
            </div>

            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Date</th>
                        <th>Category</th>
                        <th>Description</th>
                        <th class="amount-col">Amount</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    <% if (expenses == null || expenses.isEmpty()) { %>
                    <tr>
                        <td colspan="5" class="empty-state">No expenses yet. Add your first entry to get started.</td>
                    </tr>
                    <% } else {
                        for (Expense expense : expenses) { %>
                    <tr>
                        <td><%= expense.getExpenseDate() %></td>
                        <td><span class="pill"><%= HtmlUtils.escape(expense.getCategory()) %></span></td>
                        <td class="description-cell"><%= HtmlUtils.escape(expense.getDescription()) %></td>
                        <td class="amount-col">$<%= expense.getAmount().setScale(2, BigDecimal.ROUND_HALF_UP) %></td>
                        <td>
                            <form action="<%= request.getContextPath() %>/expenses" method="post" class="inline-form delete-form">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= expense.getId() %>">
                                <button type="submit" class="ghost-button">Delete</button>
                            </form>
                        </td>
                    </tr>
                    <%   }
                       } %>
                    </tbody>
                </table>
            </div>
        </section>
    </main>
</div>

<script src="<%= request.getContextPath() %>/assets/js/app.js"></script>
</body>
</html>

package com.expensetracker.servlet;

import com.expensetracker.dao.ExpenseDao;
import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseSummary;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet("/expenses")
public class ExpenseServlet extends HttpServlet {
    private final ExpenseDao expenseDao = new ExpenseDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!ensureLoggedIn(request, response)) {
            return;
        }

        try {
            List<Expense> expenses = expenseDao.findAll();
            ExpenseSummary summary = expenseDao.getSummary();
            populateUserDetails(request);
            request.setAttribute("expenses", expenses);
            request.setAttribute("summary", summary);
            forwardToPage(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load expenses", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!ensureLoggedIn(request, response)) {
            return;
        }

        String action = valueOrEmpty(request.getParameter("action")).toLowerCase();
        try {
            if ("delete".equals(action)) {
                handleDelete(request, response);
                return;
            }

            handleCreate(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to update expense data", ex);
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        String dateValue = valueOrEmpty(request.getParameter("expenseDate"));
        String category = valueOrEmpty(request.getParameter("category"));
        String description = valueOrEmpty(request.getParameter("description"));
        String amountValue = valueOrEmpty(request.getParameter("amount"));

        if (dateValue.isBlank() || category.isBlank() || amountValue.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/expenses?message=Date,%20category,%20and%20amount%20are%20required");
            return;
        }

        LocalDate expenseDate;
        BigDecimal amount;
        try {
            expenseDate = LocalDate.parse(dateValue);
            amount = new BigDecimal(amountValue).setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (DateTimeParseException | NumberFormatException ex) {
            response.sendRedirect(request.getContextPath() + "/expenses?message=Please%20enter%20a%20valid%20date%20and%20amount");
            return;
        }

        if (amount.signum() < 0) {
            response.sendRedirect(request.getContextPath() + "/expenses?message=Amount%20must%20be%20positive");
            return;
        }

        Expense expense = new Expense();
        expense.setExpenseDate(expenseDate);
        expense.setCategory(category);
        expense.setDescription(description);
        expense.setAmount(amount);
        expense.setCreatedAt(LocalDateTime.now());
        expenseDao.create(expense);

        response.sendRedirect(request.getContextPath() + "/expenses?message=Expense%20added");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        String idValue = valueOrEmpty(request.getParameter("id"));
        if (!idValue.isBlank()) {
            try {
                expenseDao.delete(Long.parseLong(idValue));
            } catch (NumberFormatException ignored) {
                // Invalid ids are ignored and the user is returned to the list page.
            }
        }
        response.sendRedirect(request.getContextPath() + "/expenses?message=Expense%20deleted");
    }

    private void forwardToPage(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/expenses.jsp");
        dispatcher.forward(request, response);
    }

    private boolean ensureLoggedIn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userEmail") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        return true;
    }

    private void populateUserDetails(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            request.setAttribute("userName", session.getAttribute("userName"));
            request.setAttribute("userEmail", session.getAttribute("userEmail"));
        }
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}

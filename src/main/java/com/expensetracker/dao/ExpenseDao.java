package com.expensetracker.dao;

import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseSummary;
import com.expensetracker.util.Database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDao {
    public List<Expense> findAll() throws SQLException {
    String sql = "SELECT id, expense_date, category, description, amount, created_at " +
        "FROM expenses " +
        "ORDER BY expense_date DESC, created_at DESC, id DESC";

        List<Expense> expenses = new ArrayList<>();
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                expenses.add(mapExpense(resultSet));
            }
        }
        return expenses;
    }

    public ExpenseSummary getSummary() throws SQLException {
        String sql = "SELECT COUNT(*) AS transaction_count, COALESCE(SUM(amount), 0) AS total_amount FROM expenses";
        ExpenseSummary summary = new ExpenseSummary();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                summary.setTransactionCount(resultSet.getLong("transaction_count"));
                summary.setTotalAmount(resultSet.getBigDecimal("total_amount"));
            }
        }

        if (summary.getTotalAmount() == null) {
            summary.setTotalAmount(BigDecimal.ZERO);
        }

        return summary;
    }

    public void create(Expense expense) throws SQLException {
        String sql = "INSERT INTO expenses (expense_date, category, description, amount, created_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, expense.getExpenseDate().toString());
            statement.setString(2, expense.getCategory());
            statement.setString(3, expense.getDescription());
            statement.setBigDecimal(4, expense.getAmount());
            statement.setString(5, expense.getCreatedAt().toString());
            statement.executeUpdate();
        }
    }

    public boolean delete(long id) throws SQLException {
        String sql = "DELETE FROM expenses WHERE id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private Expense mapExpense(ResultSet resultSet) throws SQLException {
        Expense expense = new Expense();
        expense.setId(resultSet.getLong("id"));
        expense.setExpenseDate(LocalDate.parse(resultSet.getString("expense_date")));
        expense.setCategory(resultSet.getString("category"));
        expense.setDescription(resultSet.getString("description"));
        expense.setAmount(resultSet.getBigDecimal("amount"));
        expense.setCreatedAt(LocalDateTime.parse(resultSet.getString("created_at")));
        return expense;
    }
}

package com.expensetracker.servlet;

import com.expensetracker.dao.UserDao;
import com.expensetracker.model.User;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.regex.Pattern;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userEmail") != null) {
            response.sendRedirect(request.getContextPath() + "/expenses");
            return;
        }

        forwardToLogin(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String name = valueOrEmpty(request.getParameter("name"));
        String email = valueOrEmpty(request.getParameter("email")).toLowerCase();

        request.setAttribute("nameValue", name);
        request.setAttribute("emailValue", email);

        String nameError = validateName(name);
        String emailError = validateEmail(email);

        if (nameError != null || emailError != null) {
            request.setAttribute("nameError", nameError);
            request.setAttribute("emailError", emailError);
            forwardToLogin(request, response);
            return;
        }

        try {
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            User savedUser = userDao.save(user);

            HttpSession session = request.getSession(true);
            session.setAttribute("userName", savedUser.getName());
            session.setAttribute("userEmail", savedUser.getEmail());

            String message = URLEncoder.encode("Welcome, " + savedUser.getName(), StandardCharsets.UTF_8);
            response.sendRedirect(request.getContextPath() + "/expenses?message=" + message);
        } catch (SQLException ex) {
            throw new ServletException("Unable to save login details", ex);
        }
    }

    private void forwardToLogin(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/login.jsp");
        dispatcher.forward(request, response);
    }

    private String validateName(String name) {
        if (name.isBlank()) {
            return "Please enter your name.";
        }

        if (name.length() < 2) {
            return "Name must be at least 2 characters long.";
        }

        if (name.length() > 80) {
            return "Name must be 80 characters or fewer.";
        }

        return null;
    }

    private String validateEmail(String email) {
        if (email.isBlank()) {
            return "Please enter your email address.";
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return "Please enter a valid email address.";
        }

        return null;
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
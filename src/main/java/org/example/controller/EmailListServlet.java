package org.example.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.model.business.User;
import org.example.model.data.UserDB;

import java.io.IOException;
import java.util.GregorianCalendar;

@WebServlet("/emailList")
public class EmailListServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String url = "/index.jsp";
        String action = request.getParameter("action");
        if (action == null) {
            action = "join";
        }

        if ("join".equals(action)) {
            url = "/index.jsp";
        } else if ("add".equals(action)) {
            User user = new User(
                    request.getParameter("firstName"),
                    request.getParameter("lastName"),
                    request.getParameter("email"));

            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            if (UserDB.emailExists(user.getEmail())) {
                request.setAttribute("message",
                        "This email address already exists.\nPlease enter another email address.");
                url = "/index.jsp";
            } else if (UserDB.insert(user) == 1) {
                url = "/thanks.jsp";
            }
        }

        int currentYear = new GregorianCalendar().get(GregorianCalendar.YEAR);
        request.setAttribute("currentYear", currentYear);
        request.getRequestDispatcher(url).forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}

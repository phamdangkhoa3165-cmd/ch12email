package org.example.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.model.data.ConnectionPool;
import org.example.model.data.DBUtil;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/sqlGateway")
public class SqlGatewayServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/sql-gateway.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String sql = request.getParameter("sqlStatement");
        if (sql == null) {
            sql = request.getParameter("sql");
        }
        if (sql == null) {
            sql = "";
        }

        request.setAttribute("sql", sql);

        if (sql.trim().isEmpty()) {
            request.setAttribute("message", "Enter a SQL statement.");
            request.getRequestDispatcher("/sql-gateway.jsp").forward(request, response);
            return;
        }

        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        Statement statement = null;

        if (connection == null) {
            request.setAttribute("message",
                    "Database connection error: unable to connect to PostgreSQL.");
            request.getRequestDispatcher("/sql-gateway.jsp").forward(request, response);
            return;
        }

        try {
            statement = connection.createStatement();
            boolean hasResultSet = statement.execute(sql);

            if (hasResultSet) {
                try (ResultSet results = statement.getResultSet()) {
                    request.setAttribute("columns", readColumns(results.getMetaData()));
                    request.setAttribute("rows", readRows(results));
                    request.setAttribute("message", "Query executed successfully.");
                }
            } else {
                int count = statement.getUpdateCount();
                request.setAttribute("message", "The statement executed successfully.\n"
                        + count + " row(s) affected.");
            }
        } catch (SQLException | IllegalStateException | NullPointerException exception) {
            request.setAttribute("message", "SQL error: " + exception.getMessage());
        } finally {
            DBUtil.closeStatement(statement);
            pool.freeConnection(connection);
        }

        request.getRequestDispatcher("/sql-gateway.jsp").forward(request, response);
    }

    private List<String> readColumns(ResultSetMetaData metaData) throws SQLException {
        int count = metaData.getColumnCount();
        List<String> columns = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            columns.add(metaData.getColumnLabel(i));
        }
        return columns;
    }

    private List<List<String>> readRows(ResultSet results) throws SQLException {
        ResultSetMetaData metaData = results.getMetaData();
        int count = metaData.getColumnCount();
        List<List<String>> rows = new ArrayList<>();

        while (results.next()) {
            List<String> row = new ArrayList<>();
            for (int i = 1; i <= count; i++) {
                String value = results.getString(i);
                row.add(value == null ? "NULL" : value);
            }
            rows.add(row);
        }
        return rows;
    }
}

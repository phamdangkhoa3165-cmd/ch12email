package org.example.model.data;

import org.example.model.business.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDB {
    public static int insert(User user) {
        String sql = "INSERT INTO users (email, first_name, last_name) VALUES (?, ?, ?)";
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement statement = null;

        if (connection == null) {
            return 0;
        }

        try {
            statement = connection.prepareStatement(sql);
            statement.setString(1, user.getEmail());
            statement.setString(2, user.getFirstName());
            statement.setString(3, user.getLastName());
            return statement.executeUpdate();
        } catch (SQLException exception) {
            exception.printStackTrace();
            return 0;
        } finally {
            DBUtil.closePreparedStatement(statement);
            pool.freeConnection(connection);
        }
    }

    public static int update(User user) {
        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE email = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();
        if (connection == null) {
            return 0;
        }

        try (connection; PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getFirstName());
            statement.setString(2, user.getLastName());
            statement.setString(3, user.getEmail());
            return statement.executeUpdate();
        } catch (SQLException exception) {
            System.out.println(exception);
            return 0;
        }
    }

    public static int delete(User user) {
        String sql = "DELETE FROM users WHERE email = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();
        if (connection == null) {
            return 0;
        }

        try (connection; PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getEmail());
            return statement.executeUpdate();
        } catch (SQLException exception) {
            System.out.println(exception);
            return 0;
        }
    }

    public static boolean emailExists(String email) {
        String sql = "SELECT Email FROM users WHERE Email = ?";
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        if (connection == null) {
            return false;
        }

        try {
            statement = connection.prepareStatement(sql);
            statement.setString(1, email);
            resultSet = statement.executeQuery();
            return resultSet.next();
        } catch (SQLException exception) {
            System.out.println(exception);
            return false;
        } finally {
            DBUtil.closeResultSet(resultSet);
            DBUtil.closePreparedStatement(statement);
            pool.freeConnection(connection);
        }
    }

    public static User selectUser(String email) {
        String sql = "SELECT first_name, last_name, email FROM users WHERE email = ?";
        Connection connection = ConnectionPool.getInstance().getConnection();
        if (connection == null) {
            return null;
        }

        try (connection; PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new User(resultSet.getString("first_name"),
                            resultSet.getString("last_name"), resultSet.getString("email"));
                }
                return null;
            }
        } catch (SQLException exception) {
            System.out.println(exception);
            return null;
        }
    }
}

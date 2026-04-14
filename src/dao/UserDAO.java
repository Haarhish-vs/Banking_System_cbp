package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.User;
import util.DBConnection;

public class UserDAO {

	public boolean registerUser(User user) {
		String sql = "INSERT INTO users(name, email, password) VALUES(?, ?, ?)";

		try (Connection connection = DBConnection.getConnection();
				 PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

			preparedStatement.setString(1, user.getName());
			preparedStatement.setString(2, user.getEmail());
			preparedStatement.setString(3, user.getPassword());

			int rowsInserted = preparedStatement.executeUpdate();
			return rowsInserted > 0;

		} catch (SQLException e) {
			System.out.println("User registration failed: " + e.getMessage());
			return false;
		}
	}

	public User loginUser(String email, String password) {
		String sql = "SELECT id, name, email, password FROM users WHERE email = ? AND password = ?";

		try (Connection connection = DBConnection.getConnection();
				 PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

			preparedStatement.setString(1, email);
			preparedStatement.setString(2, password);

			try (ResultSet resultSet = preparedStatement.executeQuery()) {
				if (resultSet.next()) {
					int id = resultSet.getInt("id");
					String name = resultSet.getString("name");
					String userEmail = resultSet.getString("email");
					String userPassword = resultSet.getString("password");
					return new User(id, name, userEmail, userPassword);
				}
			}

		} catch (SQLException e) {
			System.out.println("User login failed: " + e.getMessage());
		}

		return null;
	}
}

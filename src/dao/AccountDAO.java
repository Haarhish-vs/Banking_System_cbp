package dao;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.Account;
import util.DBConnection;

public class AccountDAO {

	public int createAccount(Account account) {
		String sql = "INSERT INTO accounts(user_id, balance) VALUES(?, ?)";

		try (Connection connection = DBConnection.getConnection();
				 PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			preparedStatement.setInt(1, account.getUserId());
			preparedStatement.setDouble(2, account.getBalance());

			int rowsInserted = preparedStatement.executeUpdate();
			if (rowsInserted > 0) {
				try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
					if (resultSet.next()) {
						return resultSet.getInt(1);
					}
				}
			}
			return -1;

		} catch (SQLException e) {
			System.out.println("Account creation failed: " + e.getMessage());
			return -1;
		}
	}
}

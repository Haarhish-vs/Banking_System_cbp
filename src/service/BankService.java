package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

import util.DBConnection;

public class BankService {

	public boolean deposit(int accountId, double amount) {
		if (amount <= 0) {
			System.out.println("Deposit amount must be greater than 0");
			return false;
		}

		String sql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";

		try (Connection connection = DBConnection.getConnection();
				 PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

			preparedStatement.setDouble(1, amount);
			preparedStatement.setInt(2, accountId);

			int rowsUpdated = preparedStatement.executeUpdate();
			if (rowsUpdated > 0) {
				System.out.println("Deposit successful");
				return true;
			}

			System.out.println("Account not found");
			return false;

		} catch (SQLException e) {
			System.out.println("Deposit failed: " + e.getMessage());
			return false;
		}
	}

	public Double checkBalance(int accountId) {
		String sql = "SELECT balance FROM accounts WHERE account_id = ?";

		try (Connection connection = DBConnection.getConnection();
				 PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

			preparedStatement.setInt(1, accountId);

			try (ResultSet resultSet = preparedStatement.executeQuery()) {
				if (resultSet.next()) {
					return resultSet.getDouble("balance");
				}
			}

			System.out.println("Account not found");
			return null;

		} catch (SQLException e) {
			System.out.println("Balance check failed: " + e.getMessage());
			return null;
		}
	}

	public boolean withdraw(int accountId, double amount) {
		if (amount <= 0) {
			System.out.println("Withdraw amount must be greater than 0");
			return false;
		}

		String getBalanceSql = "SELECT balance FROM accounts WHERE account_id = ?";
		String updateBalanceSql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";

		try (Connection connection = DBConnection.getConnection()) {

			double currentBalance;

			try (PreparedStatement getBalanceStatement = connection.prepareStatement(getBalanceSql)) {
				getBalanceStatement.setInt(1, accountId);

				try (ResultSet resultSet = getBalanceStatement.executeQuery()) {
					if (!resultSet.next()) {
						System.out.println("Account not found");
						return false;
					}
					currentBalance = resultSet.getDouble("balance");
				}
			}

			if (currentBalance < amount) {
				System.out.println("Insufficient balance");
				return false;
			}

			try (PreparedStatement updateBalanceStatement = connection.prepareStatement(updateBalanceSql)) {
				updateBalanceStatement.setDouble(1, amount);
				updateBalanceStatement.setInt(2, accountId);

				int rowsUpdated = updateBalanceStatement.executeUpdate();
				if (rowsUpdated > 0) {
					System.out.println("Withdraw successful");
					return true;
				}
			}

			System.out.println("Withdraw failed");
			return false;

		} catch (SQLException e) {
			System.out.println("Withdraw failed: " + e.getMessage());
			return false;
		}
	}

	public boolean transfer(int fromAccountId, int toAccountId, double amount) {
		if (amount <= 0) {
			System.out.println("Transfer amount must be greater than 0");
			return false;
		}

		if (fromAccountId == toAccountId) {
			System.out.println("From and To account cannot be same");
			return false;
		}

		String getBalanceSql = "SELECT balance FROM accounts WHERE account_id = ?";
		String updateWithdrawSql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
		String updateDepositSql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
		String insertTransactionSql = "INSERT INTO transactions(from_account, to_account, amount, type, date) VALUES(?, ?, ?, ?, ?)";

		try (Connection connection = DBConnection.getConnection()) {
			connection.setAutoCommit(false);

			double fromBalance;

			try (PreparedStatement fromBalanceStatement = connection.prepareStatement(getBalanceSql)) {
				fromBalanceStatement.setInt(1, fromAccountId);

				try (ResultSet resultSet = fromBalanceStatement.executeQuery()) {
					if (!resultSet.next()) {
						System.out.println("From account not found");
						connection.rollback();
						return false;
					}
					fromBalance = resultSet.getDouble("balance");
				}
			}

			try (PreparedStatement toBalanceStatement = connection.prepareStatement(getBalanceSql)) {
				toBalanceStatement.setInt(1, toAccountId);

				try (ResultSet resultSet = toBalanceStatement.executeQuery()) {
					if (!resultSet.next()) {
						System.out.println("To account not found");
						connection.rollback();
						return false;
					}
				}
			}

			if (fromBalance < amount) {
				System.out.println("Insufficient balance in source account");
				connection.rollback();
				return false;
			}

			try (PreparedStatement withdrawStatement = connection.prepareStatement(updateWithdrawSql);
					 PreparedStatement depositStatement = connection.prepareStatement(updateDepositSql);
					 PreparedStatement transactionStatement = connection.prepareStatement(insertTransactionSql)) {

				withdrawStatement.setDouble(1, amount);
				withdrawStatement.setInt(2, fromAccountId);
				int fromUpdated = withdrawStatement.executeUpdate();

				depositStatement.setDouble(1, amount);
				depositStatement.setInt(2, toAccountId);
				int toUpdated = depositStatement.executeUpdate();

				if (fromUpdated == 0 || toUpdated == 0) {
					connection.rollback();
					System.out.println("Transfer failed while updating accounts");
					return false;
				}

				transactionStatement.setInt(1, fromAccountId);
				transactionStatement.setInt(2, toAccountId);
				transactionStatement.setDouble(3, amount);
				transactionStatement.setString(4, "TRANSFER");
				transactionStatement.setString(5, LocalDateTime.now().toString());
				transactionStatement.executeUpdate();
			}

			connection.commit();
			System.out.println("Transfer successful");
			return true;

		} catch (SQLException e) {
			System.out.println("Transfer failed: " + e.getMessage());
			return false;
		}
	}
}

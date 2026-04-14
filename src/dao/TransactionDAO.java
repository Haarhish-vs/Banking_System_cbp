package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Transaction;
import util.DBConnection;

public class TransactionDAO {

	public List<Transaction> getAllTransactions() {
		List<Transaction> transactions = new ArrayList<>();
		String sql = "SELECT txn_id, from_account, to_account, amount, type, date FROM transactions ORDER BY txn_id DESC";

		try (Connection connection = DBConnection.getConnection();
				 PreparedStatement preparedStatement = connection.prepareStatement(sql);
				 ResultSet resultSet = preparedStatement.executeQuery()) {

			while (resultSet.next()) {
				int txnId = resultSet.getInt("txn_id");
				int fromAccountValue = resultSet.getInt("from_account");
				Integer fromAccount = resultSet.wasNull() ? null : fromAccountValue;

				int toAccountValue = resultSet.getInt("to_account");
				Integer toAccount = resultSet.wasNull() ? null : toAccountValue;

				double amount = resultSet.getDouble("amount");
				String type = resultSet.getString("type");
				String date = resultSet.getString("date");

				Transaction transaction = new Transaction(txnId, fromAccount, toAccount, amount, type, date);
				transactions.add(transaction);
			}

		} catch (SQLException e) {
			System.out.println("Failed to load transaction history: " + e.getMessage());
		}

		return transactions;
	}

	public List<Transaction> getTransactionsForAccount(int accountId) {
		List<Transaction> transactions = new ArrayList<>();
		String sql = "SELECT txn_id, from_account, to_account, amount, type, date FROM transactions WHERE from_account = ? OR to_account = ? ORDER BY txn_id DESC";

		try (Connection connection = DBConnection.getConnection();
				 PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

			preparedStatement.setInt(1, accountId);
			preparedStatement.setInt(2, accountId);

			try (ResultSet resultSet = preparedStatement.executeQuery()) {
				while (resultSet.next()) {
					int txnId = resultSet.getInt("txn_id");
					int fromAccountValue = resultSet.getInt("from_account");
					Integer fromAccount = resultSet.wasNull() ? null : fromAccountValue;

					int toAccountValue = resultSet.getInt("to_account");
					Integer toAccount = resultSet.wasNull() ? null : toAccountValue;

					double amount = resultSet.getDouble("amount");
					String type = resultSet.getString("type");
					String date = resultSet.getString("date");

					Transaction transaction = new Transaction(txnId, fromAccount, toAccount, amount, type, date);
					transactions.add(transaction);
				}
			}

		} catch (SQLException e) {
			System.out.println("Failed to load transaction history: " + e.getMessage());
		}

		return transactions;
	}
}

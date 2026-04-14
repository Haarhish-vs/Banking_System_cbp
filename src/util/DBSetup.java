package util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DBSetup {

	private DBSetup() {
		// Prevent object creation for utility class
	}

	public static void createTables() {
		String createUsersTableSql = "CREATE TABLE IF NOT EXISTS users ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "name TEXT NOT NULL, "
				+ "email TEXT NOT NULL UNIQUE, "
				+ "password TEXT NOT NULL"
				+ ");";

		String createAccountsTableSql = "CREATE TABLE IF NOT EXISTS accounts ("
				+ "account_id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "user_id INTEGER NOT NULL, "
				+ "balance REAL NOT NULL DEFAULT 0, "
				+ "FOREIGN KEY (user_id) REFERENCES users(id)"
				+ ");";

		String createTransactionsTableSql = "CREATE TABLE IF NOT EXISTS transactions ("
				+ "txn_id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "from_account INTEGER, "
				+ "to_account INTEGER, "
				+ "amount REAL NOT NULL, "
				+ "type TEXT NOT NULL, "
				+ "date TEXT NOT NULL"
				+ ");";

		try (Connection connection = DBConnection.getConnection();
			 Statement statement = connection.createStatement()) {

			statement.execute(createUsersTableSql);
			statement.execute(createAccountsTableSql);
			statement.execute(createTransactionsTableSql);
			System.out.println("Tables are ready in bank.db");

		} catch (SQLException e) {
			throw new RuntimeException("Failed to create database tables", e);
		}
	}
}

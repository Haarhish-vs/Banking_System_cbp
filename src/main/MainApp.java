package main;

import java.util.List;
import java.util.Scanner;

import dao.AccountDAO;
import dao.TransactionDAO;
import dao.UserDAO;
import model.Account;
import model.User;
import model.Transaction;
import service.BankService;
import util.DBSetup;

public class MainApp {

	public static void main(String[] args) {
		DBSetup.createTables();

		try (Scanner scanner = new Scanner(System.in)) {
			UserDAO userDAO = new UserDAO();
			AccountDAO accountDAO = new AccountDAO();
			BankService bankService = new BankService();
			TransactionDAO transactionDAO = new TransactionDAO();
			boolean running = true;

			while (running) {
				System.out.println("\n===== Bank Management System =====");
				System.out.println("1. Register");
				System.out.println("2. Login");
				System.out.println("3. Exit");
				System.out.print("Enter your choice: ");

				int choice = scanner.nextInt();
				scanner.nextLine();

				switch (choice) {
					case 1 -> {
						System.out.print("Enter name: ");
						String name = scanner.nextLine();

						System.out.print("Enter email: ");
						String registerEmail = scanner.nextLine();

						System.out.print("Enter password: ");
						String registerPassword = scanner.nextLine();

						User newUser = new User(name, registerEmail, registerPassword);
						boolean isRegistered = userDAO.registerUser(newUser);

						if (isRegistered) {
							System.out.println("Registration successful");
						} else {
							System.out.println("Registration failed");
						}
					}
					case 2 -> {
						System.out.print("Enter email: ");
						String loginEmail = scanner.nextLine();

						System.out.print("Enter password: ");
						String loginPassword = scanner.nextLine();

						User loggedInUser = userDAO.loginUser(loginEmail, loginPassword);

						if (loggedInUser != null) {
							System.out.println("Login successful. Welcome, " + loggedInUser.getName());

							boolean loggedIn = true;
							while (loggedIn) {
								System.out.println("\n----- Account Menu -----");
								System.out.println("1. Create Account");
								System.out.println("2. Deposit");
								System.out.println("3. Withdraw");
								System.out.println("4. Transfer");
								System.out.println("5. Check Balance");
								System.out.println("6. Transaction History");
								System.out.println("7. Logout");
								System.out.print("Enter your choice: ");

								int accountChoice = scanner.nextInt();
								scanner.nextLine();

								switch (accountChoice) {
									case 1 -> {
										Account account = new Account(loggedInUser.getId(), 0.0);
										int accountId = accountDAO.createAccount(account);
										if (accountId != -1) {
											System.out.println("Account created successfully. Your account id is: " + accountId);
										} else {
											System.out.println("Account creation failed");
										}
									}
									case 2 -> {
										System.out.print("Enter account id: ");
										int accountId = scanner.nextInt();
										scanner.nextLine();

										System.out.print("Enter deposit amount: ");
										double amount = scanner.nextDouble();
										scanner.nextLine();

										bankService.deposit(accountId, amount);
									}
									case 3 -> {
										System.out.print("Enter account id: ");
										int accountId = scanner.nextInt();
										scanner.nextLine();

										System.out.print("Enter withdraw amount: ");
										double amount = scanner.nextDouble();
										scanner.nextLine();

										bankService.withdraw(accountId, amount);
									}
									case 4 -> {
										System.out.print("Enter from account id: ");
										int fromAccountId = scanner.nextInt();
										scanner.nextLine();

										System.out.print("Enter to account id: ");
										int toAccountId = scanner.nextInt();
										scanner.nextLine();

										System.out.print("Enter transfer amount: ");
										double amount = scanner.nextDouble();
										scanner.nextLine();

										bankService.transfer(fromAccountId, toAccountId, amount);
									}
									case 5 -> {
										System.out.print("Enter account id: ");
										int accountId = scanner.nextInt();
										scanner.nextLine();

										Double balance = bankService.checkBalance(accountId);
										if (balance != null) {
											System.out.println("Current balance: " + balance);
										}
									}
									case 6 -> {
										System.out.print("Enter account id: ");
										int accountId = scanner.nextInt();
										scanner.nextLine();

										List<Transaction> transactions = transactionDAO.getTransactionsForAccount(accountId);
										if (transactions.isEmpty()) {
											System.out.println("No transactions found for this account");
										} else {
											for (Transaction transaction : transactions) {
												System.out.println(transaction);
											}
										}
									}
									case 7 -> {
										loggedIn = false;
										System.out.println("Logged out successfully");
									}
									default -> System.out.println("Invalid choice. Please try again.");
								}
							}
						} else {
							System.out.println("Invalid email or password");
						}
					}
					case 3 -> {
						running = false;
						System.out.println("Thank you for using Bank Management System");
					}
					default -> System.out.println("Invalid choice. Please try again.");
				}
			}
		}
	}
}

package model;

public class Transaction {
	private int txnId;
	private Integer fromAccount;
	private Integer toAccount;
	private double amount;
	private String type;
	private String date;

	public Transaction() {
		// Default constructor
	}

	public Transaction(Integer fromAccount, Integer toAccount, double amount, String type, String date) {
		this.fromAccount = fromAccount;
		this.toAccount = toAccount;
		this.amount = amount;
		this.type = type;
		this.date = date;
	}

	public Transaction(int txnId, Integer fromAccount, Integer toAccount, double amount, String type, String date) {
		this.txnId = txnId;
		this.fromAccount = fromAccount;
		this.toAccount = toAccount;
		this.amount = amount;
		this.type = type;
		this.date = date;
	}

	public int getTxnId() {
		return txnId;
	}

	public void setTxnId(int txnId) {
		this.txnId = txnId;
	}

	public Integer getFromAccount() {
		return fromAccount;
	}

	public void setFromAccount(Integer fromAccount) {
		this.fromAccount = fromAccount;
	}

	public Integer getToAccount() {
		return toAccount;
	}

	public void setToAccount(Integer toAccount) {
		this.toAccount = toAccount;
	}

	public double getAmount() {
		return amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	@Override
	public String toString() {
		return "Transaction{txnId=" + txnId + ", fromAccount=" + fromAccount + ", toAccount=" + toAccount + ", amount=" + amount + ", type='" + type + "', date='" + date + "'}";
	}
}

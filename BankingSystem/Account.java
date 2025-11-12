import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class Account implements Serializable {
private static final long serialVersionUID = 1L;
private String accountNumber;
private String ownerName;
private String password; // simple plaintext for demo only
private double balance;
private List<Transaction> transactions = new ArrayList<>();


public Account(String accountNumber, String ownerName, String password, double initialDeposit) {
this.accountNumber = accountNumber;
this.ownerName = ownerName;
this.password = password;
this.balance = initialDeposit;
if (initialDeposit > 0) {
transactions.add(new Transaction("Deposit", initialDeposit, LocalDateTime.now(), "Initial deposit"));
}
}


public String getAccountNumber() { return accountNumber; }
public String getOwnerName() { return ownerName; }
public boolean checkPassword(String p) { return password.equals(p); }
public double getBalance() { return balance; }
public List<Transaction> getTransactions() { return transactions; }


public synchronized void deposit(double amount, String note) {
if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
balance += amount;
transactions.add(new Transaction("Deposit", amount, LocalDateTime.now(), note));
}


public synchronized void withdraw(double amount, String note) {
if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
if (amount > balance) throw new IllegalArgumentException("Insufficient funds");
balance -= amount;
transactions.add(new Transaction("Withdrawal", amount, LocalDateTime.now(), note));
}


public synchronized void transferTo(Account to, double amount, String note) {
if (to == null) throw new IllegalArgumentException("Destination account null");
withdraw(amount, "Transfer to " + to.getAccountNumber() + (note != null ? (": " + note) : ""));
to.deposit(amount, "Transfer from " + this.getAccountNumber() + (note != null ? (": " + note) : ""));
transactions.add(new Transaction("TransferOut", amount, LocalDateTime.now(), note == null ? "" : note));
}
}
import java.io.IOException;
import java.util.Map;
import java.util.UUID;


public class Bank {
private Map<String, Account> accounts;


public Bank() {
accounts = DataStore.load();
}


public synchronized Account createAccount(String ownerName, String password, double initialDeposit) throws IOException {
String accNo = generateAccountNumber();
Account acc = new Account(accNo, ownerName, password, initialDeposit);
accounts.put(accNo, acc);
DataStore.save(accounts);
return acc;
}


private String generateAccountNumber() {
// Simple generation using UUID (shortened) for demo
return "AC" + UUID.randomUUID().toString().substring(0,8).toUpperCase();
}


public Account authenticate(String accountNumber, String password) {
Account a = accounts.get(accountNumber);
if (a != null && a.checkPassword(password)) return a;
return null;
}


public Account findAccount(String accountNumber) {
return accounts.get(accountNumber);
}


public synchronized void save() throws IOException {
DataStore.save(accounts);
}
}
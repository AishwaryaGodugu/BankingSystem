import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class Transaction implements Serializable {
private static final long serialVersionUID = 1L;
private String type;
private double amount;
private LocalDateTime timestamp;
private String note;


public Transaction(String type, double amount, LocalDateTime timestamp, String note) {
this.type = type;
this.amount = amount;
this.timestamp = timestamp;
this.note = note;
}


public String toString() {
DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
return String.format("%s | %s | %.2f | %s", timestamp.format(fmt), type, amount, note == null ? "" : note);
}
}
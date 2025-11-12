import java.io.*;
import java.util.HashMap;
import java.util.Map;


public class DataStore {
private static final String FILENAME = "bankdata.db";


public static synchronized void save(Map<String, Account> accounts) throws IOException {
try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILENAME))) {
oos.writeObject(accounts);
}
}


@SuppressWarnings("unchecked")
public static synchronized Map<String, Account> load() {
File f = new File(FILENAME);
if (!f.exists()) return new HashMap<>();
try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
return (Map<String, Account>) ois.readObject();
} catch (Exception e) {
e.printStackTrace();
return new HashMap<>();
}
}
}
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        try {
            // create single Bank instance used by both GUI and server
            Bank bank = new Bank();

            // start server in background thread
            Server server = new Server(bank);
            new Thread(() -> {
                try {
                    server.start(8000); // server on port 8000
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

            // start Swing UI (uses same "bank")
            SwingUtilities.invokeLater(() -> {
                LoginFrame lf = new LoginFrame(bank);
                lf.setVisible(true);
            });

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}

import javax.swing.*;
import java.awt.*;
import java.io.IOException;


public class RegisterFrame extends JFrame {
private Bank bank;


public RegisterFrame(Bank bank) {
this.bank = bank;
setTitle("Banking System - Register");
setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
setSize(400, 300);
setLocationRelativeTo(null);
init();
}


private void init() {
JPanel panel = new JPanel(new GridBagLayout());
GridBagConstraints c = new GridBagConstraints();
c.insets = new Insets(5,5,5,5);
c.fill = GridBagConstraints.HORIZONTAL;


JLabel lblName = new JLabel("Full Name:");
JTextField tfName = new JTextField();
JLabel lblPass = new JLabel("Password:");
JPasswordField pf = new JPasswordField();
JLabel lblInit = new JLabel("Initial Deposit:");
JTextField tfInit = new JTextField("0.0");


JButton btnCreate = new JButton("Create Account");
JButton btnBack = new JButton("Back to Login");


c.gridx=0; c.gridy=0; panel.add(lblName,c);
c.gridx=1; c.gridy=0; panel.add(tfName,c);
c.gridx=0; c.gridy=1; panel.add(lblPass,c);
c.gridx=1; c.gridy=1; panel.add(pf,c);
c.gridx=0; c.gridy=2; panel.add(lblInit,c);
c.gridx=1; c.gridy=2; panel.add(tfInit,c);
c.gridx=0; c.gridy=3; panel.add(btnBack,c);
c.gridx=1; c.gridy=3; panel.add(btnCreate,c);


add(panel);


btnBack.addActionListener(e -> {
LoginFrame lf = new LoginFrame(bank);
lf.setVisible(true);
this.dispose();
});


btnCreate.addActionListener(e -> {
String name = tfName.getText().trim();
String pass = new String(pf.getPassword());
double init = 0;
try { init = Double.parseDouble(tfInit.getText().trim()); }
catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid initial amount."); return; }
if (name.isEmpty() || pass.isEmpty()) { JOptionPane.showMessageDialog(this, "Name and password required."); return; }
try {
Account acc = bank.createAccount(name, pass, init);
JOptionPane.showMessageDialog(this, "Account created. Your account number: " + acc.getAccountNumber());
bank.save();
LoginFrame lf = new LoginFrame(bank);
lf.setVisible(true);
this.dispose();
} catch (Exception ex) {
ex.printStackTrace();
JOptionPane.showMessageDialog(this, "Failed to create account: " + ex.getMessage());
}
});
}
}
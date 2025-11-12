import javax.swing.*;
import java.awt.*;
public class LoginFrame extends JFrame {
private Bank bank;
public LoginFrame(Bank bank) {
this.bank = bank;
setTitle("Banking System - Login");
setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
setSize(400, 250);
setLocationRelativeTo(null);
init();
}


private void init() {
JPanel panel = new JPanel(new GridBagLayout());
GridBagConstraints c = new GridBagConstraints();
c.insets = new Insets(5,5,5,5);
c.fill = GridBagConstraints.HORIZONTAL;


JLabel lblAcc = new JLabel("Account No:");
JTextField tfAcc = new JTextField();
JLabel lblPass = new JLabel("Password:");
JPasswordField pf = new JPasswordField();


JButton btnLogin = new JButton("Login");
JButton btnRegister = new JButton("Register");


c.gridx = 0; c.gridy = 0; panel.add(lblAcc, c);
c.gridx = 1; c.gridy = 0; panel.add(tfAcc, c);
c.gridx = 0; c.gridy = 1; panel.add(lblPass, c);
c.gridx = 1; c.gridy = 1; panel.add(pf, c);
c.gridx = 0; c.gridy = 2; panel.add(btnRegister, c);
c.gridx = 1; c.gridy = 2; panel.add(btnLogin, c);


add(panel);


btnRegister.addActionListener(e -> {
RegisterFrame rf = new RegisterFrame(bank);
rf.setVisible(true);
this.dispose();
});


btnLogin.addActionListener(e -> {
String accNo = tfAcc.getText().trim();
String pass = new String(pf.getPassword());
if (accNo.isEmpty() || pass.isEmpty()) {
JOptionPane.showMessageDialog(this, "Please enter account number and password.");
return;
}
Account user = bank.authenticate(accNo, pass);
if (user == null) {
JOptionPane.showMessageDialog(this, "Invalid credentials.");
return;
}
MainFrame mf = new MainFrame(bank, user);
mf.setVisible(true);
this.dispose();
});
}
}
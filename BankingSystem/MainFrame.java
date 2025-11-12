import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {
    private Bank bank;
    private Account user;
    private JLabel lblWelcome;
    private JLabel lblBalance;
    private JTextArea taTransactions;

    public MainFrame(Bank bank, Account user) {
        this.bank = bank;
        this.user = user;
        setTitle("Banking System - Account: " + user.getAccountNumber());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        init();
        refresh();
    }

    private void init() {
        JPanel top = new JPanel(new BorderLayout());
        lblWelcome = new JLabel("Welcome, " + user.getOwnerName());
        lblBalance = new JLabel();
        top.add(lblWelcome, BorderLayout.WEST);
        top.add(lblBalance, BorderLayout.EAST);

        JPanel actions = new JPanel();
        JButton btnDeposit = new JButton("Deposit");
        JButton btnWithdraw = new JButton("Withdraw");
        JButton btnTransfer = new JButton("Transfer");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnLogout = new JButton("Logout");
        actions.add(btnDeposit); actions.add(btnWithdraw); actions.add(btnTransfer); actions.add(btnRefresh); actions.add(btnLogout);

        taTransactions = new JTextArea();
        taTransactions.setEditable(false);
        JScrollPane scroll = new JScrollPane(taTransactions);
        scroll.setPreferredSize(new Dimension(580, 320));

        // Layout: top, actions (center), transactions (south)
        getContentPane().setLayout(new BorderLayout(8,8));
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(actions, BorderLayout.CENTER);
        getContentPane().add(scroll, BorderLayout.SOUTH);

        // Action listeners
        btnDeposit.addActionListener(e -> doDeposit());
        btnWithdraw.addActionListener(e -> doWithdraw());
        btnTransfer.addActionListener(e -> doTransfer());
        btnRefresh.addActionListener(e -> refresh());
        btnLogout.addActionListener(e -> {
            try {
                bank.save();
            } catch (IOException ex) { ex.printStackTrace(); }
            LoginFrame lf = new LoginFrame(bank);
            lf.setVisible(true);
            this.dispose();
        });
    }

    private void doDeposit() {
        String amtStr = JOptionPane.showInputDialog(this, "Amount to deposit:");
        if (amtStr == null) return;
        try {
            double amt = Double.parseDouble(amtStr);
            user.deposit(amt, "User deposit");
            bank.save();
            refresh();
            JOptionPane.showMessageDialog(this, "Deposited successfully.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void doWithdraw() {
        String amtStr = JOptionPane.showInputDialog(this, "Amount to withdraw:");
        if (amtStr == null) return;
        try {
            double amt = Double.parseDouble(amtStr);
            user.withdraw(amt, "User withdrawal");
            bank.save();
            refresh();
            JOptionPane.showMessageDialog(this, "Withdrawal successful.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void doTransfer() {
        JTextField tfAcc = new JTextField();
        JTextField tfAmt = new JTextField();
        Object[] message = {"Destination Account:", tfAcc, "Amount:", tfAmt};
        int option = JOptionPane.showConfirmDialog(this, message, "Transfer", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) return;
        String dest = tfAcc.getText().trim();
        try {
            double amt = Double.parseDouble(tfAmt.getText().trim());
            Account to = bank.findAccount(dest);
            if (to == null) { JOptionPane.showMessageDialog(this, "Destination account not found."); return; }
            user.transferTo(to, amt, "User transfer");
            bank.save();
            refresh();
            JOptionPane.showMessageDialog(this, "Transfer successful.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void refresh() {
        lblBalance.setText(String.format("Balance: %.2f", user.getBalance()));
        StringBuilder sb = new StringBuilder();
        List<Transaction> txs = user.getTransactions();
        for (int i = txs.size()-1; i >= 0; --i) {
            sb.append(txs.get(i).toString()).append("\n");
        }
        taTransactions.setText(sb.toString());
    }
}

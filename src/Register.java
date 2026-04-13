import javax.swing.*;
import java.awt.*;

/**
 * Customer registration screen.
 */
public class Register extends JFrame {

    private JTextField txtUsername, txtFullName, txtEmail, txtPhone, txtAddress;
    private JPasswordField txtPassword, txtConfirm;

    public Register() {
        setTitle("Create Account - Handwoven Hub");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 580);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(206, 145, 145));

        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(168, 35, 35));
        header.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        JLabel title = new JLabel("CREATE YOUR ACCOUNT");
        title.setFont(new Font("Tahoma", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        header.add(title);
        main.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        txtUsername = addField(form, gbc, "Username *", 0);
        txtPassword = addPasswordField(form, gbc, "Password *", 1);
        txtConfirm  = addPasswordField(form, gbc, "Confirm Password *", 2);
        txtFullName = addField(form, gbc, "Full Name *", 3);
        txtEmail    = addField(form, gbc, "Email *", 4);
        txtPhone    = addField(form, gbc, "Phone", 5);
        txtAddress  = addField(form, gbc, "Address", 6);

        main.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        btnPanel.setBackground(new Color(206, 145, 145));

        JButton registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(168, 35, 35));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFont(new Font("Tahoma", Font.BOLD, 13));
        registerBtn.setFocusPainted(false);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerBtn.setPreferredSize(new Dimension(120, 35));
        registerBtn.addActionListener(e -> handleRegister());

        JButton cancelBtn = new JButton("Back to Login");
        cancelBtn.setBackground(new Color(127, 61, 61));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Tahoma", Font.BOLD, 13));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(130, 35));
        cancelBtn.addActionListener(e -> { new LogIn().setVisible(true); dispose(); });

        btnPanel.add(registerBtn);
        btnPanel.add(cancelBtn);
        main.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private JTextField addField(JPanel panel, GridBagConstraints gbc, String label, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 12));
        lbl.setForeground(new Color(127, 61, 61));
        panel.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        JTextField field = new JTextField(20);
        field.setFont(new Font("Tahoma", Font.PLAIN, 12));
        panel.add(field, gbc);
        return field;
    }

    private JPasswordField addPasswordField(JPanel panel, GridBagConstraints gbc, String label, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 12));
        lbl.setForeground(new Color(127, 61, 61));
        panel.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Tahoma", Font.PLAIN, 12));
        panel.add(field, gbc);
        return field;
    }

    private void handleRegister() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirm  = new String(txtConfirm.getPassword()).trim();
        String fullName = txtFullName.getText().trim();
        String email    = txtEmail.getText().trim();
        String phone    = txtPhone.getText().trim();
        String address  = txtAddress.getText().trim();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields (*).",
                "Incomplete", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters.",
                "Weak Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.",
                "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (DatabaseManager.getInstance().usernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Username already taken. Please choose another.",
                "Username Taken", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean ok = DatabaseManager.getInstance().registerUser(username, password, fullName, email, phone, address);
        if (ok) {
            JOptionPane.showMessageDialog(this,
                "Account created successfully!\nYou can now log in with your credentials.",
                "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            new LogIn().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

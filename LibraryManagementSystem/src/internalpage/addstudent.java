package internalpage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;

public class addstudent extends JInternalFrame {
    private JTable studentTable;
    private DefaultTableModel tableModel;

    public addstudent() {
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Register New Student");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(44, 62, 80));
        add(titleLabel, BorderLayout.NORTH);

        // --- LEFT SIDE: Form ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        formPanel.setPreferredSize(new Dimension(350, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridy = 0; formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridy = 1; JTextField txtUser = new JTextField(); formPanel.add(txtUser, gbc);

        gbc.gridy = 2; formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridy = 3; JPasswordField txtPass = new JPasswordField(); formPanel.add(txtPass, gbc);

        gbc.gridy = 4; formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridy = 5; JTextField txtEmail = new JTextField(); formPanel.add(txtEmail, gbc);

        gbc.gridy = 6; formPanel.add(new JLabel("Contact:"), gbc);
        gbc.gridy = 7; JTextField txtContact = new JTextField(); formPanel.add(txtContact, gbc);

        gbc.gridy = 8; gbc.insets = new Insets(25, 10, 10, 10);
        JButton btnCreate = new JButton("REGISTER STUDENT");
        btnCreate.setBackground(new Color(39, 174, 96));
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCreate.setPreferredSize(new Dimension(0, 40));
        formPanel.add(btnCreate, gbc);

        // --- RIGHT SIDE: Live Student Grid ---
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setOpaque(false);
        
        String[] columns = {"Student ID", "Username", "Email", "Contact"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; } 
        };
        
        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(30);
        studentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        studentTable.getTableHeader().setBackground(new Color(230, 230, 230));
        tablePanel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        loadStudents();

        btnCreate.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword());
            String email = txtEmail.getText().trim();
            String contact = txtContact.getText().trim();

            if(username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and Password required!");
                return;
            }

            try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db")) {
                PreparedStatement check = con.prepareStatement("SELECT * FROM user WHERE username = ?");
                check.setString(1, username);
                if(check.executeQuery().next()) {
                    JOptionPane.showMessageDialog(this, "Username already exists!"); return;
                }

                PreparedStatement insert = con.prepareStatement("INSERT INTO user(username, email, contact, password, role) VALUES (?, ?, ?, ?, 'Student')");
                insert.setString(1, username);
                insert.setString(2, email);
                insert.setString(3, contact);
                insert.setString(4, BCrypt.hashpw(password, BCrypt.gensalt()));

                if(insert.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Student Registered!");
                    txtUser.setText(""); txtPass.setText(""); txtEmail.setText(""); txtContact.setText("");
                    loadStudents();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });
    }

    private void loadStudents() {
        tableModel.setRowCount(0); 
        try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT user_id, username, email, contact FROM user WHERE role = 'Student' ORDER BY username")) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{ rs.getInt("user_id"), rs.getString("username"), rs.getString("email"), rs.getString("contact") });
            }
        } catch (Exception e) {}
    }
}
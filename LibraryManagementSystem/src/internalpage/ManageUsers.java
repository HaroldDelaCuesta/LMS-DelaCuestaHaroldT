package internalpage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;

public class ManageUsers extends JInternalFrame {

    private JTable userTable;
    private DefaultTableModel tableModel;

    public ManageUsers() {
        // --- Frame Setup ---
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20)); // Outer padding

        // --- Header ---
        JLabel titleLabel = new JLabel("Master User Hub");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(44, 62, 80));
        add(titleLabel, BorderLayout.NORTH);

        // --- LEFT SIDE: The Creation Form ---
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

        // Form Fields
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridy = 1; JTextField txtUser = new JTextField(); formPanel.add(txtUser, gbc);

        gbc.gridy = 2; formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridy = 3; JPasswordField txtPass = new JPasswordField(); formPanel.add(txtPass, gbc);

        gbc.gridy = 4; formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridy = 5; JTextField txtEmail = new JTextField(); formPanel.add(txtEmail, gbc);

        gbc.gridy = 6; formPanel.add(new JLabel("Contact:"), gbc);
        gbc.gridy = 7; JTextField txtContact = new JTextField(); formPanel.add(txtContact, gbc);

        gbc.gridy = 8; formPanel.add(new JLabel("System Role:"), gbc);
        gbc.gridy = 9; 
        String[] roles = {"Librarian", "Student"}; 
        JComboBox<String> comboRole = new JComboBox<>(roles);
        formPanel.add(comboRole, gbc);

        gbc.gridy = 10; gbc.insets = new Insets(25, 10, 10, 10);
        JButton btnCreate = new JButton("CREATE USER");
        btnCreate.setBackground(new Color(41, 128, 185));
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCreate.setPreferredSize(new Dimension(0, 40));
        formPanel.add(btnCreate, gbc);

        // --- RIGHT SIDE: The Live Data Grid ---
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setOpaque(false);

        // Setup the Table Model
        String[] columns = {"User ID", "Username", "Email", "Contact", "Role"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } // Lock cells
        };
        
        userTable = new JTable(tableModel);
        userTable.setRowHeight(30);
        userTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        userTable.getTableHeader().setBackground(new Color(230, 230, 230));
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Buttons for the Table
        JPanel tableActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tableActions.setOpaque(false);
        
        JButton btnRefresh = new JButton("Refresh Data");
        JButton btnDelete = new JButton("Delete Selected User");
        btnDelete.setBackground(new Color(231, 76, 60)); // Danger Red
        btnDelete.setForeground(Color.WHITE);

        tableActions.add(btnRefresh);
        tableActions.add(btnDelete);
        tablePanel.add(tableActions, BorderLayout.SOUTH);

        // Assemble Main Layout
        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        // --- Initial Data Load ---
        loadUsersIntoTable();

        // --- ACTION LISTENERS ---

        // 1. Create User Action
        btnCreate.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword());
            String email = txtEmail.getText().trim();
            String contact = txtContact.getText().trim();
            String role = comboRole.getSelectedItem().toString();

            if(username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and Password are required!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
                PreparedStatement check = con.prepareStatement("SELECT * FROM user WHERE username = ?");
                check.setString(1, username);
                if(check.executeQuery().next()) {
                    JOptionPane.showMessageDialog(this, "Username already exists!");
                    return;
                }

                String hash = BCrypt.hashpw(password, BCrypt.gensalt());
                PreparedStatement insert = con.prepareStatement("INSERT INTO user(username, email, contact, password, role) VALUES (?, ?, ?, ?, ?)");
                insert.setString(1, username);
                insert.setString(2, email);
                insert.setString(3, contact);
                insert.setString(4, hash);
                insert.setString(5, role);

                if(insert.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, role + " Account Created Successfully!");
                    txtUser.setText(""); txtPass.setText(""); txtEmail.setText(""); txtContact.setText("");
                    loadUsersIntoTable(); // Instantly refresh the grid!
                }
                con.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            }
        });

        // 2. Delete User Action (The "Snap")
        btnDelete.addActionListener(e -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a user from the table first.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Get the User ID from the hidden first column
            int targetId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            String targetRole = tableModel.getValueAt(selectedRow, 4).toString();

            if (targetRole.equals("SuperAdmin")) {
                JOptionPane.showMessageDialog(this, "Security Alert: You cannot delete a Super Admin account.", "Access Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this, "Are you absolutely sure you want to permanently delete this user?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
                    PreparedStatement del = con.prepareStatement("DELETE FROM user WHERE user_id = ?");
                    del.setInt(1, targetId);
                    
                    if(del.executeUpdate() > 0) {
                        JOptionPane.showMessageDialog(this, "User deleted successfully.");
                        loadUsersIntoTable(); // Refresh the grid
                    }
                    con.close();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
                }
            }
        });

        // 3. Refresh Action
        btnRefresh.addActionListener(e -> loadUsersIntoTable());
    }

    // --- Helper Method to pull data from SQLite into the Java Table ---
    private void loadUsersIntoTable() {
        tableModel.setRowCount(0); // Clear existing rows
        try {
            Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
            Statement stmt = con.createStatement();
            // We select everything EXCEPT the password
            ResultSet rs = stmt.executeQuery("SELECT user_id, username, email, contact, role FROM user ORDER BY role, username");

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("contact"),
                    rs.getString("role")
                });
            }
            con.close();
        } catch (Exception e) {
            System.err.println("Failed to load user data: " + e.getMessage());
        }
    }
}
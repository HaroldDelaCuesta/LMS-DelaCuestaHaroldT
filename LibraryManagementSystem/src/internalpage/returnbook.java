package internalpage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class returnbook extends JInternalFrame {

    private JTable pendingTable;
    private DefaultTableModel tableModel;

    public returnbook() {
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- Header ---
        JLabel titleLabel = new JLabel("Process Book Return");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(44, 62, 80));
        add(titleLabel, BorderLayout.NORTH);

        // --- LEFT SIDE: The Return Form ---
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

        // Instructions
        gbc.gridx = 0; gbc.gridy = 0; 
        JLabel instruction = new JLabel("<html>Type the IDs manually, or click<br>a record on the right to auto-fill.</html>");
        instruction.setForeground(Color.GRAY);
        formPanel.add(instruction, gbc);

        gbc.gridy = 1; formPanel.add(new JLabel("Book ID (Internal ID):"), gbc);
        gbc.gridy = 2; JTextField txtBookId = new JTextField(); formPanel.add(txtBookId, gbc);

        gbc.gridy = 3; formPanel.add(new JLabel("Student ID (User ID):"), gbc);
        gbc.gridy = 4; JTextField txtStudentId = new JTextField(); formPanel.add(txtStudentId, gbc);

        gbc.gridy = 5; gbc.insets = new Insets(25, 10, 5, 10);
        JButton btnReturn = new JButton("CONFIRM RETURN");
        btnReturn.setBackground(new Color(41, 128, 185)); // Action Blue
        btnReturn.setForeground(Color.WHITE);
        btnReturn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnReturn.setPreferredSize(new Dimension(0, 40));
        formPanel.add(btnReturn, gbc);

        // --- RIGHT SIDE: Live Pending Issues Grid ---
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setOpaque(false);
        
        JLabel tableTitle = new JLabel("Currently Borrowed Books (Pending)");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tableTitle.setForeground(new Color(100, 100, 100));
        tablePanel.add(tableTitle, BorderLayout.NORTH);

        String[] columns = {"Book ID", "Student ID", "Book Title", "Student Name", "Due Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } 
        };
        
        pendingTable = new JTable(tableModel);
        pendingTable.setRowHeight(30);
        pendingTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pendingTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        pendingTable.getTableHeader().setBackground(new Color(230, 230, 230));
        pendingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(pendingTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        // --- Initial Load ---
        loadPendingBooks();

        // --- ACTION LISTENER: AUTO-FILL FROM TABLE ---
        pendingTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && pendingTable.getSelectedRow() != -1) {
                int row = pendingTable.getSelectedRow();
                txtBookId.setText(tableModel.getValueAt(row, 0).toString());
                txtStudentId.setText(tableModel.getValueAt(row, 1).toString());
            }
        });

        // --- ACTION LISTENER: PROCESS RETURN ---
        btnReturn.addActionListener(e -> {
            String bIdStr = txtBookId.getText().trim();
            String sIdStr = txtStudentId.getText().trim();

            if (bIdStr.isEmpty() || sIdStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please provide Book ID and Student ID.");
                return;
            }

            try {
                int bookId = Integer.parseInt(bIdStr);
                int studentId = Integer.parseInt(sIdStr);

                try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db")) {
                    
                    // 1. Check if this exact book is actually pending for this exact student
                    PreparedStatement checkPending = con.prepareStatement("SELECT id FROM issue_book_details WHERE book_id = ? AND student_id = ? AND status = 'pending'");
                    checkPending.setInt(1, bookId);
                    checkPending.setInt(2, studentId);
                    ResultSet rs = checkPending.executeQuery();
                    
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(this, "No matching pending record found for this Student and Book.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    // Get the exact transaction ID
                    int transactionId = rs.getInt("id");

                    // 2. Mark the transaction as returned
                    PreparedStatement markReturned = con.prepareStatement("UPDATE issue_book_details SET status = 'returned' WHERE id = ?");
                    markReturned.setInt(1, transactionId);
                    markReturned.executeUpdate();

                    // 3. Add 1 back to the Book Quantity
                    PreparedStatement restockQty = con.prepareStatement("UPDATE book_details SET quantity = quantity + 1 WHERE book_id = ?");
                    restockQty.setInt(1, bookId);
                    restockQty.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Book Successfully Returned to Inventory!");
                    txtBookId.setText(""); txtStudentId.setText("");
                    
                    loadPendingBooks(); // Refresh Grid (the returned book will disappear!)
                    
                    // Force dashboard to recount background stats
                    for (Component frame : getDesktopPane().getComponents()) {
                        if (frame instanceof dashabord) frame.repaint();
                    }
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "IDs must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            }
        });
    }

    // --- Fetch Only Books that haven't been returned yet ---
    private void loadPendingBooks() {
        tableModel.setRowCount(0); 
        String sql = "SELECT i.book_id, i.student_id, b.title, u.username, i.due_date " +
                     "FROM issue_book_details i " +
                     "JOIN book_details b ON i.book_id = b.book_id " +
                     "JOIN user u ON i.student_id = u.user_id " +
                     "WHERE i.status = 'pending' " +
                     "ORDER BY i.due_date ASC";

        try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getInt("student_id"),
                    rs.getString("title"),
                    rs.getString("username"),
                    rs.getString("due_date")
                });
            }
        } catch (Exception e) {
            System.err.println("Failed to load pending books: " + e.getMessage());
        }
    }
}
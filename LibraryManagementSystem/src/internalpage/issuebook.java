package internalpage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class issuebook extends JInternalFrame {

    private JTable issueTable;
    private DefaultTableModel tableModel;

    public issuebook() {
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- Header ---
        JLabel titleLabel = new JLabel("Issue Book to Student");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(44, 62, 80));
        add(titleLabel, BorderLayout.NORTH);

        // --- LEFT SIDE: The Issue Form ---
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

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Book ID (Internal ID):"), gbc);
        gbc.gridy = 1; JTextField txtBookId = new JTextField(); formPanel.add(txtBookId, gbc);

        gbc.gridy = 2; formPanel.add(new JLabel("Student ID (User ID):"), gbc);
        gbc.gridy = 3; JTextField txtStudentId = new JTextField(); formPanel.add(txtStudentId, gbc);

        // Auto-calculated Dates
        LocalDate today = LocalDate.now();
        LocalDate due = today.plusDays(7); // 1-week borrowing period

        gbc.gridy = 4; formPanel.add(new JLabel("Issue Date (Auto):"), gbc);
        gbc.gridy = 5; 
        JTextField txtIssueDate = new JTextField(today.toString()); 
        txtIssueDate.setEditable(false); // Lock it
        txtIssueDate.setBackground(new Color(240, 240, 240));
        formPanel.add(txtIssueDate, gbc);

        gbc.gridy = 6; formPanel.add(new JLabel("Due Date (Auto - 7 Days):"), gbc);
        gbc.gridy = 7; 
        JTextField txtDueDate = new JTextField(due.toString()); 
        txtDueDate.setEditable(false); // Lock it
        txtDueDate.setBackground(new Color(240, 240, 240));
        formPanel.add(txtDueDate, gbc);

        gbc.gridy = 8; gbc.insets = new Insets(25, 10, 5, 10);
        JButton btnIssue = new JButton("ISSUE BOOK");
        btnIssue.setBackground(new Color(230, 126, 34)); // Action Orange
        btnIssue.setForeground(Color.WHITE);
        btnIssue.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnIssue.setPreferredSize(new Dimension(0, 40));
        formPanel.add(btnIssue, gbc);

        // --- NEW: Receipt Button Placement ---
        gbc.gridy = 9; gbc.insets = new Insets(5, 10, 10, 10);
        JButton btnReceipt = new JButton("PRINT LAST RECEIPT");
        btnReceipt.setBackground(new Color(52, 73, 94));
        btnReceipt.setForeground(Color.WHITE);
        btnReceipt.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formPanel.add(btnReceipt, gbc);

        // --- RIGHT SIDE: Live Pending Issues Grid ---
        JPanel tablePanel = new JPanel(new BorderLayout(0, 10));
        tablePanel.setOpaque(false);

        String[] columns = {"Record ID", "Book Title", "Student Name", "Issue Date", "Due Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } 
        };
        
        issueTable = new JTable(tableModel);
        issueTable.setRowHeight(30);
        issueTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        issueTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        issueTable.getTableHeader().setBackground(new Color(230, 230, 230));
        issueTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(issueTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(formPanel, BorderLayout.WEST);
        add(tablePanel, BorderLayout.CENTER);

        // --- Initial Load ---
        loadIssuedBooks();

        // --- ACTION LISTENER: ISSUE BOOK ---
        btnIssue.addActionListener(e -> {
            String bIdStr = txtBookId.getText().trim();
            String sIdStr = txtStudentId.getText().trim();

            if (bIdStr.isEmpty() || sIdStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both Book ID and Student ID.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int bookId = Integer.parseInt(bIdStr);
                int studentId = Integer.parseInt(sIdStr);

                try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db")) {
                    PreparedStatement checkBook = con.prepareStatement("SELECT * FROM book_details WHERE book_id = ?");
                    checkBook.setInt(1, bookId);
                    ResultSet rsBook = checkBook.executeQuery();
                    
                    if (!rsBook.next()) {
                        JOptionPane.showMessageDialog(this, "Book ID not found in inventory.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    if (rsBook.getInt("quantity") <= 0) {
                        JOptionPane.showMessageDialog(this, "This book is currently out of stock!", "Unavailable", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    PreparedStatement checkStudent = con.prepareStatement("SELECT * FROM user WHERE user_id = ? AND role = 'Student'");
                    checkStudent.setInt(1, studentId);
                    ResultSet rsStudent = checkStudent.executeQuery();
                    
                    if (!rsStudent.next()) {
                        JOptionPane.showMessageDialog(this, "Student ID not found or is not a student account.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    PreparedStatement checkDuplicate = con.prepareStatement("SELECT * FROM issue_book_details WHERE book_id = ? AND student_id = ? AND status = 'pending'");
                    checkDuplicate.setInt(1, bookId);
                    checkDuplicate.setInt(2, studentId);
                    if (checkDuplicate.executeQuery().next()) {
                        JOptionPane.showMessageDialog(this, "This student already has an unreturned copy of this book.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    PreparedStatement issueBook = con.prepareStatement("INSERT INTO issue_book_details(book_id, student_id, issue_date, due_date, status) VALUES (?, ?, ?, ?, 'pending')");
                    issueBook.setInt(1, bookId);
                    issueBook.setInt(2, studentId);
                    issueBook.setString(3, today.toString());
                    issueBook.setString(4, due.toString());
                    issueBook.executeUpdate();

                    PreparedStatement updateQty = con.prepareStatement("UPDATE book_details SET quantity = quantity - 1 WHERE book_id = ?");
                    updateQty.setInt(1, bookId);
                    updateQty.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Book Issued Successfully!");
                    // We keep IDs in text fields temporarily so the user can hit "Print Receipt" immediately
                    loadIssuedBooks(); 
                    
                    for (Component frame : getDesktopPane().getComponents()) {
                        if (frame instanceof dashabord) frame.repaint();
                    }
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "IDs must be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // --- NEW: ACTION LISTENER: PRINT RECEIPT ---
        btnReceipt.addActionListener(e -> {
            String sId = txtStudentId.getText().trim();
            if(sId.isEmpty()){
                JOptionPane.showMessageDialog(this, "Enter a Student ID to print their latest receipt.");
                return;
            }
            
            String[] cols = {"Field", "Details"};
            DefaultTableModel model = new DefaultTableModel(cols, 0);
            JTable tempTable = new JTable(model);

            try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db")) {
                String sql = "SELECT b.title, u.username, i.issue_date, i.due_date " +
                             "FROM issue_book_details i " +
                             "JOIN book_details b ON i.book_id = b.book_id " +
                             "JOIN user u ON i.student_id = u.user_id " +
                             "WHERE i.student_id = ? ORDER BY i.id DESC LIMIT 1";
                
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, sId);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    model.addRow(new Object[]{"STUDENT NAME:", rs.getString("username")});
                    model.addRow(new Object[]{"BOOK TITLE:", rs.getString("title")});
                    model.addRow(new Object[]{"ISSUE DATE:", rs.getString("issue_date")});
                    model.addRow(new Object[]{"DUE DATE:", rs.getString("due_date")});
                    model.addRow(new Object[]{"STATUS:", "BORROWED"});

                    tempTable.print(JTable.PrintMode.FIT_WIDTH, 
                        new java.text.MessageFormat("OFFICIAL BORROWING SLIP"), 
                        new java.text.MessageFormat("Please return by the due date."));
                } else {
                    JOptionPane.showMessageDialog(this, "No transaction found for this ID.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Print Error: " + ex.getMessage());
            }
        });
    }

    private void loadIssuedBooks() {
        tableModel.setRowCount(0); 
        String sql = "SELECT i.id, b.title, u.username, i.issue_date, i.due_date, i.status " +
                     "FROM issue_book_details i " +
                     "JOIN book_details b ON i.book_id = b.book_id " +
                     "JOIN user u ON i.student_id = u.user_id " +
                     "WHERE i.status = 'pending' " +
                     "ORDER BY i.id DESC";

        try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("username"),
                    rs.getString("issue_date"),
                    rs.getString("due_date"),
                    rs.getString("status")
                });
            }
        } catch (Exception e) {
            System.err.println("Failed to load issued books: " + e.getMessage());
        }
    }
}
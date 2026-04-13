package internalpage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class VIOLATION extends JInternalFrame {
    private DefaultTableModel tableModel;
    private JTable violationTable; // Moved to class level so button can see it

    public VIOLATION() {
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(253, 237, 236)); // Light red danger background
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- Header ---
        JLabel titleLabel = new JLabel("⚠️ OVERDUE VIOLATIONS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(192, 57, 43)); // Dark Red
        add(titleLabel, BorderLayout.NORTH);

        // --- Table Setup ---
        String[] columns = {"Record ID", "Student Name", "Book Title", "Contact Info", "Due Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; } 
        };
        
        violationTable = new JTable(tableModel);
        violationTable.setRowHeight(30);
        violationTable.setFont(new Font("Segoe UI", Font.BOLD, 14));
        violationTable.setForeground(new Color(192, 57, 43));
        violationTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        add(new JScrollPane(violationTable), BorderLayout.CENTER);

        // --- NEW: Bottom Button Panel ---
        JButton btnNotice = new JButton("GENERATE NOTICE");
        btnNotice.setBackground(new Color(192, 57, 43));
        btnNotice.setForeground(Color.WHITE);
        btnNotice.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnNotice.setFocusPainted(false);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);
        bottomPanel.add(btnNotice);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- ACTION LISTENER: GENERATE NOTICE ---
        btnNotice.addActionListener(e -> {
            int row = violationTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a violation from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Capture data from the selected row
            String name = tableModel.getValueAt(row, 1).toString();
            String book = tableModel.getValueAt(row, 2).toString();
            String due = tableModel.getValueAt(row, 4).toString();

            // Create a temporary hidden table for the print layout
            String[] cols = {"Type", "Information"};
            DefaultTableModel noticeModel = new DefaultTableModel(cols, 0);
            noticeModel.addRow(new Object[]{"OFFENDER:", name});
            noticeModel.addRow(new Object[]{"OVERDUE BOOK:", book});
            noticeModel.addRow(new Object[]{"WAS DUE ON:", due});
            noticeModel.addRow(new Object[]{"PENALTY:", "Account Suspended / Fine Pending"});

            JTable noticeTable = new JTable(noticeModel);
            try {
                // Generates the print dialog with professional headers
                boolean complete = noticeTable.print(JTable.PrintMode.FIT_WIDTH, 
                    new java.text.MessageFormat("LIBRARY VIOLATION NOTICE"), 
                    new java.text.MessageFormat("Final Warning - Return Book Immediately"));
                
                if (complete) {
                    JOptionPane.showMessageDialog(this, "Notice printed successfully.");
                }
            } catch (java.awt.print.PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Printer Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        loadViolations();
    }

    private void loadViolations() {
        tableModel.setRowCount(0); 
        // SQLite Magic: date('now') gets today's date. If due_date < today, it's overdue!
        String sql = "SELECT i.id, u.username, b.title, u.contact, i.due_date " +
                     "FROM issue_book_details i " +
                     "JOIN book_details b ON i.book_id = b.book_id " +
                     "JOIN user u ON i.student_id = u.user_id " +
                     "WHERE i.status = 'pending' AND date(i.due_date) < date('now') " +
                     "ORDER BY i.due_date ASC";

        try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("username"), rs.getString("title"), 
                    rs.getString("contact"), rs.getString("due_date")
                });
            }
        } catch (Exception e) {
            System.err.println("Error loading violations: " + e.getMessage());
        }
    }
}
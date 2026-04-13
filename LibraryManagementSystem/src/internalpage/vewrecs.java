package internalpage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class vewrecs extends JInternalFrame {
    private DefaultTableModel tableModel;

    public vewrecs() {
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("System Audit Logs (All Records)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(new Color(44, 62, 80));
        add(titleLabel, BorderLayout.NORTH);

        String[] columns = {"Record ID", "Book Title", "Student Name", "Issue Date", "Due Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; } 
        };
        
        JTable recordsTable = new JTable(tableModel);
        recordsTable.setRowHeight(30);
        recordsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        recordsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        recordsTable.getTableHeader().setBackground(new Color(230, 230, 230));
        
        add(new JScrollPane(recordsTable), BorderLayout.CENTER);
        
        // Add this after your JScrollPane
        JButton btnPrint = new JButton("PRINT REPORT");
        btnPrint.setBackground(new Color(44, 62, 80));
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);
        bottomPanel.add(btnPrint);
        add(bottomPanel, BorderLayout.SOUTH);
        
        btnPrint.addActionListener(e -> {
            try {
                // This creates a professional header and footer for the paper
                boolean complete = recordsTable.print(JTable.PrintMode.FIT_WIDTH, 
                    new java.text.MessageFormat("Library System - All Records"), 
                    new java.text.MessageFormat("Page {0}"));
                
                if (complete) {
                    JOptionPane.showMessageDialog(this, "Printing Complete", "Result", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Printing Cancelled", "Result", JOptionPane.WARNING_MESSAGE);
                }
            } catch (java.awt.print.PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Printer Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        loadAllRecords();
    }

    private void loadAllRecords() {
        tableModel.setRowCount(0); 
        String sql = "SELECT i.id, b.title, u.username, i.issue_date, i.due_date, i.status " +
                     "FROM issue_book_details i " +
                     "JOIN book_details b ON i.book_id = b.book_id " +
                     "JOIN user u ON i.student_id = u.user_id " +
                     "ORDER BY i.id DESC"; // Newest first

        try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("title"), rs.getString("username"), 
                    rs.getString("issue_date"), rs.getString("due_date"), rs.getString("status").toUpperCase()
                });
            }
        } catch (Exception e) {}
    }
}
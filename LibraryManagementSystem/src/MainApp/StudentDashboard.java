package MainApp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentDashboard extends JFrame {
    
    private DefaultTableModel tableModel;

    public StudentDashboard() {
        setTitle("Student Portal - My Library");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(41, 128, 185)); // Student Blue
        header.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel welcomeLabel = new JLabel("Welcome, " + CONFIG.UserSession.getUsername());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setForeground(Color.WHITE);
        header.add(welcomeLabel, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(231, 76, 60));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> {
            CONFIG.UserSession.logout();
            new LibraryLogin().setVisible(true);
            this.dispose();
        });
        header.add(btnLogout, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // --- Body: My Borrowed Books ---
        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel subTitle = new JLabel("My Currently Borrowed Books");
        subTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        body.add(subTitle, BorderLayout.NORTH);

        String[] columns = {"Book Title", "Author", "Issue Date", "Due Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; } 
        };
        
        JTable myBooksTable = new JTable(tableModel);
        myBooksTable.setRowHeight(30);
        myBooksTable.getTableHeader().setBackground(new Color(240, 240, 240));
        body.add(new JScrollPane(myBooksTable), BorderLayout.CENTER);
        
        add(body, BorderLayout.CENTER);

        loadMyBooks();
    }

    private void loadMyBooks() {
        int myId = CONFIG.UserSession.getUserId();
        String sql = "SELECT b.title, b.author, i.issue_date, i.due_date " +
                     "FROM issue_book_details i " +
                     "JOIN book_details b ON i.book_id = b.book_id " +
                     "WHERE i.student_id = ? AND i.status = 'pending'";

        try (Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setInt(1, myId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("title"), rs.getString("author"), 
                    rs.getString("issue_date"), rs.getString("due_date")
                });
            }
        } catch (Exception e) {}
    }
}
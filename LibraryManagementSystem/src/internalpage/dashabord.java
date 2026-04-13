package internalpage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.ResultSet;
import CONFIG.DBCONNECTOR;

public class dashabord extends JInternalFrame {

    private final Color ACCENT_BLUE = new Color(41, 128, 185);
    private final Color ACCENT_GREEN = new Color(39, 174, 96);
    private final Color ACCENT_ORANGE = new Color(230, 126, 34);

    public dashabord() {
        // Remove standard internal frame borders
        setBorder(null);
        ((javax.swing.plaf.basic.BasicInternalFrameUI) this.getUI()).setNorthPane(null);
        
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 247, 250)); // Soft modern gray

        // --- Header Section ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 247, 250));
        headerPanel.setBorder(new EmptyBorder(30, 40, 20, 40));

        JLabel titleLabel = new JLabel("System Overview");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(50, 50, 50));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // --- Cards Section ---
        JPanel cardsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 20));
        cardsPanel.setBackground(new Color(245, 247, 250));
        cardsPanel.setBorder(new EmptyBorder(0, 20, 0, 20));

        // Create three modern summary cards
        cardsPanel.add(createSummaryCard("Total Books", getCount("SELECT COUNT(*) AS total FROM book_details"), ACCENT_BLUE));
        cardsPanel.add(createSummaryCard("Registered Students", getCount("SELECT COUNT(*) AS total FROM user WHERE role = 'Student'"), ACCENT_GREEN));
        cardsPanel.add(createSummaryCard("Issued Books", getCount("SELECT COUNT(*) AS total FROM issue_book_details WHERE status = 'pending'"), ACCENT_ORANGE));

        // --- Main Content Area (For future charts or recent activity) ---
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(Color.WHITE);
        mainContent.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(20, 40, 40, 40),
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1)
        ));

        JLabel placeholder = new JLabel("Recent System Activity will appear here.", SwingConstants.CENTER);
        placeholder.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        placeholder.setForeground(Color.GRAY);
        mainContent.add(placeholder, BorderLayout.CENTER);

        // Assemble
        add(headerPanel, BorderLayout.NORTH);
        add(cardsPanel, BorderLayout.CENTER);
        add(mainContent, BorderLayout.SOUTH);
    }

    // --- Helper Method to build modern floating cards ---
    private JPanel createSummaryCard(String title, String count, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(250, 120));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, accentColor), // Top color bar
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                        new EmptyBorder(20, 20, 20, 20)
                )
        ));

        JLabel countLabel = new JLabel(count);
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        countLabel.setForeground(new Color(50, 50, 50));
        countLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(Color.GRAY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(countLabel);

        return card;
    }

    // --- Database Logic (Self-Closing Version to prevent SQLITE_BUSY) ---
    private String getCount(String query) {
        String result = "0";
        // The "try-with-resources" block automatically closes the connection when done!
        try (java.sql.Connection con = java.sql.DriverManager.getConnection("jdbc:sqlite:library_ba.db");
             java.sql.Statement stmt = con.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery(query)) {
             
            if (rs.next()) {
                result = rs.getString("total");
            }
            
        } catch (Exception e) {
            System.err.println("Error fetching count: " + e.getMessage());
        }
        return result;
    }
}
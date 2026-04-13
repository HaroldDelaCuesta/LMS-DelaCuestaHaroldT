package MainApp;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import internalpage.*; // Imports your existing tools

public class LibraryDashboard extends JFrame {
    
    public JDesktopPane mainDesktopPane; 
    
    private final Color SIDEBAR_BG = new Color(44, 62, 80);    
    private final Color SIDEBAR_HOVER = new Color(52, 73, 94); 
    private final Color SIDEBAR_TEXT = new Color(236, 240, 241);
    private final Color HEADER_BG = Color.WHITE;
    private final Color WORKSPACE_BG = new Color(245, 247, 250); 

    public LibraryDashboard() {
        // --- THE SECURITY GUARD ---
        if (!CONFIG.UserSession.isLoggedIn()) {
            // If no one is logged in, show an error and kick them back to login
            JOptionPane.showMessageDialog(null, "Access Denied. Please log in first.", "Security Alert", JOptionPane.ERROR_MESSAGE);
            
            // Use SwingUtilities to ensure the redirect happens after the window tries to init
            SwingUtilities.invokeLater(() -> {
                new LibraryLogin().setVisible(true);
                this.dispose();
            });
            return; // Stop the rest of the dashboard from loading
        }
        
        setTitle("Library Management System - Control Panel");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout());

        // --- 1. Sidebar Setup ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, getHeight()));

        JLabel titleLabel = new JLabel("LMS Control");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 10, 40, 10));
        sidebar.add(titleLabel);

        // Standard Buttons for both Admin & Librarian
        sidebar.add(createNavButton("Dashboard Home", "home"));
        sidebar.add(createNavButton("Add Book", "addbook"));
        sidebar.add(createNavButton("Add Student", "addstudent"));
        sidebar.add(createNavButton("Issue Book", "issuebook"));
        sidebar.add(createNavButton("Return Book", "returnbook"));
        sidebar.add(createNavButton("View Records", "records"));
        sidebar.add(createNavButton("Violation List", "violations"));
        
        // --- THE SECURITY CHECK ---
        // Only inject the "Manage Users" button if they are a SuperAdmin!
        if ("SuperAdmin".equals(CONFIG.UserSession.getRole())) {
            sidebar.add(Box.createRigidArea(new Dimension(0, 20))); // Add a little visual gap
            sidebar.add(createNavButton("Manage Users (Admin)", "manageusers"));
        }
        
        sidebar.add(Box.createVerticalGlue()); 
        sidebar.add(createNavButton("Logout", "logout"));

        // --- 2. Workspace Setup ---
        JPanel mainWorkspace = new JPanel(new BorderLayout());
        
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setPreferredSize(new Dimension(getWidth(), 60));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220))); 
        
        // Dynamically display the logged-in user's name and role!
        String welcomeText = "  Welcome, " + CONFIG.UserSession.getUsername() + " (" + CONFIG.UserSession.getRole() + ")";
        JLabel welcomeLabel = new JLabel(welcomeText);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setForeground(new Color(50, 50, 50));
        header.add(welcomeLabel, BorderLayout.WEST);
        
        mainDesktopPane = new JDesktopPane();
        mainDesktopPane.setBackground(WORKSPACE_BG);
        
        mainWorkspace.add(header, BorderLayout.NORTH);
        mainWorkspace.add(mainDesktopPane, BorderLayout.CENTER);

        // --- 3. Assemble ---
        add(sidebar, BorderLayout.WEST);
        add(mainWorkspace, BorderLayout.CENTER);
        
        handleNavClick("home");
    }

    private JButton createNavButton(String text, String actionCommand) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setForeground(SIDEBAR_TEXT);
        btn.setBackground(SIDEBAR_BG);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50)); 
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 10));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(SIDEBAR_HOVER); }
            public void mouseExited(MouseEvent e) { btn.setBackground(SIDEBAR_BG); }
        });

        btn.addActionListener(e -> handleNavClick(actionCommand));
        return btn;
    }

    private void handleNavClick(String action) {
        mainDesktopPane.removeAll();
        mainDesktopPane.repaint();

        JInternalFrame frameToLoad = null;

        try {
            switch (action) {
                case "home": frameToLoad = new dashabord(); break;
                case "addbook": frameToLoad = new addbook(); break;
                case "addstudent": frameToLoad = new addstudent(); break;
                case "issuebook": frameToLoad = new issuebook(); break;
                case "returnbook": frameToLoad = new returnbook(); break;
                case "records": frameToLoad = new vewrecs(); break;
                case "violations": frameToLoad = new VIOLATION(); break;
                // Route for the SuperAdmin Tool!
                case "manageusers": frameToLoad = new ManageUsers(); break; 
                case "logout":
                    int a = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
                    if(a == JOptionPane.YES_OPTION){
                        CONFIG.UserSession.logout(); // Clear the session!
                        new LibraryLogin().setVisible(true);
                        this.dispose();
                    }
                    return; 
            }

            if (frameToLoad != null) {
                javax.swing.plaf.basic.BasicInternalFrameUI bi = (javax.swing.plaf.basic.BasicInternalFrameUI) frameToLoad.getUI();
                bi.setNorthPane(null);
                frameToLoad.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
                
                mainDesktopPane.add(frameToLoad);
                frameToLoad.setMaximum(true); 
                frameToLoad.setVisible(true);
            }

        } catch (Exception ex) {
            System.err.println("Error loading frame: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryDashboard().setVisible(true));
    }
}
package MainApp;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;

public class LibraryLogin extends JFrame {

    private final Color PRIMARY_COLOR = new Color(41, 128, 185); 
    private final Color HOVER_COLOR = new Color(52, 152, 219);   
    private final Color TEXT_COLOR = new Color(50, 50, 50);
    private final Color ACCENT_COLOR = new Color(200, 200, 200);

    public LibraryLogin() {
        setTitle("Library System - Login");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setLayout(new GridLayout(1, 2));

        // --- LEFT SIDE: Art Panel ---
        JPanel leftArtPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                // 1. Load the background image from your images folder
                // Note: Make sure the path matches your project structure
                ImageIcon bgIcon = new ImageIcon(getClass().getResource("/images/library_bg.jpg"));
                Image bgImage = bgIcon.getImage();

                // 2. Draw the image to scale
                g2d.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);

                // 3. Add a semi-transparent Dark Overlay (The "Glass" Tint)
                // This makes sure the white text is readable regardless of the photo's brightness
                g2d.setColor(new Color(20, 30, 48, 180)); // Deep navy tint
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // 4. Draw Typography
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 42));
                g2d.drawString("Library", 50, getHeight() / 2 - 30);
                
                g2d.setColor(new Color(52, 152, 219)); // Bright Blue accent
                g2d.drawString("Management", 50, getHeight() / 2 + 15);

                g2d.setColor(new Color(200, 200, 200));
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 18));
                g2d.drawString("Modernizing the way you learn.", 52, getHeight() / 2 + 55);
            }
        };

        // --- RIGHT SIDE: Form Panel ---
        JPanel rightFormPanel = new JPanel(new GridBagLayout());
        rightFormPanel.setBackground(Color.WHITE);

        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBackground(Color.WHITE);
        formContainer.setPreferredSize(new Dimension(300, 380));

        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Please enter your details to sign in.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtUsername = createStyledTextField();
        JPasswordField txtPassword = createStyledPasswordField();

        JButton btnLogin = new JButton("LOGIN");
        stylePrimaryButton(btnLogin);

        JButton btnSignUp = new JButton("Student Registration");
        btnSignUp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnSignUp.setForeground(PRIMARY_COLOR);
        btnSignUp.setContentAreaFilled(false);
        btnSignUp.setBorderPainted(false);
        btnSignUp.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSignUp.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSignUp.setMargin(new Insets(0, 0, 0, 0)); 

        formContainer.add(titleLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(subtitleLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 40)));
        
        formContainer.add(alignLeft(new JLabel("USERNAME")));
        formContainer.add(txtUsername);
        formContainer.add(Box.createRigidArea(new Dimension(0, 20)));
        
        formContainer.add(alignLeft(new JLabel("PASSWORD")));
        formContainer.add(txtPassword);
        formContainer.add(Box.createRigidArea(new Dimension(0, 40)));
        
        formContainer.add(btnLogin);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        formContainer.add(btnSignUp);

        rightFormPanel.add(formContainer);
        add(leftArtPanel);
        add(rightFormPanel);
        
        // --- ACTION LISTENERS ---
        btnSignUp.addActionListener(e -> {
            new LibrarySignUp().setVisible(true); 
            this.dispose(); 
        });
        
        btnLogin.addActionListener(e -> {
            String username = txtUsername.getText();
            String password = new String(txtPassword.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both Username and Password.");
                return;
            }

            try {
                Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
                PreparedStatement pst = con.prepareStatement("SELECT * FROM user WHERE username = ?");
                pst.setString(1, username);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    if (BCrypt.checkpw(password, rs.getString("password"))) {
                        
                        String dbRole = rs.getString("role");
                        CONFIG.UserSession.login(rs.getInt("user_id"), username, rs.getString("email"), rs.getString("contact"), dbRole);

                        // --- 3-TIER ROUTING LOGIC ---
                        if (dbRole.equals("SuperAdmin")) {
                            JOptionPane.showMessageDialog(this, "Master Control Unlocked. Welcome, " + username);
                            new LibraryDashboard().setVisible(true); 
                            
                        } else if (dbRole.equals("Librarian")) {
                            JOptionPane.showMessageDialog(this, "Librarian Access Granted.");
                            new LibraryDashboard().setVisible(true); 
                            
                        } else {
                            JOptionPane.showMessageDialog(this, "Student Login Successful.");
                            new StudentDashboard().setVisible(true); // <-- THIS IS THE NEW LINE
                        }
                        
                        this.dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Incorrect Username or Password.");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Incorrect Username or Password.");
                }
                con.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            }
        });
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_COLOR)); 
        field.setBackground(Color.WHITE);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_COLOR));
        field.setBackground(Color.WHITE);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(PRIMARY_COLOR);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private JPanel alignLeft(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(Color.GRAY);
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setOpaque(false);
        panel.add(label);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        return panel;
    }

    public static void main(String[] args) {
        // Apply Global UI Enhancements before starting the app
        try {
            UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
            
            // This turns "sharp" boxes into "rounded" modern components
            UIManager.put("Button.arc", 15);
            UIManager.put("Component.arc", 15);
            UIManager.put("TextComponent.arc", 15);
            UIManager.put("ScrollBar.trackArc", 999);
            UIManager.put("ScrollBar.thumbArc", 999);
            
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new LibraryLogin().setVisible(true));
    }
}
package MainApp;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;

public class LibrarySignUp extends JFrame {

    private final Color PRIMARY_COLOR = new Color(41, 128, 185); 
    private final Color HOVER_COLOR = new Color(52, 152, 219);   
    private final Color TEXT_COLOR = new Color(50, 50, 50);
    private final Color ACCENT_COLOR = new Color(200, 200, 200);

    public LibrarySignUp() {
        setTitle("Library System - Student Registration");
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

                // 1. Load the same image
                ImageIcon bgIcon = new ImageIcon(getClass().getResource("/images/library_bg.jpg"));
                Image bgImage = bgIcon.getImage();
                g2d.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);

                // 2. THE FIX: Change the tint from Teal/Green to Deep Navy
                // This is the EXACT color used in your Login page
                g2d.setColor(new Color(20, 30, 48, 180)); 
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // 3. Update Typography to match the Login style
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 42));
                g2d.drawString("Join", 50, getHeight() / 2 - 30);
                
                g2d.setColor(new Color(52, 152, 219)); // Same Blue accent as Login
                g2d.drawString("Community", 50, getHeight() / 2 + 15);

                g2d.setColor(new Color(200, 200, 200));
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 18));
                g2d.drawString("Create your account today.", 52, getHeight() / 2 + 55);
            }
        };

        // --- RIGHT SIDE: Form Panel ---
        JPanel rightFormPanel = new JPanel(new GridBagLayout());
        rightFormPanel.setBackground(Color.WHITE);

        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBackground(Color.WHITE);
        formContainer.setPreferredSize(new Dimension(300, 450));

        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Register for student access.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtUsername = createStyledTextField();
        JTextField txtEmail = createStyledTextField();
        JTextField txtContact = createStyledTextField();
        JPasswordField txtPassword = createStyledPasswordField();

        JButton btnSignUp = new JButton("SIGN UP");
        stylePrimaryButton(btnSignUp);

        JButton btnBackToLogin = new JButton("Already have an account? Login");
        btnBackToLogin.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnBackToLogin.setForeground(PRIMARY_COLOR);
        btnBackToLogin.setContentAreaFilled(false);
        btnBackToLogin.setBorderPainted(false);
        btnBackToLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBackToLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBackToLogin.setMargin(new Insets(0, 0, 0, 0)); 

        formContainer.add(titleLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 5)));
        formContainer.add(subtitleLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 30)));
        
        formContainer.add(alignLeft(new JLabel("USERNAME")));
        formContainer.add(txtUsername);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        
        formContainer.add(alignLeft(new JLabel("EMAIL")));
        formContainer.add(txtEmail);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        
        formContainer.add(alignLeft(new JLabel("CONTACT NUMBER")));
        formContainer.add(txtContact);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));

        formContainer.add(alignLeft(new JLabel("PASSWORD")));
        formContainer.add(txtPassword);
        formContainer.add(Box.createRigidArea(new Dimension(0, 30)));
        
        formContainer.add(btnSignUp);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        formContainer.add(btnBackToLogin);

        rightFormPanel.add(formContainer);
        add(leftArtPanel);
        add(rightFormPanel);
        
        // --- ACTION LISTENERS ---
        btnBackToLogin.addActionListener(e -> {
            new LibraryLogin().setVisible(true);
            this.dispose();
        });
        
        btnSignUp.addActionListener(e -> {
            String username = txtUsername.getText();
            String email = txtEmail.getText();
            String contact = txtContact.getText();
            String password = new String(txtPassword.getPassword());

            if (username.isEmpty() || email.isEmpty() || contact.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }

            try {
                Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
                
                PreparedStatement checkPst = con.prepareStatement("SELECT * FROM user WHERE username = ?");
                checkPst.setString(1, username);
                ResultSet rs = checkPst.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Username already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
                String sql = "INSERT INTO user(username, email, contact, password, role) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement insertPst = con.prepareStatement(sql);
                insertPst.setString(1, username);
                insertPst.setString(2, email);
                insertPst.setString(3, contact);
                insertPst.setString(4, hashedPassword);
                insertPst.setString(5, "Student"); // HARDCODED ROLE

                if (insertPst.executeUpdate() > 0) {
                    JOptionPane.showMessageDialog(this, "Account created! You can now log in.");
                    new LibraryLogin().setVisible(true);
                    this.dispose();
                }

                con.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            }
        });
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_COLOR)); 
        field.setBackground(Color.WHITE);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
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
        SwingUtilities.invokeLater(() -> new LibrarySignUp().setVisible(true));
    }
}
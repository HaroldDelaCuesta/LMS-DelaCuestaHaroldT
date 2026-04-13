package MainApp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import org.mindrot.jbcrypt.BCrypt;

public class AdminSetup {
    public static void main(String[] args) {
        
        // Your specific Super Admin credentials
        String username = "haroldsuper";
        String password = "qwe123!@#";
        String email = "harold@library.edu";
        String contact = "000-000-0000";
        String role = "SuperAdmin";

        try {
            // Connect to your database
            Connection con = DriverManager.getConnection("jdbc:sqlite:library_ba.db");
            
            // Hash the password using BCrypt
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
            
            // Prepare the SQL Injection
            String sql = "INSERT INTO user(username, email, contact, password, role) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(sql);
            
            pst.setString(1, username);
            pst.setString(2, email);
            pst.setString(3, contact);
            pst.setString(4, hashedPassword);
            pst.setString(5, role);
            
            // Execute the creation
            int rows = pst.executeUpdate();
            
            if(rows > 0) {
                System.out.println("=========================================");
                System.out.println("SUCCESS! Super Admin Account Created.");
                System.out.println("Username: " + username);
                System.out.println("Role: " + role);
                System.out.println("You can now log in to the main system!");
                System.out.println("=========================================");
            }
            
            pst.close();
            con.close();
            
        } catch (Exception e) {
            System.err.println("Error creating Super Admin: " + e.getMessage());
        }
    }
}
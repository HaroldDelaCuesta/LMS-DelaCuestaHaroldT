package CONFIG;

public class UserSession {
    private static int userId;
    private static String currentUsername;
    private static String email;
    private static String contact;
    private static String role; // Stores 'SuperAdmin', 'Librarian', or 'Student'
    
    public static void login(int id, String username, String userEmail, String userContact, String userRole) {
        userId = id;
        currentUsername = username;
        email = userEmail;
        contact = userContact;
        role = userRole;
    }
    
    public static int getUserId() { return userId; }
    public static String getUsername() { return currentUsername; }
    public static String getEmail() { return email; }
    public static String getContact() { return contact; }
    public static String getRole() { return role; } 
    
    public static void logout() {
        userId = 0;
        currentUsername = null;
        email = null;
        contact = null;
        role = null;
    }
    
    public static boolean isLoggedIn() {
        return currentUsername != null && !currentUsername.trim().isEmpty();
    }
}
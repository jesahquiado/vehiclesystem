package Main;

import CONFIG.dbConnect;
import java.util.Scanner;
import java.util.List;
import java.util.Map;
import Main.AdminDashboard;
import Main.CustomerDashboard;
import Main.StaffDashboard;  // Changed from InspectorDashboard to StaffDashboard for vehicle registration system

public class main {

    public static void main(String[] args) {
        // Initialize DB Connection and Scanner
        dbConnect con = new dbConnect();
        int choice;
        char cont = 'Y'; 
        Scanner sc = new Scanner(System.in);

        // Label for easy continuation of the main loop
        mainLoop: do {
            System.out.println("===== MAIN MENU =====");
            System.out.println("Welcome to Vehicle Registration System");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            switch (choice) {
                case 1: // LOGIN
                    String em, pas;
                    System.out.print("Enter email: ");
                    em = sc.nextLine().trim();
                    
                    System.out.print("Enter Password: ");
                    // 🔑 Trim password input during LOGIN (Security-related trimming kept for hashing integrity)
                    pas = sc.nextLine().trim(); 

                    // --- SECURE LOGIN LOGIC ---
                    String qry = "SELECT u_id, u_type, u_status, u_pass FROM table_user WHERE u_email = ?";
                    List<Map<String, Object>> result = con.fetchRecords(qry, em);
                    
                    if (result.isEmpty()) {
                        System.out.println("❌ INVALID CREDENTIALS (Email not found)");
                    } else {
                        Map<String, Object> user = result.get(0);
                        String storedHashedPassword = user.get("u_pass").toString();

                        // HASH the trimmed raw input password
                        String inputHashedPassword = dbConnect.hashPassword(pas); 
                        
                        // VERIFY: Compare the newly generated hash with the stored hash
                        if (inputHashedPassword != null && inputHashedPassword.equals(storedHashedPassword)) {
                            // Password is correct!
                            String stat = user.get("u_status").toString();
                            String type = user.get("u_type").toString();
                            int userId = ((Number) user.get("u_id")).intValue();

                            if (stat.equals("Pending")) {
                                System.out.println("⚠️ Account is Pending, Contact the Admin!");
                            } else {
                                System.out.println("✅ LOGIN SUCCESS! Welcome, " + type + "!");
                                
                                // DELEGATION TO DASHBOARD CLASSES
                                if (type.equals("Admin")) {
                                    new AdminDashboard(sc, con).start();
                                } else if (type.equals("Staff")) {  // Changed from Inspector to Staff
                                    new StaffDashboard(sc, con, userId).start();
                                } else if (type.equals("Customer")) {
                                    new CustomerDashboard(sc, con, userId).start();
                                }
                            }
                        } else {
                            // Password verification failed
                            System.out.println("❌ INVALID CREDENTIALS (Incorrect password)");
                        }
                    }
                    break;

                case 2: // REGISTRATION
                    System.out.print("Enter user name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Enter user contact: ");
                    String contact = sc.nextLine().trim();
                    
                    System.out.print("Enter user email: ");
                    String email = sc.nextLine().trim();
                    
                    System.out.print("Enter user Type (1 - Admin/2 - Staff/3 - Customer): ");  // Changed Inspector to Staff
                    int typeInt = sc.nextInt(); 
                    sc.nextLine(); // Consume newline
                    
                    String tp = (typeInt == 1) ? "Admin" : (typeInt == 2) ? "Staff" : "Customer";  // Changed Inspector to Staff
                    
                    System.out.print("Enter Password: ");
                    // 🔑 Trim password input during REGISTRATION (Security-related trimming kept for hashing integrity)
                    String pass = sc.nextLine().trim();
                    
                    // 🔑 HASH THE TRIMMED PASSWORD BEFORE STORING 🔑
                    String hashedPasswordToStore = dbConnect.hashPassword(pass);
                    
                    if (hashedPasswordToStore == null) {
                        System.out.println("❌ Registration failed due to password hashing error.");
                        break;
                    }

                    // Insert record using the hashed password
                    String regSql = "INSERT INTO table_user (u_name, u_contact, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?, ?)";
                    con.addRecord(regSql, name, contact, email, tp, "Pending", hashedPasswordToStore);
                    System.out.println("✅ Registration successful! (Status: Pending - Await admin approval)");
                    break;

                case 3:
                    System.out.println("👋 Thank you for using Vehicle Registration System. Program ended.");
                    sc.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println("❌ Invalid choice.");
            }
            
            System.out.print("Do you want to continue? (Y/N): ");
            String contInput = sc.nextLine();
            cont = contInput.isEmpty() ? 'N' : contInput.toUpperCase().charAt(0);

        } while (cont == 'Y');
        
        // Final cleanup if the user exits via the continue prompt
        sc.close();
        System.out.println("👋 Program ended.");
    }
}

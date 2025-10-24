package Main;

import CONFIG.dbConnect;
import java.util.Scanner;

public class CustomerDashboard {

    private final Scanner sc;
    private final dbConnect con;
    private final int customerId;

    // Constructor...
    public CustomerDashboard(Scanner sc, dbConnect con, int customerId) {
        this.sc = sc;
        this.con = con;
        this.customerId = customerId;
    }
    
    // ------------------------------------
    // --- UTILITY METHODS ----------------
    // ------------------------------------
    
    private void viewVehicles() {
        String query = "SELECT v_id, v_code, v_type, v_price FROM table_vehicles";
        String[] headers = {"Vehicle ID", "Code", "Type", "Price"};
        String[] columns = {"v_id", "v_code", "v_type", "v_price"};
        con.viewRecords(query, headers, columns);
    }
    
    // View Customer's Registrations (Adapted from View My Bookings)
    private void viewMyRegistrations() {
        String query = "SELECT r.r_id, r.v_id, r.r_date, r.r_status, v.v_desc AS vehicle_name " +
                        "FROM table_registrations r " +
                        "JOIN table_vehicles v ON r.v_id = v.v_id " + 
                        "WHERE r.u_id = ?";
        String[] headers = {"Registration ID", "Vehicle ID", "Date", "Status", "Vehicle"};
        String[] columns = {"r_id", "v_id", "r_date", "r_status", "vehicle_name"};
        con.viewRecords(query, headers, columns, customerId);
    }

    // ------------------------------------
    // --- MAIN EXECUTION METHOD ----------
    // ------------------------------------

    public void start() {
        int custOpt;
        do {
            System.out.println("\n===== 🚗 CUSTOMER DASHBOARD 🚗 =====");
            System.out.println("1. View Vehicles | 2. Register Vehicle | 3. View My Registrations | 4. Log Out");
            System.out.print("Enter choice: ");
            custOpt = sc.nextInt();
            sc.nextLine();

            switch (custOpt) {
                case 1:
                    viewVehicles();
                    break;
                case 2: // Register Vehicle
                    handleRegisterVehicle();
                    break;
                case 3:
                    viewMyRegistrations();
                    break;
                case 4:
                    System.out.println("Logging out from Customer Dashboard...");
                    break;
                default:
                    System.out.println("Invalid customer option.");
            }
        } while (custOpt != 4);
    }
    
    private void handleRegisterVehicle() {
        viewVehicles(); // Show vehicles first
        
        System.out.print("Enter Vehicle ID to Register: ");
        int registerVid = sc.nextInt();
        sc.nextLine();
        
        System.out.print("Enter Registration Date (YYYY-MM-DD): ");
        String registerDate = sc.nextLine().trim();
        
        String registerSql = "INSERT INTO table_registrations (u_id, v_id, r_date, r_status) VALUES (?, ?, ?, ?)";
        con.addRecord(registerSql, customerId, registerVid, registerDate, "Pending");
        System.out.println("✅ Registration created successfully! (Status: Pending - Await admin approval)");
    }
}
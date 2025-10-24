package Main;

import CONFIG.dbConnect;
import java.util.Scanner;

public class StaffDashboard {

    private final Scanner sc;
    private final dbConnect con;
    private final int staffId;

    // Constructor...
    public StaffDashboard(Scanner sc, dbConnect con, int staffId) {
        this.sc = sc;
        this.con = con;
        this.staffId = staffId;
    }
    
    // ------------------------------------
    // --- UTILITY METHODS ----------------
    // ------------------------------------
    
    // View Vehicles (Adapted from View Treks)
    private void viewVehicles() {
        String query = "SELECT v_id, v_code, v_desc, v_type, v_price FROM table_vehicles";
        String[] headers = {"Vehicle ID", "Code", "Description", "Type", "Price"};
        String[] columns = {"v_id", "v_code", "v_desc", "v_type", "v_price"};
        con.viewRecords(query, headers, columns);
    }
    
    // View All Registrations (Adapted from View All Bookings)
    private void viewAllRegistrations() {
        String query = "SELECT r.r_id, r.u_id, r.v_id, r.r_date, r.r_status, v.v_desc AS vehicle_name " +
                        "FROM table_registrations r " +
                        "JOIN table_vehicles v ON r.v_id = v.v_id";
        String[] headers = {"Registration ID", "User ID", "Vehicle ID", "Date", "Status", "Vehicle"};
        String[] columns = {"r_id", "u_id", "v_id", "r_date", "r_status", "vehicle_name"};
        con.viewRecords(query, headers, columns);
    }

    // ------------------------------------
    // --- MAIN EXECUTION METHOD ----------
    // ------------------------------------

    public void start() {
        int staffOpt;
        do {
            System.out.println("\n===== 👨‍💼 STAFF DASHBOARD 👨‍💼 =====");
            System.out.println("1. View Vehicles | 2. Add Vehicle | 3. View All Registrations | 4. Manage Registration | 5. Log Out");
            System.out.print("Enter choice: ");
            staffOpt = sc.nextInt();
            sc.nextLine();

            switch (staffOpt) {
                case 1:
                    viewVehicles();
                    break;
                case 2: // Add Vehicle
                    handleAddVehicle();
                    break;
                case 3:
                    viewAllRegistrations();
                    break;
                case 4: // Manage Registration
                    handleManageRegistration();
                    break;
                case 5:
                    System.out.println("Logging out from Staff Dashboard...");
                    break;
                default:
                    System.out.println("Invalid staff option.");
            }
        } while (staffOpt != 5);
    }
    
    private void handleAddVehicle() {
        System.out.print("Enter Vehicle Code: ");
        String vehicleCode = sc.nextLine().trim();
        
        System.out.print("Enter Vehicle Description: ");
        String vehicleDesc = sc.nextLine().trim();
        
        System.out.print("Enter Vehicle Type: ");
        String vehicleType = sc.nextLine().trim();
        
        System.out.print("Enter Vehicle Price (PHP): ");
        double vehiclePrice = sc.nextDouble();
        sc.nextLine();
        
        String addSql = "INSERT INTO table_vehicles (v_code, v_desc, v_type, v_price) VALUES (?, ?, ?, ?)";
        con.addRecord(addSql, vehicleCode, vehicleDesc, vehicleType, vehiclePrice);
        System.out.println("✅ Vehicle added successfully!");
    }
    
    private void handleManageRegistration() {
        viewAllRegistrations(); // Show all registrations first
        
        System.out.print("Enter Registration ID to Manage: ");
        int registrationId = sc.nextInt();
        sc.nextLine();
        
        System.out.println("1. Approve | 2. Reject");
        System.out.print("Enter choice: ");
        int manageChoice = sc.nextInt();
        sc.nextLine();
        
        String newStatus;
        if (manageChoice == 1) {
            newStatus = "Approved";
        } else if (manageChoice == 2) {
            newStatus = "Rejected";
        } else {
            System.out.println("❌ Invalid choice.");
            return;
        }
        
        String updateSql = "UPDATE table_registrations SET r_status = ? WHERE r_id = ?";
        con.updateRecord(updateSql, newStatus, registrationId);
        System.out.println("✅ Registration status updated successfully!");
    }
}
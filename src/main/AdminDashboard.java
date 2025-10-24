package Main;

import CONFIG.dbConnect;
import java.util.Scanner;

public class AdminDashboard {

    private final Scanner sc;
    private final dbConnect con;

    // Constructor to receive the necessary objects (Scanner and DB connection)
    public AdminDashboard(Scanner sc, dbConnect con) {
        this.sc = sc;
        this.con = con;
    }


    // Helper method to create separator lines for the tables (for manual printing if needed)
    private static String createSeparator(int width) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < width; i++) {
            sb.append("-");
        }
        return sb.toString();
    }
    

    private void viewUsers() {
        String query = "SELECT u_id, u_name, u_email, u_contact, u_type, u_status FROM table_user";
        String[] headers = {"ID", "Name", "Email", "Contact", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_email", "u_contact", "u_type", "u_status"};
        con.viewRecords(query, headers, columns);
    }

    // View Vehicles (Adapted from View Treks)
    private void viewVehicles() {
        String query = "SELECT * FROM table_vehicles";
        String[] headers = {"Vehicle ID", "Code", "Description", "Type", "Price"};
        String[] columns = {"v_id", "v_code", "v_desc", "v_type", "v_price"};
        con.viewRecords(query, headers, columns);
    }

    // View All Registrations (Adapted from View All Bookings)
    private void viewRegistrations() {
        String query = "SELECT r.r_id, r.u_id, r.v_id, r.r_date, r.r_status, u.u_name AS customer_name, v.v_desc AS vehicle_name " +
                        "FROM table_registrations r " +
                        "JOIN table_user u ON r.u_id = u.u_id " +
                        "JOIN table_vehicles v ON r.v_id = v.v_id";
        String[] headers = {"Registration ID", "Customer ID", "Vehicle ID", "Date", "Status", "Customer", "Vehicle"};
        String[] columns = {"r_id", "u_id", "v_id", "r_date", "r_status", "customer_name", "vehicle_name"};
        con.viewRecords(query, headers, columns);
    }

    // --- PRIVATE HANDLER METHODS ---

    private void handleAccountApproval() {
        viewUsers();
        System.out.print("Enter ID to Approve: ");
        int ids = sc.nextInt();
        sc.nextLine();
        String sql = "UPDATE table_user SET u_status = ? WHERE u_id = ?";
        con.updateRecord(sql, "Approved", ids);
        System.out.println("✅ User ID " + ids + " has been Approved.");
    }

    private void handleVehicleManagement() {
        System.out.println("Vehicle Management: 1. Add | 2. View | 3. Update | 4. Delete");
        int vehicleOpt = sc.nextInt();
        sc.nextLine();
        
        switch (vehicleOpt) {
            case 1: // Add Vehicle
                System.out.print("Enter Vehicle Code: ");
                String code = sc.nextLine().trim();
                System.out.print("Enter Description: ");
                String desc = sc.nextLine().trim();
                System.out.print("Enter Type: ");
                String type = sc.nextLine().trim();
                System.out.print("Enter Price: ");
                double price = sc.nextDouble();
                sc.nextLine(); 
                
                String addSql = "INSERT INTO table_vehicles (v_code, v_desc, v_type, v_price) VALUES (?, ?, ?, ?)";
                con.addRecord(addSql, code, desc, type, price);
                System.out.println("✅ Vehicle added successfully!");
                break;
            case 2: // View Vehicles
                viewVehicles();
                break;
            case 3: // Update Vehicle
                viewVehicles();
                System.out.print("Enter Vehicle ID to Update: ");
                int vid = sc.nextInt();
                sc.nextLine();
                System.out.print("New Description: ");
                String newDesc = sc.nextLine().trim();
                String upSql = "UPDATE table_vehicles SET v_desc = ? WHERE v_id = ?";
                con.updateRecord(upSql, newDesc, vid);
                System.out.println("✅ Vehicle updated successfully!");
                break;
            case 4: // Delete Vehicle
                viewVehicles();
                System.out.print("Enter Vehicle ID to Delete: ");
                int delVid = sc.nextInt();
                sc.nextLine();
                String delSql = "DELETE FROM table_vehicles WHERE v_id = ?";
                con.deleteRecord(delSql, delVid);
                System.out.println("✅ Vehicle deleted successfully!");
                break;
            default:
                System.out.println("Invalid vehicle option.");
        }
    }
    
    private void handleRegistrationApproval() {
        viewRegistrations();
        
        System.out.print("Enter Registration ID to Approve: ");
        int rid = sc.nextInt();
        sc.nextLine();
        
        // 1. Show available Inspectors for assignment
        String inspectorQuery = "SELECT u_id, u_name FROM table_user WHERE u_type = 'Inspector' AND u_status = 'Approved'";
        String[] inspectorHeaders = {"ID", "Name"};
        String[] inspectorColumns = {"u_id", "u_name"};
        System.out.println("\n--- Available Inspectors ---");
        con.viewRecords(inspectorQuery, inspectorHeaders, inspectorColumns); 
        System.out.println("-----------------------------");
        
        System.out.print("Enter Inspector ID to assign: ");
        int assignInspectorId = sc.nextInt(); 
        sc.nextLine();
        
        // 2. Update registration status AND inspector_id (assuming table_registrations has inspector_id column)
        String regSql = "UPDATE table_registrations SET r_status = ?, inspector_id = ? WHERE r_id = ?";
        con.updateRecord(regSql, "Approved", assignInspectorId, rid); 
        
        System.out.println("✅ Registration ID " + rid + " has been Approved and Inspector ID " + assignInspectorId + " assigned.");
    }

    // --- MAIN EXECUTION METHOD ---

    public void start() {
        int adminOpt;
        do {
            System.out.println("\n===== 👑 ADMIN DASHBOARD 👑 =====");
            System.out.println("1. Approve Account | 2. Manage Vehicles | 3. View All Registrations | 4. Approve Registration (Assign Inspector) | 5. Log Out");
            System.out.print("Enter choice: ");
            adminOpt = sc.nextInt();
            sc.nextLine();

            switch (adminOpt) {
                case 1:
                    handleAccountApproval();
                    break;
                case 2:
                    handleVehicleManagement();
                    break;
                case 3:
                    viewRegistrations();
                    break;
                case 4:
                    handleRegistrationApproval();
                    break;
                case 5:
                    System.out.println("Logging out from Admin Dashboard...");
                    break;
                default:
                    System.out.println("Invalid admin option.");
            }
        } while (adminOpt != 5);
    }
}
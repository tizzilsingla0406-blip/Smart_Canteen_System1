import java.util.Scanner;
import database.DatabaseConnection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {

        try {
            DatabaseConnection.initializeTables();
            System.out.println("MySQL database connection ready. Order tables checked.");
        } catch (SQLException e) {
            System.out.println("Database setup/connection failed: " + e.getMessage());
            System.out.println("Please configure MySQL and db.properties. The app will still open, but JDBC saving will not work until connected.");
        }

        Scanner sc = new Scanner(System.in);

        RestaurantApp app = new RestaurantApp(sc);

        app.start();

        sc.close();
    }
}
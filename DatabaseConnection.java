package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConnection {
    private static String url = "jdbc:mysql://localhost:3306/smart_canteen?useSSL=false&serverTimezone=UTC";
    private static String username = "root";
    private static String password = "";

    static {
        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream("db.properties")) {
            properties.load(input);
            url = properties.getProperty("db.url", url);
            username = properties.getProperty("db.username", username);
            password = properties.getProperty("db.password", password);
        } catch (IOException ignored) { }
        url = System.getenv().getOrDefault("CANTEEN_DB_URL", url);
        username = System.getenv().getOrDefault("CANTEEN_DB_USER", username);
        password = System.getenv().getOrDefault("CANTEEN_DB_PASSWORD", password);
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public static void initializeTables() throws SQLException {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS customers (customer_id VARCHAR(50) PRIMARY KEY, customer_name VARCHAR(100) NOT NULL, phone VARCHAR(20) NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS food_items (food_id INT PRIMARY KEY, food_name VARCHAR(100) NOT NULL, price DECIMAL(10,2) NOT NULL, category VARCHAR(40) NOT NULL, available_quantity INT NOT NULL DEFAULT 0, active BOOLEAN NOT NULL DEFAULT TRUE)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS inventory (food_id INT PRIMARY KEY, stock_quantity INT NOT NULL DEFAULT 0, minimum_stock INT NOT NULL DEFAULT 5, FOREIGN KEY (food_id) REFERENCES food_items(food_id) ON DELETE CASCADE)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS orders (order_id VARCHAR(50) PRIMARY KEY, customer_id VARCHAR(50), customer_name VARCHAR(100) NOT NULL, customer_phone VARCHAR(30), order_status VARCHAR(30) NOT NULL, token_number INT NOT NULL, subtotal DECIMAL(10,2) NOT NULL, discount DECIMAL(10,2) NOT NULL, gst DECIMAL(10,2) NOT NULL, final_amount DECIMAL(10,2) NOT NULL, payment_id VARCHAR(50), payment_mode VARCHAR(20), payment_status VARCHAR(20) NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE SET NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS order_items (item_row_id INT AUTO_INCREMENT PRIMARY KEY, order_id VARCHAR(50) NOT NULL, food_id INT NOT NULL, food_name VARCHAR(100) NOT NULL, quantity INT NOT NULL, unit_price DECIMAL(10,2) NOT NULL, item_subtotal DECIMAL(10,2) NOT NULL, FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE, FOREIGN KEY (food_id) REFERENCES food_items(food_id))");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS payments (payment_id VARCHAR(50) PRIMARY KEY, order_id VARCHAR(50) NOT NULL UNIQUE, amount DECIMAL(10,2) NOT NULL, payment_mode VARCHAR(20) NOT NULL, payment_status VARCHAR(20) NOT NULL, paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS canteen_tables (table_number INT PRIMARY KEY, capacity INT NOT NULL)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS reservations (reservation_id VARCHAR(50) PRIMARY KEY, customer_id VARCHAR(50), customer_name VARCHAR(100) NOT NULL, table_number INT NOT NULL, capacity INT NOT NULL, number_of_people INT NOT NULL, reservation_time VARCHAR(80) NOT NULL, reservation_status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED', created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE SET NULL, FOREIGN KEY (table_number) REFERENCES canteen_tables(table_number))");
        }
        seedMenu();
        try (Connection c=getConnection(); Statement s=c.createStatement()) { s.executeUpdate("INSERT IGNORE INTO canteen_tables(table_number,capacity) VALUES (1,2),(2,2),(3,4),(4,4),(5,6),(6,8)"); }
    }

    private static void seedMenu() throws SQLException {
        String[][] foods = {{"1","Burger","120","STARTER","20"},{"2","Pizza","250","MAIN_COURSE","15"},{"3","Pasta","180","MAIN_COURSE","12"},{"4","Ice Cream","80","DESSERT","10"},{"5","Cold Coffee","100","BEVERAGE","20"}};
        try (Connection c = getConnection()) {
            String foodSql = "INSERT IGNORE INTO food_items(food_id,food_name,price,category,available_quantity) VALUES(?,?,?,?,?)";
            String stockSql = "INSERT IGNORE INTO inventory(food_id,stock_quantity,minimum_stock) VALUES(?,?,5)";
            try (PreparedStatement f = c.prepareStatement(foodSql); PreparedStatement i = c.prepareStatement(stockSql)) {
                for (String[] row : foods) {
                    f.setInt(1,Integer.parseInt(row[0])); f.setString(2,row[1]); f.setBigDecimal(3,new java.math.BigDecimal(row[2])); f.setString(4,row[3]); f.setInt(5,Integer.parseInt(row[4])); f.addBatch();
                    i.setInt(1,Integer.parseInt(row[0])); i.setInt(2,Integer.parseInt(row[4])); i.addBatch();
                }
                f.executeBatch(); i.executeBatch();
            }
        }
    }
}

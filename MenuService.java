package menu;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MenuService {
    private Menu menu;

    public MenuService() {
        menu = new Menu();
        loadMenu();
    }

    public void loadMenu() {
        Menu loaded = new Menu();
        String sql = "SELECT food_id, food_name, price, category, available_quantity FROM food_items WHERE active=TRUE ORDER BY food_id";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                loaded.addItem(new MenuItem(r.getInt("food_id"), r.getString("food_name"),
                    r.getDouble("price"), Category.valueOf(r.getString("category")), r.getInt("available_quantity")));
            }
            if (!loaded.getItems().isEmpty()) menu = loaded;
        } catch (Exception e) {
            System.out.println("Using sample menu because database menu could not be loaded: " + e.getMessage());
            if (menu.getItems().isEmpty()) {
                menu.addItem(new MenuItem(1,"Burger",120,Category.STARTER,20));
                menu.addItem(new MenuItem(2,"Pizza",250,Category.MAIN_COURSE,15));
                menu.addItem(new MenuItem(3,"Pasta",180,Category.MAIN_COURSE,12));
                menu.addItem(new MenuItem(4,"Ice Cream",80,Category.DESSERT,10));
                menu.addItem(new MenuItem(5,"Cold Coffee",100,Category.BEVERAGE,20));
            }
        }
    }

    public void displayMenu() { menu.displayMenu(); }
    public Menu getMenu() { return menu; }

    public boolean addFoodItem(MenuItem item) {
        if (item == null || item.getItemId() <= 0 || item.getItemName() == null || item.getItemName().trim().isEmpty() || item.getPrice() <= 0 || item.getQuantity() < 0) {
            System.out.println("Enter a valid food ID, name, positive price and non-negative stock.");
            return false;
        }
        String sql = "INSERT INTO food_items(food_id,food_name,price,category,available_quantity) VALUES(?,?,?,?,?)";
        try (Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p=c.prepareStatement(sql)) {
                    p.setInt(1,item.getItemId()); p.setString(2,item.getItemName()); p.setDouble(3,item.getPrice());
                    p.setString(4,item.getCategory().name()); p.setInt(5,item.getQuantity()); p.executeUpdate();
                }
                try (PreparedStatement stock=c.prepareStatement("INSERT INTO inventory(food_id,stock_quantity,minimum_stock) VALUES(?,?,5)")) {
                    stock.setInt(1,item.getItemId()); stock.setInt(2,item.getQuantity()); stock.executeUpdate();
                }
                c.commit(); loadMenu(); return true;
            } catch (SQLException e) { c.rollback(); System.out.println("Could not add food: " + e.getMessage()); return false; }
            finally { c.setAutoCommit(true); }
        } catch (SQLException e) { System.out.println("Could not add food: " + e.getMessage()); return false; }
    }

    public boolean updatePrice(int id, double price) {
        if (price <= 0) return false;
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("UPDATE food_items SET price=? WHERE food_id=? AND active=TRUE")) {
            p.setDouble(1,price); p.setInt(2,id); boolean ok=p.executeUpdate()>0; loadMenu(); return ok;
        } catch(SQLException e) { System.out.println(e.getMessage()); return false; }
    }

    public boolean removeFoodItem(int id) {
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("UPDATE food_items SET active=FALSE WHERE food_id=?")) {
            p.setInt(1,id); boolean ok=p.executeUpdate()>0; loadMenu(); return ok;
        } catch(SQLException e) { System.out.println(e.getMessage()); return false; }
    }

    public boolean restock(int id, int quantity) {
        if (quantity <= 0) return false;
        try (Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement p=c.prepareStatement("UPDATE inventory SET stock_quantity=stock_quantity+? WHERE food_id=?")) {
                    p.setInt(1,quantity); p.setInt(2,id); updated=p.executeUpdate();
                }
                if(updated==0) { c.rollback(); return false; }
                try (PreparedStatement f=c.prepareStatement("UPDATE food_items SET available_quantity=available_quantity+? WHERE food_id=?")) {
                    f.setInt(1,quantity); f.setInt(2,id); f.executeUpdate();
                }
                c.commit(); loadMenu(); return true;
            } catch(SQLException e) { c.rollback(); System.out.println(e.getMessage()); return false; }
            finally { c.setAutoCommit(true); }
        } catch(SQLException e) { System.out.println(e.getMessage()); return false; }
    }
}
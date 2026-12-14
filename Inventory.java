package inventory;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class Inventory {
    private ArrayList<InventoryItem> items=new ArrayList<>();

    public void loadInventory() {
        items.clear();
        String sql="SELECT food_id,food_name,stock_quantity,minimum_stock FROM inventory JOIN food_items USING(food_id) ORDER BY food_id";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            while(r.next()) items.add(new InventoryItem(r.getInt("food_id"),r.getString("food_name"),r.getInt("stock_quantity"),r.getInt("minimum_stock")));
        } catch(SQLException e) {System.out.println("Could not load inventory: "+e.getMessage());}
    }

    public void addInventoryItem(InventoryItem item) { items.add(item); }

    public InventoryItem findItem(int itemId) {
        for(InventoryItem item:items) if(item.getItemId()==itemId)return item;
        return null;
    }

    public void restockItem(int itemId,int quantity) {
        if(quantity<=0){System.out.println("Enter a positive quantity.");return;}
        try(Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try(PreparedStatement p=c.prepareStatement("UPDATE inventory SET stock_quantity=stock_quantity+? WHERE food_id=?");
                PreparedStatement f=c.prepareStatement("UPDATE food_items SET available_quantity=available_quantity+? WHERE food_id=?")) {
                p.setInt(1,quantity);p.setInt(2,itemId);
                if(p.executeUpdate()==0){c.rollback();System.out.println("Inventory item not found.");return;}
                f.setInt(1,quantity);f.setInt(2,itemId);f.executeUpdate();
                c.commit();System.out.println("Stock updated successfully.");loadInventory();
            } catch(SQLException e){c.rollback();System.out.println("Restock failed: "+e.getMessage());}
            finally{c.setAutoCommit(true);}
        } catch(SQLException e){System.out.println("Database error: "+e.getMessage());}
    }

    public void displayInventory() {
        loadInventory();System.out.println("\n========== INVENTORY ==========");
        if(items.isEmpty())System.out.println("No inventory records.");
        for(InventoryItem item:items)item.displayItem();
    }

    public void displayLowStockItems() {
        loadInventory();System.out.println("\n========== LOW STOCK ITEMS ==========");
        boolean found=false;
        for(InventoryItem item:items)if(item.isLowStock()){item.displayItem();found=true;}
        if(!found)System.out.println("No low-stock items.");
    }
}

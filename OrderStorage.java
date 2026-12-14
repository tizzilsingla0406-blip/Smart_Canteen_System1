package storage;

import database.DatabaseConnection;
import order.Order;
import order.OrderItem;
import billing.Bill;
import payment.Payment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderStorage {
    public void saveCustomer(users.Customer customer) {
        String sql="INSERT IGNORE INTO customers(customer_id,customer_name,phone) VALUES(?,?,?)";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,customer.getUserId()); p.setString(2,customer.getName()); p.setString(3,customer.getPhone()); p.executeUpdate();
        } catch(SQLException e) { System.out.println("Customer registration could not be saved: "+e.getMessage()); }
    }

    public void displayCustomerOrders(String phone) {
        String sql="SELECT order_id,order_status,final_amount,payment_status,created_at FROM orders WHERE customer_phone=? ORDER BY created_at DESC";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,phone);
            try(ResultSet r=p.executeQuery()) {
                boolean found=false; System.out.println("\\n========== YOUR PREVIOUS ORDERS ==========");
                while(r.next()) { found=true; System.out.println(r.getString(1)+" | "+r.getString(2)+" | Rs. "+r.getBigDecimal(3)+" | "+r.getString(4)+" | "+r.getTimestamp(5)); }
                if(!found) System.out.println("No previous orders found.");
            }
        } catch(SQLException e) { System.out.println("Could not load customer orders: "+e.getMessage()); }
    }

    public boolean saveOrder(Order order, Bill bill, Payment payment) {
        String orderSql = "INSERT INTO orders(order_id,customer_id,customer_name,customer_phone,order_status,token_number,subtotal,discount,gst,final_amount,payment_id,payment_mode,payment_status) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";
        String itemSql = "INSERT INTO order_items(order_id,food_id,food_name,quantity,unit_price,item_subtotal) VALUES(?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement customer = c.prepareStatement("INSERT IGNORE INTO customers(customer_id,customer_name,phone) VALUES(?,?,?)")) {
                    customer.setString(1,order.getCustomer().getUserId());
                    customer.setString(2,order.getCustomer().getName());
                    customer.setString(3,order.getCustomer().getPhone());
                    customer.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement(orderSql)) {
                    p.setString(1,order.getOrderId()); p.setString(2,order.getCustomer().getUserId());
                    p.setString(3,order.getCustomer().getName()); p.setString(4,order.getCustomer().getPhone());
                    p.setString(5,order.getStatus().name()); p.setInt(6,order.getToken().getTokenNumber());
                    p.setDouble(7,bill.getSubtotal()); p.setDouble(8,bill.getDiscount()); p.setDouble(9,bill.getGST());
                    p.setDouble(10,bill.getFinalAmount()); p.setString(11,payment.getPaymentId());
                    p.setString(12,payment.getPaymentMode().name()); p.setString(13,payment.getPaymentStatus());
                    p.executeUpdate();
                }
                try (PreparedStatement item = c.prepareStatement(itemSql);
                     PreparedStatement stock = c.prepareStatement("UPDATE inventory SET stock_quantity=stock_quantity-? WHERE food_id=? AND stock_quantity>=?");
                     PreparedStatement food = c.prepareStatement("UPDATE food_items SET available_quantity=available_quantity-? WHERE food_id=? AND available_quantity>=?")) {
                    for (OrderItem oi : order.getOrderItems()) {
                        int id=oi.getMenuItem().getItemId(), qty=oi.getQuantity();
                        stock.setInt(1,qty); stock.setInt(2,id); stock.setInt(3,qty);
                        if (stock.executeUpdate()!=1) throw new SQLException("Insufficient inventory for " + oi.getMenuItem().getItemName());
                        food.setInt(1,qty); food.setInt(2,id); food.setInt(3,qty);
                        if (food.executeUpdate()!=1) throw new SQLException("Food stock is insufficient.");
                        item.setString(1,order.getOrderId()); item.setInt(2,id); item.setString(3,oi.getMenuItem().getItemName());
                        item.setInt(4,qty); item.setDouble(5,oi.getMenuItem().getPrice()); item.setDouble(6,oi.getSubtotal()); item.addBatch();
                    }
                    item.executeBatch();
                }
                try (PreparedStatement pay=c.prepareStatement("INSERT INTO payments(payment_id,order_id,amount,payment_mode,payment_status) VALUES(?,?,?,?,?)")) {
                    pay.setString(1,payment.getPaymentId()); pay.setString(2,order.getOrderId()); pay.setDouble(3,payment.getAmount());
                    pay.setString(4,payment.getPaymentMode().name()); pay.setString(5,payment.getPaymentStatus()); pay.executeUpdate();
                }
                c.commit();
                System.out.println("Order, payment and inventory saved in MySQL.");
                return true;
            } catch (SQLException e) {
                c.rollback();
                System.out.println("Order transaction rolled back: " + e.getMessage());
                return false;
            } finally { c.setAutoCommit(true); }
        } catch (SQLException e) {
            System.out.println("Database save failed: " + e.getMessage());
            return false;
        }
    }

    public void displaySavedOrders() {
        String sql="SELECT order_id,customer_name,order_status,final_amount,payment_mode,payment_status,created_at FROM orders ORDER BY created_at DESC";
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            System.out.println("\n========== ORDERS STORED IN MYSQL ==========");
            boolean found=false;
            while(r.next()) { found=true; System.out.println(r.getString("order_id")+" | "+r.getString("customer_name")+" | "+r.getString("order_status")+" | Rs. "+r.getBigDecimal("final_amount")+" | "+r.getString("payment_mode")+" "+r.getString("payment_status")+" | "+r.getTimestamp("created_at")); }
            if(!found) System.out.println("No orders saved yet.");
        } catch(SQLException e) { System.out.println("Could not read orders: "+e.getMessage()); }
    }

    public void updateOrderStatus(String id, String status) {
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("UPDATE orders SET order_status=? WHERE order_id=?")) {
            p.setString(1,status); p.setString(2,id);
            System.out.println(p.executeUpdate()>0 ? "Order status updated." : "Order not found.");
        } catch(SQLException e) { System.out.println("Status update failed: "+e.getMessage()); }
    }

    public void trackOrder(String id) {
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT order_id,customer_name,order_status,final_amount,created_at FROM orders WHERE order_id=?")) {
            p.setString(1,id);
            try(ResultSet r=p.executeQuery()) {
                if(r.next()) System.out.println("Order "+r.getString(1)+" | "+r.getString(2)+" | "+r.getString(3)+" | Rs. "+r.getBigDecimal(4)+" | "+r.getTimestamp(5));
                else System.out.println("Order not found.");
            }
        } catch(SQLException e) { System.out.println("Tracking failed: "+e.getMessage()); }
    }
}

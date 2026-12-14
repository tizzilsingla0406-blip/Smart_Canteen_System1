package report;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportGenerator {
    public void displayDatabaseReport() {
        String sql="SELECT COUNT(*) total_orders, COALESCE(SUM(CASE WHEN payment_status='SUCCESS' THEN final_amount ELSE 0 END),0) revenue, COALESCE(AVG(CASE WHEN payment_status='SUCCESS' THEN final_amount END),0) average_value FROM orders";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            if(r.next()) {
                System.out.println("\n========== SALES REPORT ==========");
                System.out.println("Total Orders: "+r.getInt("total_orders"));
                System.out.println("Successful Revenue: Rs. "+r.getBigDecimal("revenue"));
                System.out.println("Average Successful Order: Rs. "+r.getBigDecimal("average_value"));
            }
            try(PreparedStatement summary=c.prepareStatement("SELECT order_status,payment_status,COUNT(*) total FROM orders GROUP BY order_status,payment_status"); ResultSet statuses=summary.executeQuery()) {
                System.out.println("\nOrder / Payment Status Summary:");
                while(statuses.next()) System.out.println(statuses.getString(1)+" / "+statuses.getString(2)+" : "+statuses.getInt(3));
            }
            try(PreparedStatement popular=c.prepareStatement("SELECT food_name,SUM(quantity) qty FROM order_items GROUP BY food_id,food_name ORDER BY qty DESC LIMIT 5"); ResultSet items=popular.executeQuery()) {
                System.out.println("\nMost Popular Items:");
                while(items.next())System.out.println(items.getString(1)+" - "+items.getInt(2)+" sold");
            }
            try(PreparedStatement daily=c.prepareStatement("SELECT DATE(created_at) sale_date, COUNT(*) orders_count, SUM(CASE WHEN payment_status='SUCCESS' THEN final_amount ELSE 0 END) revenue FROM orders GROUP BY DATE(created_at) ORDER BY sale_date DESC LIMIT 7"); ResultSet days=daily.executeQuery()) {
                System.out.println("\nDaily Sales:");
                while(days.next())System.out.println(days.getDate(1)+" | Orders: "+days.getInt(2)+" | Revenue: Rs. "+days.getBigDecimal(3));
            }
        } catch(SQLException e){System.out.println("Report unavailable: "+e.getMessage());}
    }
}

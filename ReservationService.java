package reservation;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import users.Customer;

public class ReservationService {
    private static final int[] CAPACITIES={2,2,4,4,6,8};

    public void displayTables() {
        System.out.println("\n========== RESTAURANT TABLES ==========");
        for(int i=0;i<CAPACITIES.length;i++) {
            int table=i+1; boolean available=true;
            try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM reservations WHERE table_number=? AND reservation_status='CONFIRMED'")) {
                p.setInt(1,table); try(ResultSet r=p.executeQuery()){ if(r.next()) available=r.getInt(1)==0; }
            } catch(SQLException e) { System.out.println("Database unavailable: "+e.getMessage()); return; }
            System.out.println("Table "+table+" | Capacity "+CAPACITIES[i]+" | "+(available?"Available":"Reserved"));
        }
    }

    public Reservation reserveTable(Customer customer,int people,String time) {
        if(people<=0 || people>8) { System.out.println("Enter a valid number of people (1-8)."); return null; }
        try(Connection c=DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int chosen=0, capacity=0;
                try(PreparedStatement tables=c.prepareStatement("SELECT table_number,capacity FROM canteen_tables WHERE capacity>=? ORDER BY capacity,table_number FOR UPDATE")) {
                    tables.setInt(1,people);
                    try(ResultSet candidates=tables.executeQuery()) {
                        while(candidates.next()) {
                            int number=candidates.getInt(1);
                            try(PreparedStatement check=c.prepareStatement("SELECT COUNT(*) FROM reservations WHERE table_number=? AND reservation_status='CONFIRMED'")) {
                                check.setInt(1,number);
                                try(ResultSet count=check.executeQuery()) {
                                    if(count.next() && count.getInt(1)==0) { chosen=number; capacity=candidates.getInt(2); break; }
                                }
                            }
                        }
                    }
                }
                if(chosen==0){ c.rollback(); System.out.println("No suitable table is available."); return null; }
                String id="RES"+System.currentTimeMillis();
                try(PreparedStatement p=c.prepareStatement("INSERT INTO reservations(reservation_id,customer_id,customer_name,table_number,capacity,number_of_people,reservation_time) VALUES(?,?,?,?,?,?,?)")) {
                    p.setString(1,id); p.setString(2,customer.getUserId()); p.setString(3,customer.getName()); p.setInt(4,chosen); p.setInt(5,capacity); p.setInt(6,people); p.setString(7,time); p.executeUpdate();
                }
                c.commit(); System.out.println("Reservation confirmed. ID: "+id+" | Table: "+chosen); return null;
            } catch(SQLException e){c.rollback();System.out.println("Reservation failed: "+e.getMessage());return null;}
            finally{c.setAutoCommit(true);}
        } catch(SQLException e){System.out.println("Database error: "+e.getMessage());return null;}
    }

    public void cancelReservation(String id) {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("UPDATE reservations SET reservation_status='CANCELLED' WHERE reservation_id=? AND reservation_status='CONFIRMED'")) {
            p.setString(1,id); System.out.println(p.executeUpdate()>0?"Reservation cancelled.":"Active reservation not found.");
        } catch(SQLException e){System.out.println("Cancellation failed: "+e.getMessage());}
    }

    public void displayReservations() {
        String sql="SELECT reservation_id,customer_name,table_number,number_of_people,reservation_time,reservation_status FROM reservations ORDER BY created_at DESC";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            System.out.println("\n========== RESERVATIONS ==========");
            boolean found=false; while(r.next()){found=true;System.out.println(r.getString(1)+" | "+r.getString(2)+" | Table "+r.getInt(3)+" | People "+r.getInt(4)+" | "+r.getString(5)+" | "+r.getString(6));}
            if(!found)System.out.println("No reservations.");
        } catch(SQLException e){System.out.println("Could not load reservations: "+e.getMessage());}
    }
}

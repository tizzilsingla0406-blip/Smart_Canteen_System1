package billing;
import payment.Payment;
import java.io.FileWriter;
import java.io.IOException;
public class Receipt {
    public void printReceipt(Bill bill, Payment payment) {
        System.out.println("\n==================================");
        System.out.println("       SMART CANTEEN RECEIPT");
        System.out.println("==================================");
        System.out.println("Order ID: "+bill.getOrder().getOrderId());
        System.out.println("Customer: "+bill.getOrder().getCustomer().getName());
        for(order.OrderItem item:bill.getOrder().getOrderItems()) item.displayOrderItem();
        System.out.println("Subtotal: Rs. "+bill.getSubtotal());
        System.out.println("Discount: Rs. "+bill.getDiscount());
        System.out.println("GST: Rs. "+bill.getGST());
        System.out.println("Final Amount: Rs. "+bill.getFinalAmount());
        System.out.println("Payment: "+payment.getPaymentMode()+" - "+payment.getPaymentStatus());
        System.out.println("==================================");
        try(FileWriter writer=new FileWriter("data/orders.txt",true)) {
            writer.write("Order ID: "+bill.getOrder().getOrderId()+"\nCustomer: "+bill.getOrder().getCustomer().getName()+"\nFinal Amount: Rs. "+bill.getFinalAmount()+"\nPayment: "+payment.getPaymentMode()+" - "+payment.getPaymentStatus()+"\n-----------------------------\n");
            System.out.println("Receipt record saved to data/orders.txt");
        } catch(IOException e) {System.out.println("Could not save receipt file: "+e.getMessage());}
    }
}

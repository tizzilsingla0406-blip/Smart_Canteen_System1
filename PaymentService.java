package payment;

import java.util.Scanner;

public class PaymentService {
    private final Scanner sc;
    public PaymentService(Scanner sc) { this.sc=sc; }

    public Payment processPayment(double amount) {
        System.out.println("\n========== PAYMENT ==========");
        System.out.printf("Amount to Pay: Rs. %.2f%n",amount);
        System.out.println("1. Cash Payment");
        System.out.println("2. Simulated UPI Payment");
        System.out.print("Choose payment mode: ");
        int choice;
        if(!sc.hasNextInt()){sc.nextLine();return failed(amount);}
        choice=sc.nextInt(); sc.nextLine();
        if(choice==1) {
            System.out.println("Cash payment received.");
            return new Payment(utility.IdGenerator.getOrderId()+"P",amount,PaymentMode.CASH,"SUCCESS");
        }
        if(choice==2) {
            System.out.println("This is a UPI simulation only; no real money is transferred.");
            System.out.println("1. Simulate success  2. Simulate failure");
            System.out.print("Select result: ");
            if(sc.hasNextInt() && sc.nextInt()==1){sc.nextLine();return new Payment(utility.IdGenerator.getOrderId()+"P",amount,PaymentMode.UPI,"SUCCESS");}
            if(sc.hasNextLine())sc.nextLine();
            return failed(amount);
        }
        System.out.println("Invalid payment option.");
        return failed(amount);
    }
    private Payment failed(double amount) {
        return new Payment(utility.IdGenerator.getOrderId()+"P",amount,PaymentMode.CASH,"FAILED");
    }
}

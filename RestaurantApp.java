import order.*;
import billing.*;
import payment.*;
import storage.OrderStorage;
import exceptions.*;
import java.util.Scanner;
import users.*;
import menu.*;
import reservation.ReservationService;
import report.ReportGenerator;
import inventory.Inventory;

public class RestaurantApp {
    private final Scanner sc;
    private final MenuService menuService;
    private final OrderService orderService = new OrderService();
    private final BillCalculator billCalculator = new BillCalculator();
    private final PaymentService paymentService;
    private final OrderStorage orderStorage = new OrderStorage();
    private final ReservationService reservationService = new ReservationService();
    private final ReportGenerator reportGenerator = new ReportGenerator();
    private final Inventory inventory = new Inventory();

    public RestaurantApp(Scanner sc) {
        this.sc=sc;
        menuService=new MenuService();
        paymentService=new PaymentService(sc);
    }

    private int readInt(String message) {
        System.out.print(message);
        while(!sc.hasNextInt()) { System.out.println("Please enter a valid number."); sc.nextLine(); System.out.print(message); }
        int value=sc.nextInt(); sc.nextLine(); return value;
    }
    private String readLine(String message) { System.out.print(message); return sc.nextLine().trim(); }

    public void start() {
        int choice;
        do {
            System.out.println("\n===== SMART CANTEEN MANAGEMENT =====");
            System.out.println("1. Customer"); System.out.println("2. Admin"); System.out.println("3. Exit");
            choice=readInt("Enter choice: ");
            if(choice==1) customerLogin();
            else if(choice==2) adminLogin();
            else if(choice==3) System.out.println("Thank you!");
            else System.out.println("Invalid choice.");
        } while(choice!=3);
    }

    private void customerLogin() {
        String name=readLine("Enter customer name: ");
        String phone=readLine("Enter phone number: ");
        if(name.isEmpty() || phone.isEmpty()) { System.out.println("Name and phone are required."); return; }
        Customer customer=new Customer(utility.IdGenerator.getCustomerId(),name,phone);
        orderStorage.saveCustomer(customer);
        Cart cart=new Cart();
        int choice;
        do {
            System.out.println("\n===== CUSTOMER MENU =====");
            System.out.println("1. View Menu  2. Add to Cart  3. View Cart");
            System.out.println("4. Remove Cart Item  5. Place Order  6. Track Order");
            System.out.println("7. Reserve Table  8. Cancel Reservation  9. My Previous Orders  10. Logout");
            choice=readInt("Choice: ");
            switch(choice) {
                case 1: menuService.loadMenu(); menuService.displayMenu(); break;
                case 2:
                    menuService.loadMenu(); menuService.displayMenu();
                    int id=readInt("Food ID: "), qty=readInt("Quantity: ");
                    MenuItem item=menuService.getMenu().findItem(id);
                    cart.addItem(item,qty); break;
                case 3: cart.displayCart(); break;
                case 4: cart.displayCart(); cart.removeItem(readInt("Food ID to remove: ")); break;
                case 5: placeOrder(customer,cart); break;
                case 6: orderStorage.trackOrder(readLine("Order ID: ")); break;
                case 7:
                    reservationService.displayTables();
                    int people=readInt("Number of people: ");
                    reservationService.reserveTable(customer,people,readLine("Reservation date/time: "));
                    break;
                case 8: reservationService.cancelReservation(readLine("Reservation ID: ")); break;
                case 9: orderStorage.displayCustomerOrders(phone); break;
                case 10: System.out.println("Logged out."); break;
                default: System.out.println("Invalid choice.");
            }
        } while(choice!=10);
    }

    private void placeOrder(Customer customer, Cart cart) {
        if(cart.isEmpty()) { System.out.println("Cart is empty."); return; }
        menuService.loadMenu();
        Order order=orderService.createOrder(customer);
        try {
            for(OrderItem ci:cart.getCartItems()) {
                orderService.addItemToOrder(order,menuService.getMenu(),ci.getMenuItem().getItemId(),ci.getQuantity());
            }
            Bill bill=billCalculator.generateBill(order); bill.displayBill();
            Payment payment=paymentService.processPayment(bill.getFinalAmount());
            if(!"SUCCESS".equals(payment.getPaymentStatus())) { order.setStatus(OrderStatus.CANCELLED); System.out.println("Payment failed. No stock was deducted."); return; }
            if(orderStorage.saveOrder(order,bill,payment)) {
                new Receipt().printReceipt(bill,payment);
                cart.clearCart(); menuService.loadMenu();
            } else {
                order.setStatus(OrderStatus.CANCELLED);
                System.out.println("Order was not confirmed because database saving failed. Please try again.");
            }
        } catch(InvalidOrderException | OutOfStockException e) {
            order.setStatus(OrderStatus.CANCELLED); System.out.println(e.getMessage());
        }
    }

    private void adminLogin() {
        String username=readLine("Username: "), password=readLine("Password: ");
        Admin admin=new Admin("A101",username,password);
        if(!admin.login(username,password)) { System.out.println("Invalid credentials."); return; }
        int choice;
        do {
            System.out.println("\n===== ADMIN DASHBOARD =====");
            System.out.println("1. View Orders  2. Search/Track Order  3. Update Order Status");
            System.out.println("4. Sales Reports  5. View Menu  6. Add Food");
            System.out.println("7. Update Food Price  8. Remove Food  9. Restock Food");
            System.out.println("10. Low Stock  11. View Reservations  12. Cancel Reservation  13. Logout");
            choice=readInt("Choice: ");
            switch(choice) {
                case 1: orderStorage.displaySavedOrders(); break;
                case 2: orderStorage.trackOrder(readLine("Order ID: ")); break;
                case 3:
                    String oid=readLine("Order ID: ");
                    String status=readLine("Status (PLACED/CONFIRMED/PREPARING/READY/SERVED/CANCELLED): ").toUpperCase();
                    try { OrderStatus.valueOf(status); orderStorage.updateOrderStatus(oid,status); }
                    catch(IllegalArgumentException e) { System.out.println("Invalid order status."); }
                    break;
                case 4: reportGenerator.displayDatabaseReport(); break;
                case 5: menuService.loadMenu(); menuService.displayMenu(); break;
                case 6:
                    int newId=readInt("New food ID: "); String foodName=readLine("Food name: ");
                    double price=readDouble("Price: "); String cat=readLine("Category (STARTER/MAIN_COURSE/DESSERT/BEVERAGE): ").toUpperCase();
                    int stock=readInt("Opening stock: ");
                    try { if(menuService.addFoodItem(new MenuItem(newId,foodName,price,Category.valueOf(cat),stock))) System.out.println("Food added."); else System.out.println("Could not add food."); }
                    catch(Exception e) { System.out.println("Invalid food details."); }
                    break;
                case 7: if(menuService.updatePrice(readInt("Food ID: "),readDouble("New price: "))) System.out.println("Price updated."); else System.out.println("Update failed."); break;
                case 8: if(menuService.removeFoodItem(readInt("Food ID: "))) System.out.println("Food removed from active menu."); else System.out.println("Food not found."); break;
                case 9: inventory.restockItem(readInt("Food ID: "),readInt("Quantity to add: ")); menuService.loadMenu(); break;
                case 10: inventory.displayLowStockItems(); break;
                case 11: reservationService.displayReservations(); break;
                case 12: reservationService.cancelReservation(readLine("Reservation ID: ")); break;
                case 13: System.out.println("Admin logged out."); break;
                default: System.out.println("Invalid choice.");
            }
        } while(choice!=13);
    }

    private double readDouble(String message) {
        System.out.print(message);
        while(!sc.hasNextDouble()) { System.out.println("Enter a valid amount."); sc.nextLine(); System.out.print(message); }
        double value=sc.nextDouble(); sc.nextLine(); return value;
    }

}

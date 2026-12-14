package utility;

public class IdGenerator {
    private static int customerCounter=100;
    public static String getCustomerId() { return "C"+System.currentTimeMillis()+"_"+(++customerCounter); }
    public static String getOrderId() { return "O"+System.currentTimeMillis(); }
}

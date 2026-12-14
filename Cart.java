package order;

import java.util.ArrayList;
import menu.MenuItem;

public class Cart {
    private ArrayList<OrderItem> cartItems = new ArrayList<>();

    public void addItem(MenuItem item, int quantity) {
        if(item==null || quantity<=0) { System.out.println("Invalid item or quantity!"); return; }
        int alreadyInCart=0;
        for(OrderItem current:cartItems) if(current.getMenuItem().getItemId()==item.getItemId()) alreadyInCart=current.getQuantity();
        if(alreadyInCart+quantity>item.getQuantity()) { System.out.println("Not enough stock available!"); return; }
        removeItemSilently(item.getItemId());
        cartItems.add(new OrderItem(item,alreadyInCart+quantity));
        System.out.println("Cart updated.");
    }
    private void removeItemSilently(int id) {
        for(int i=0;i<cartItems.size();i++) {
            if(cartItems.get(i).getMenuItem().getItemId()==id) { cartItems.remove(i); return; }
        }
    }
    public void removeItem(int id) {
        int before=cartItems.size(); removeItemSilently(id);
        System.out.println(before==cartItems.size()?"Food ID not found in cart.":"Item removed from cart.");
    }
    public void displayCart() {
        if(cartItems.isEmpty()){System.out.println("Your cart is empty!");return;}
        System.out.println("\n========== YOUR CART ==========");
        for(OrderItem item:cartItems)item.displayOrderItem();
        System.out.println("Total: Rs. "+calculateTotal());
    }
    public double calculateTotal(){double total=0;for(OrderItem item:cartItems)total+=item.getSubtotal();return total;}
    public boolean isEmpty(){return cartItems.isEmpty();}
    public ArrayList<OrderItem> getCartItems(){return cartItems;}
    public void clearCart(){cartItems.clear();}
}

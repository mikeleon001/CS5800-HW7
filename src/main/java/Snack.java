
public class Snack {
    private String name;
    private double price;
    private int quantity;
    
    public Snack(String name, double price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }
    
    public String getName() {
        return name;
    }
    
    public double getPrice() {
        return price;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void decrementQuantity() {
        if (quantity > 0) {
            quantity--;
        }
    }
    
    public boolean isAvailable() {
        return quantity > 0;
    }
    
    @Override
    public String toString() {
        return name + " ($" + String.format("%.2f", price) + ") - Qty: " + quantity;
    }
}

public abstract class SnackDispenseHandler {
    protected SnackDispenseHandler nextHandler;
    protected Snack snack;
    
    public SnackDispenseHandler(Snack snack) {
        this.snack = snack;
    }
    
    public void setNextHandler(SnackDispenseHandler nextHandler) {
        this.nextHandler = nextHandler;
    }
    
    public boolean handleRequest(String snackName, double money) {
        if (snack.getName().equalsIgnoreCase(snackName)) {
            return dispense(money);
        }
        
        if (nextHandler != null) {
            return nextHandler.handleRequest(snackName, money);
        }
        
        System.out.println("Snack '" + snackName + "' not found in vending machine.");
        return false;
    }
    

    private boolean dispense(double money) {
        if (money < snack.getPrice()) {
            System.out.println("Insufficient funds. " + snack.getName() + " costs $" + 
                             String.format("%.2f", snack.getPrice()) + 
                             ", but only $" + String.format("%.2f", money) + " inserted.");
            return false;
        }
        
        if (!snack.isAvailable()) {
            System.out.println(snack.getName() + " is out of stock!");
            return false;
        }
        
        System.out.println("Dispensing " + snack.getName() + "...");
        snack.decrementQuantity();
        
        double change = money - snack.getPrice();
        if (change > 0) {
            System.out.println("Returning change: $" + String.format("%.2f", change));
        }
        
        return true;
    }
}

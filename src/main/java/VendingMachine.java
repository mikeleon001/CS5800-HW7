import java.util.HashMap;
import java.util.Map;

public class VendingMachine {
    private StateOfVendingMachine idleState;
    private StateOfVendingMachine hasSelectionState;
    private StateOfVendingMachine hasMoneyState;
    private StateOfVendingMachine dispensingState;
    
    private StateOfVendingMachine currentState;
    
    private Map<String, Snack> snacks;
    
    private SnackDispenseHandler snackDispenseHandler;
    
    private String selectedSnack;
    private double insertedMoney;
    
    public VendingMachine() {
        idleState = new IdleState();
        hasSelectionState = new HasSelectionState();
        hasMoneyState = new HasMoneyState();
        dispensingState = new DispensingState();
        
        currentState = idleState;
        
        snacks = new HashMap<>();
        
        selectedSnack = null;
        insertedMoney = 0.0;
    }
    
    public void addSnack(Snack snack) {
        snacks.put(snack.getName(), snack);
    }
    
    public Snack getSnack(String name) {
        return snacks.get(name);
    }
    
    public void setupSnackDispenseChain(SnackDispenseHandler handler) {
        this.snackDispenseHandler = handler;
    }
    
    public void selectSnack(String snackName) {
        System.out.println("\n--- User Action: Select Snack ---");
        currentState.selectSnack(this, snackName);
        System.out.println("Current State: " + currentState.getStateName());
    }
    
    public void insertMoney(double amount) {
        System.out.println("\n--- User Action: Insert Money ---");
        currentState.insertMoney(this, amount);
    }
    
    public void dispenseSnack() {
        System.out.println("\n--- System Action: Dispense Snack ---");
        currentState.dispenseSnack(this);
    }
    
    public void returnMoney() {
        System.out.println("\n--- System Action: Return Money ---");
        currentState.returnMoney(this);
    }
    

    public void reset() {
        selectedSnack = null;
        insertedMoney = 0.0;
        setState(idleState);
        System.out.println("Current State: " + currentState.getStateName());
    }
    
    public void displayInventory() {
        System.out.println("\n========== VENDING MACHINE INVENTORY ==========");
        for (Snack snack : snacks.values()) {
            System.out.println(snack);
        }
        System.out.println("===============================================\n");
    }
    
    
    public void setState(StateOfVendingMachine state) {
        this.currentState = state;
    }
    
    public StateOfVendingMachine getIdleState() {
        return idleState;
    }
    
    public StateOfVendingMachine getHasSelectionState() {
        return hasSelectionState;
    }
    
    public StateOfVendingMachine getHasMoneyState() {
        return hasMoneyState;
    }
    
    public StateOfVendingMachine getDispensingState() {
        return dispensingState;
    }
    
    public String getSelectedSnack() {
        return selectedSnack;
    }
    
    public void setSelectedSnack(String selectedSnack) {
        this.selectedSnack = selectedSnack;
    }
    
    public double getInsertedMoney() {
        return insertedMoney;
    }
    
    public void setInsertedMoney(double insertedMoney) {
        this.insertedMoney = insertedMoney;
    }
    
    public SnackDispenseHandler getSnackDispenseHandler() {
        return snackDispenseHandler;
    }
}

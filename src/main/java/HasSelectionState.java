public class HasSelectionState implements StateOfVendingMachine {
    
    @Override
    public void selectSnack(VendingMachine machine, String snackName) {
        System.out.println("Snack already selected. Please insert money or cancel.");
    }
    
    @Override
    public void insertMoney(VendingMachine machine, double amount) {
        System.out.println("Money inserted: $" + String.format("%.2f", amount));
        machine.setInsertedMoney(amount);
        machine.setState(machine.getHasMoneyState());
        
        machine.dispenseSnack();
    }
    
    @Override
    public void dispenseSnack(VendingMachine machine) {
        System.out.println("Please insert money first.");
    }
    
    @Override
    public void returnMoney(VendingMachine machine) {
        System.out.println("No money inserted yet. Canceling selection.");
        machine.setSelectedSnack(null);
        machine.setState(machine.getIdleState());
    }
    
    @Override
    public String getStateName() {
        return "HasSelection";
    }
}

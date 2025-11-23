public class IdleState implements StateOfVendingMachine {
    
    @Override
    public void selectSnack(VendingMachine machine, String snackName) {
        System.out.println("Snack '" + snackName + "' selected.");
        machine.setSelectedSnack(snackName);
        machine.setState(machine.getHasSelectionState());
    }
    
    @Override
    public void insertMoney(VendingMachine machine, double amount) {
        System.out.println("Please select a snack first.");
        machine.setInsertedMoney(0); // Reset money
    }
    
    @Override
    public void dispenseSnack(VendingMachine machine) {
        System.out.println("Please select a snack first.");
    }
    
    @Override
    public void returnMoney(VendingMachine machine) {
        System.out.println("No money to return.");
    }
    
    @Override
    public String getStateName() {
        return "Idle";
    }
}

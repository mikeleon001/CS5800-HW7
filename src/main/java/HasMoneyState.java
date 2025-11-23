public class HasMoneyState implements StateOfVendingMachine {
    
    @Override
    public void selectSnack(VendingMachine machine, String snackName) {
        System.out.println("Transaction in progress. Please wait.");
    }
    
    @Override
    public void insertMoney(VendingMachine machine, double amount) {
        System.out.println("Money already inserted. Processing transaction.");
    }
    
    @Override
    public void dispenseSnack(VendingMachine machine) {
        String selectedSnack = machine.getSelectedSnack();
        double insertedMoney = machine.getInsertedMoney();
        
        // Use Chain of Responsibility to find and dispense the snack
        boolean dispensed = machine.getSnackDispenseHandler().handleRequest(selectedSnack, insertedMoney);
        
        if (dispensed) {
            System.out.println("Enjoy your " + selectedSnack + "!");
            machine.setState(machine.getDispensingState());
            
            // Return to idle after dispensing
            machine.reset();
        } else {
            // Either not enough money or snack not available
            System.out.println("Dispensing failed. Returning money: $" + String.format("%.2f", insertedMoney));
            machine.returnMoney();
        }
    }
    
    @Override
    public void returnMoney(VendingMachine machine) {
        double amount = machine.getInsertedMoney();
        System.out.println("Returning money: $" + String.format("%.2f", amount));
        machine.reset();
    }
    
    @Override
    public String getStateName() {
        return "HasMoney";
    }
}

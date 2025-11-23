public class DispensingState implements StateOfVendingMachine {
    
    @Override
    public void selectSnack(VendingMachine machine, String snackName) {
        System.out.println("Please wait, dispensing in progress.");
    }
    
    @Override
    public void insertMoney(VendingMachine machine, double amount) {
        System.out.println("Please wait, dispensing in progress.");
    }
    
    @Override
    public void dispenseSnack(VendingMachine machine) {
        System.out.println("Already dispensing.");
    }
    
    @Override
    public void returnMoney(VendingMachine machine) {
        System.out.println("Cannot return money during dispensing.");
    }
    
    @Override
    public String getStateName() {
        return "Dispensing";
    }
}

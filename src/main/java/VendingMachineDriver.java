public class VendingMachineDriver {
    
    public static void main(String[] args) {
        VendingMachine vendingMachine = new VendingMachine();
        
        Snack coke = new Snack("Coke", 1.50, 5);
        Snack pepsi = new Snack("Pepsi", 1.50, 5);
        Snack cheetos = new Snack("Cheetos", 2.00, 5);
        Snack doritos = new Snack("Doritos", 2.00, 5);
        Snack kitkat = new Snack("KitKat", 1.75, 5);
        Snack snickers = new Snack("Snickers", 1.75, 2); // Only 2 in stock - will run out!
        
        vendingMachine.addSnack(coke);
        vendingMachine.addSnack(pepsi);
        vendingMachine.addSnack(cheetos);
        vendingMachine.addSnack(doritos);
        vendingMachine.addSnack(kitkat);
        vendingMachine.addSnack(snickers);
        
        CokeHandler cokeHandler = new CokeHandler(coke);
        PepsiHandler pepsiHandler = new PepsiHandler(pepsi);
        CheetosHandler cheetosHandler = new CheetosHandler(cheetos);
        DoritosHandler doritosHandler = new DoritosHandler(doritos);
        KitKatHandler kitkatHandler = new KitKatHandler(kitkat);
        SnickersHandler snickersHandler = new SnickersHandler(snickers);
        
        cokeHandler.setNextHandler(pepsiHandler);
        pepsiHandler.setNextHandler(cheetosHandler);
        cheetosHandler.setNextHandler(doritosHandler);
        doritosHandler.setNextHandler(kitkatHandler);
        kitkatHandler.setNextHandler(snickersHandler);
        
        vendingMachine.setupSnackDispenseChain(cokeHandler);
        
        vendingMachine.displayInventory();
        
        System.out.println("==========================================");
        System.out.println("    VENDING MACHINE TEST    ");
        System.out.println("==========================================\n");
        
        System.out.println("***** TEST CASE 1: Successful Purchase (Coke) *****");
        vendingMachine.selectSnack("Coke");
        vendingMachine.insertMoney(1.50);
        
        System.out.println("\n***** TEST CASE 2: Purchase with Change (Doritos) *****");
        vendingMachine.selectSnack("Doritos");
        vendingMachine.insertMoney(3.00);
        
        System.out.println("\n***** TEST CASE 3: Insufficient Funds (KitKat) *****");
        vendingMachine.selectSnack("KitKat");
        vendingMachine.insertMoney(1.00);
        
        System.out.println("\n***** TEST CASE 4: First Snickers Purchase *****");
        vendingMachine.selectSnack("Snickers");
        vendingMachine.insertMoney(2.00);
        
        System.out.println("\n***** TEST CASE 5: Second Snickers Purchase *****");
        vendingMachine.selectSnack("Snickers");
        vendingMachine.insertMoney(1.75);
        
        System.out.println("\n***** TEST CASE 6: Snickers Out of Stock *****");
        vendingMachine.selectSnack("Snickers");
        vendingMachine.insertMoney(2.00);

        System.out.println("\n***** TEST CASE 7: Invalid Snack Selection *****");
        vendingMachine.selectSnack("M&Ms");
        vendingMachine.insertMoney(2.00);
        
        System.out.println("\n***** TEST CASE 8: Purchase Cheetos After Failure *****");
        vendingMachine.selectSnack("Cheetos");
        vendingMachine.insertMoney(2.00);
        
        System.out.println("\n");
        vendingMachine.displayInventory();
        
        System.out.println("==========================================");
        System.out.println("       ALL TEST CASES COMPLETED");
        System.out.println("==========================================");
    }
}

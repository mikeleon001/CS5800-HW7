import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class VendingMachineTest {

    private VendingMachine machine;
    private Snack coke;
    private Snack pepsi;
    private Snack cheetos;
    private Snack doritos;
    private Snack kitkat;
    private Snack snickers;

    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;

    @BeforeEach
    public void setUp() {
        machine = new VendingMachine();

        coke = new Snack("Coke", 1.50, 5);
        pepsi = new Snack("Pepsi", 1.50, 5);
        cheetos = new Snack("Cheetos", 2.00, 5);
        doritos = new Snack("Doritos", 2.00, 5);
        kitkat = new Snack("KitKat", 1.75, 5);
        snickers = new Snack("Snickers", 1.75, 2);

        machine.addSnack(coke);
        machine.addSnack(pepsi);
        machine.addSnack(cheetos);
        machine.addSnack(doritos);
        machine.addSnack(kitkat);
        machine.addSnack(snickers);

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

        machine.setupSnackDispenseChain(cokeHandler);

        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
    }

    @Test
    public void testInitialState() {
        assertNull(machine.getSelectedSnack());
        assertEquals(0.0, machine.getInsertedMoney(), 0.001);
        assertNotNull(machine.getIdleState());
        assertNotNull(machine.getHasSelectionState());
        assertNotNull(machine.getHasMoneyState());
        assertNotNull(machine.getDispensingState());
    }

    @Test
    public void testAddSnack() {
        VendingMachine newMachine = new VendingMachine();
        Snack testSnack = new Snack("Test", 1.00, 1);
        newMachine.addSnack(testSnack);

        assertEquals(testSnack, newMachine.getSnack("Test"));
    }

    @Test
    public void testGetSnack() {
        assertEquals(coke, machine.getSnack("Coke"));
        assertEquals(pepsi, machine.getSnack("Pepsi"));
        assertNull(machine.getSnack("NonExistent"));
    }

    @Test
    public void testSelectSnack() {
        machine.selectSnack("Coke");
        assertEquals("Coke", machine.getSelectedSnack());
    }

    @Test
    public void testInsertMoneyAfterSelection() {
        machine.selectSnack("Coke");
        machine.insertMoney(1.50);
        assertEquals(4, coke.getQuantity()); // Coke was dispensed
    }

    @Test
    public void testSuccessfulPurchaseWithExactMoney() {
        int initialQty = coke.getQuantity();

        machine.selectSnack("Coke");
        machine.insertMoney(1.50);

        assertEquals(initialQty - 1, coke.getQuantity());
        assertNull(machine.getSelectedSnack());
        assertEquals(0.0, machine.getInsertedMoney(), 0.001);
    }

    @Test
    public void testSuccessfulPurchaseWithChange() {
        int initialQty = doritos.getQuantity();

        machine.selectSnack("Doritos");
        machine.insertMoney(3.00);

        assertEquals(initialQty - 1, doritos.getQuantity());

        String output = outputStream.toString();
        assertTrue(output.contains("change") && output.contains("1.00"));
    }

    @Test
    public void testInsufficientFundsPurchase() {
        int initialQty = kitkat.getQuantity();

        machine.selectSnack("KitKat");
        machine.insertMoney(1.00);

        assertEquals(initialQty, kitkat.getQuantity());

        String output = outputStream.toString();
        assertTrue(output.contains("Insufficient") || output.contains("Returning money"));
    }

    @Test
    public void testOutOfStockPurchase() {
        snickers.decrementQuantity();
        snickers.decrementQuantity();

        machine.selectSnack("Snickers");
        machine.insertMoney(2.00);

        String output = outputStream.toString();
        assertTrue(output.contains("out of stock"));
    }

    @Test
    public void testInvalidSnackSelection() {
        machine.selectSnack("M&Ms");
        machine.insertMoney(2.00);

        String output = outputStream.toString();
        assertTrue(output.contains("not found"));
    }

    @Test
    public void testReturnMoney() {
        machine.selectSnack("Coke");
        machine.returnMoney();

        assertNull(machine.getSelectedSnack());
        assertEquals(0.0, machine.getInsertedMoney(), 0.001);
    }

    @Test
    public void testReset() {
        machine.selectSnack("Coke");
        machine.setInsertedMoney(5.00);

        machine.reset();

        assertNull(machine.getSelectedSnack());
        assertEquals(0.0, machine.getInsertedMoney(), 0.001);
    }

    @Test
    public void testMultiplePurchases() {
        machine.selectSnack("Coke");
        machine.insertMoney(1.50);
        assertEquals(4, coke.getQuantity());

        outputStream.reset();
        machine.selectSnack("Pepsi");
        machine.insertMoney(1.50);
        assertEquals(4, pepsi.getQuantity());

        outputStream.reset();
        machine.selectSnack("Cheetos");
        machine.insertMoney(2.00);
        assertEquals(4, cheetos.getQuantity());
    }

    @Test
    public void testSnickersDepletionSequence() {
        machine.selectSnack("Snickers");
        machine.insertMoney(2.00);
        assertEquals(1, snickers.getQuantity());

        outputStream.reset();
        machine.selectSnack("Snickers");
        machine.insertMoney(1.75);
        assertEquals(0, snickers.getQuantity());

        outputStream.reset();
        machine.selectSnack("Snickers");
        machine.insertMoney(2.00);
        assertEquals(0, snickers.getQuantity());

        String output = outputStream.toString();
        assertTrue(output.contains("out of stock"));
    }

    @Test
    public void testStateSetters() {
        machine.setState(machine.getHasSelectionState());
        assertNotNull(machine.getHasSelectionState());
    }

    @Test
    public void testSetSelectedSnack() {
        machine.setSelectedSnack("TestSnack");
        assertEquals("TestSnack", machine.getSelectedSnack());
    }

    @Test
    public void testSetInsertedMoney() {
        machine.setInsertedMoney(5.00);
        assertEquals(5.00, machine.getInsertedMoney(), 0.001);
    }

    @Test
    public void testGetSnackDispenseHandler() {
        assertNotNull(machine.getSnackDispenseHandler());
    }

    @Test
    public void testCompleteTransactionFlow() {
        int initialQty = coke.getQuantity();

        machine.selectSnack("Coke");
        assertEquals("Coke", machine.getSelectedSnack());

        machine.insertMoney(2.00);

        String output = outputStream.toString();
        assertTrue(output.contains("Enjoy") || output.contains("Dispensing"));
        assertEquals(initialQty - 1, coke.getQuantity());
        assertEquals(0.0, machine.getInsertedMoney(), 0.001); // Should be reset after dispense
    }

    @Test
    public void testCancelBeforePayment() {
        machine.selectSnack("Coke");
        assertEquals("Coke", machine.getSelectedSnack());

        machine.returnMoney();

        assertNull(machine.getSelectedSnack());
        assertEquals(5, coke.getQuantity()); // Should not change
    }

    @Test
    public void testAllSixSnacksAvailable() {
        assertNotNull(machine.getSnack("Coke"));
        assertNotNull(machine.getSnack("Pepsi"));
        assertNotNull(machine.getSnack("Cheetos"));
        assertNotNull(machine.getSnack("Doritos"));
        assertNotNull(machine.getSnack("KitKat"));
        assertNotNull(machine.getSnack("Snickers"));
    }

    @Test
    public void testPurchaseEachSnackType() {
        machine.selectSnack("Coke");
        machine.insertMoney(1.50);
        assertEquals(4, coke.getQuantity());

        machine.selectSnack("Pepsi");
        machine.insertMoney(1.50);
        assertEquals(4, pepsi.getQuantity());

        machine.selectSnack("Cheetos");
        machine.insertMoney(2.00);
        assertEquals(4, cheetos.getQuantity());

        machine.selectSnack("Doritos");
        machine.insertMoney(2.00);
        assertEquals(4, doritos.getQuantity());

        machine.selectSnack("KitKat");
        machine.insertMoney(1.75);
        assertEquals(4, kitkat.getQuantity());

        machine.selectSnack("Snickers");
        machine.insertMoney(1.75);
        assertEquals(1, snickers.getQuantity());
    }

    @Test
    public void testRecoveryAfterFailedTransaction() {
        machine.selectSnack("KitKat");
        machine.insertMoney(1.00);

        outputStream.reset();
        machine.selectSnack("Coke");
        machine.insertMoney(1.50);

        assertEquals(4, coke.getQuantity());
    }
}
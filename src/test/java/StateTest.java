import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class StateTest {
    
    private VendingMachine machine;
    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;
    
    @BeforeEach
    public void setUp() {
        machine = new VendingMachine();

        machine.addSnack(new Snack("Coke", 1.50, 5));
        machine.addSnack(new Snack("Pepsi", 1.50, 5));

        CokeHandler cokeHandler = new CokeHandler(machine.getSnack("Coke"));
        PepsiHandler pepsiHandler = new PepsiHandler(machine.getSnack("Pepsi"));
        cokeHandler.setNextHandler(pepsiHandler);
        machine.setupSnackDispenseChain(cokeHandler);

        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
    }
    
    @Test
    public void testIdleStateGetName() {
        IdleState state = new IdleState();
        assertEquals("Idle", state.getStateName());
    }
    
    @Test
    public void testHasSelectionStateGetName() {
        HasSelectionState state = new HasSelectionState();
        assertEquals("HasSelection", state.getStateName());
    }
    
    @Test
    public void testHasMoneyStateGetName() {
        HasMoneyState state = new HasMoneyState();
        assertEquals("HasMoney", state.getStateName());
    }
    
    @Test
    public void testDispensingStateGetName() {
        DispensingState state = new DispensingState();
        assertEquals("Dispensing", state.getStateName());
    }
    
    @Test
    public void testIdleStateSelectSnackTransition() {
        // Machine starts in Idle
        machine.selectSnack("Coke");

        String output = outputStream.toString();
        assertTrue(output.contains("HasSelection"));
    }
    
    @Test
    public void testIdleStateInsertMoneyRejected() {
        IdleState state = new IdleState();
        state.insertMoney(machine, 1.50);
        
        String output = outputStream.toString();
        assertTrue(output.contains("Please select a snack first"));
    }
    
    @Test
    public void testIdleStateDispenseSnackRejected() {
        IdleState state = new IdleState();
        state.dispenseSnack(machine);
        
        String output = outputStream.toString();
        assertTrue(output.contains("Please select a snack first"));
    }
    
    @Test
    public void testHasSelectionStateInsertMoneyTransition() {
        machine.selectSnack("Coke");
        outputStream.reset(); // Clear previous output
        
        machine.insertMoney(1.50);
        
        String output = outputStream.toString();
        assertTrue(output.contains("Money inserted"));
    }
    
    @Test
    public void testHasSelectionStateReturnMoneyTransition() {
        machine.selectSnack("Coke");
        outputStream.reset();
        
        machine.returnMoney();
        
        String output = outputStream.toString();
        assertTrue(output.contains("Canceling selection") || output.contains("No money"));
    }
    
    @Test
    public void testHasSelectionStateSelectSnackRejected() {
        machine.selectSnack("Coke");
        outputStream.reset();
        
        HasSelectionState state = new HasSelectionState();
        state.selectSnack(machine, "Pepsi");
        
        String output = outputStream.toString();
        assertTrue(output.contains("already selected") || output.contains("insert money"));
    }
    
    @Test
    public void testHasMoneyStateDispenseSuccess() {
        machine.selectSnack("Coke");
        outputStream.reset();
        
        machine.insertMoney(1.50);
        
        String output = outputStream.toString();
        assertTrue(output.contains("Dispensing") || output.contains("Enjoy"));
    }
    
    @Test
    public void testHasMoneyStateDispenseFailInsufficientFunds() {
        VendingMachine testMachine = new VendingMachine();
        Snack expensiveSnack = new Snack("Premium", 5.00, 1);
        testMachine.addSnack(expensiveSnack);
        
        CokeHandler handler = new CokeHandler(expensiveSnack);
        testMachine.setupSnackDispenseChain(handler);
        
        testMachine.selectSnack("Premium");
        outputStream.reset();
        
        testMachine.insertMoney(1.00);
        
        String output = outputStream.toString();
        assertTrue(output.contains("Insufficient") || output.contains("Returning money"));
    }
    
    @Test
    public void testDispensingStateRejectsAllActions() {
        DispensingState state = new DispensingState();
        
        state.selectSnack(machine, "Coke");
        assertTrue(outputStream.toString().contains("wait") || outputStream.toString().contains("dispensing"));
        
        outputStream.reset();
        state.insertMoney(machine, 1.50);
        assertTrue(outputStream.toString().contains("wait") || outputStream.toString().contains("dispensing"));
        
        outputStream.reset();
        state.dispenseSnack(machine);
        assertTrue(outputStream.toString().contains("Already") || outputStream.toString().contains("dispensing"));
        
        outputStream.reset();
        state.returnMoney(machine);
        assertTrue(outputStream.toString().contains("Cannot") || outputStream.toString().contains("dispensing"));
    }
    
    @Test
    public void testStateTransitionSequence() {
        machine.selectSnack("Coke");
        assertNotNull(machine.getSelectedSnack());

        outputStream.reset();
        machine.insertMoney(1.50);

        String output = outputStream.toString();
        assertTrue(output.contains("Enjoy") || output.contains("Dispensing"));
    }
    
    @Test
    public void testReturnMoneyFromHasSelection() {
        machine.selectSnack("Coke");
        machine.returnMoney();

        assertNull(machine.getSelectedSnack());
        assertEquals(0.0, machine.getInsertedMoney(), 0.001);
    }
}

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class SnackDispenseHandlerTest {

    private Snack coke;
    private Snack pepsi;
    private Snack cheetos;
    private Snack doritos;
    private Snack kitkat;
    private Snack snickers;

    private CokeHandler cokeHandler;
    private PepsiHandler pepsiHandler;
    private CheetosHandler cheetosHandler;
    private DoritosHandler doritosHandler;
    private KitKatHandler kitkatHandler;
    private SnickersHandler snickersHandler;

    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;

    @BeforeEach
    public void setUp() {
        coke = new Snack("Coke", 1.50, 5);
        pepsi = new Snack("Pepsi", 1.50, 5);
        cheetos = new Snack("Cheetos", 2.00, 5);
        doritos = new Snack("Doritos", 2.00, 5);
        kitkat = new Snack("KitKat", 1.75, 5);
        snickers = new Snack("Snickers", 1.75, 2);

        cokeHandler = new CokeHandler(coke);
        pepsiHandler = new PepsiHandler(pepsi);
        cheetosHandler = new CheetosHandler(cheetos);
        doritosHandler = new DoritosHandler(doritos);
        kitkatHandler = new KitKatHandler(kitkat);
        snickersHandler = new SnickersHandler(snickers);

        cokeHandler.setNextHandler(pepsiHandler);
        pepsiHandler.setNextHandler(cheetosHandler);
        cheetosHandler.setNextHandler(doritosHandler);
        doritosHandler.setNextHandler(kitkatHandler);
        kitkatHandler.setNextHandler(snickersHandler);

        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
    }

    @Test
    public void testHandleRequestFirstInChain() {
        boolean result = cokeHandler.handleRequest("Coke", 1.50);
        assertTrue(result);
        assertEquals(4, coke.getQuantity()); // Should decrement
    }

    @Test
    public void testHandleRequestMiddleOfChain() {
        boolean result = cokeHandler.handleRequest("Cheetos", 2.00);
        assertTrue(result);
        assertEquals(4, cheetos.getQuantity());
    }

    @Test
    public void testHandleRequestLastInChain() {
        boolean result = cokeHandler.handleRequest("Snickers", 2.00);
        assertTrue(result);
        assertEquals(1, snickers.getQuantity());
    }

    @Test
    public void testHandleRequestNotFound() {
        boolean result = cokeHandler.handleRequest("M&Ms", 2.00);
        assertFalse(result);

        String output = outputStream.toString();
        assertTrue(output.contains("not found"));
    }

    @Test
    public void testHandleRequestInsufficientFunds() {
        boolean result = cokeHandler.handleRequest("Coke", 1.00);
        assertFalse(result);
        assertEquals(5, coke.getQuantity());

        String output = outputStream.toString();
        assertTrue(output.contains("Insufficient"));
    }

    @Test
    public void testHandleRequestOutOfStock() {
        snickers.decrementQuantity();
        snickers.decrementQuantity();

        boolean result = cokeHandler.handleRequest("Snickers", 2.00);
        assertFalse(result);

        String output = outputStream.toString();
        assertTrue(output.contains("out of stock"));
    }

    @Test
    public void testHandleRequestWithExactMoney() {
        boolean result = cokeHandler.handleRequest("Pepsi", 1.50);
        assertTrue(result);

        String output = outputStream.toString();
        assertFalse(output.contains("change"));
    }

    @Test
    public void testHandleRequestWithChange() {
        boolean result = cokeHandler.handleRequest("Doritos", 3.00);
        assertTrue(result);

        String output = outputStream.toString();
        assertTrue(output.contains("change"));
        assertTrue(output.contains("1.00"));
    }

    @Test
    public void testMultipleRequestsSameSnack() {
        assertTrue(cokeHandler.handleRequest("Coke", 1.50));
        assertEquals(4, coke.getQuantity());

        outputStream.reset();
        assertTrue(cokeHandler.handleRequest("Coke", 1.50));
        assertEquals(3, coke.getQuantity());

        outputStream.reset();
        assertTrue(cokeHandler.handleRequest("Coke", 1.50));
        assertEquals(2, coke.getQuantity());
    }

    @Test
    public void testMultipleRequestsDifferentSnacks() {
        assertTrue(cokeHandler.handleRequest("Coke", 1.50));
        assertEquals(4, coke.getQuantity());

        outputStream.reset();
        assertTrue(cokeHandler.handleRequest("Pepsi", 1.50));
        assertEquals(4, pepsi.getQuantity());

        outputStream.reset();
        assertTrue(cokeHandler.handleRequest("KitKat", 2.00));
        assertEquals(4, kitkat.getQuantity());
    }

    @Test
    public void testChainTraversalOrder() {
        cokeHandler.handleRequest("Snickers", 2.00);

        assertEquals(5, coke.getQuantity());
        assertEquals(5, pepsi.getQuantity());
        assertEquals(5, cheetos.getQuantity());
        assertEquals(5, doritos.getQuantity());
        assertEquals(5, kitkat.getQuantity());
        assertEquals(1, snickers.getQuantity());
    }

    @Test
    public void testSnickersDepletionScenario() {
        assertTrue(cokeHandler.handleRequest("Snickers", 2.00));
        assertEquals(1, snickers.getQuantity());

        outputStream.reset();
        assertTrue(cokeHandler.handleRequest("Snickers", 1.75));
        assertEquals(0, snickers.getQuantity());

        outputStream.reset();
        assertFalse(cokeHandler.handleRequest("Snickers", 2.00));
        assertEquals(0, snickers.getQuantity());

        String output = outputStream.toString();
        assertTrue(output.contains("out of stock"));
    }

    @Test
    public void testCaseInsensitiveSnackName() {
        boolean result = cokeHandler.handleRequest("coke", 1.50);
        assertTrue(result);
        assertEquals(4, coke.getQuantity());
    }

    @Test
    public void testHandlerWithNullNextHandler() {
        SnackDispenseHandler singleHandler = new CokeHandler(coke);

        assertTrue(singleHandler.handleRequest("Coke", 1.50));

        outputStream.reset();
        assertFalse(singleHandler.handleRequest("Pepsi", 1.50));
    }

    @Test
    public void testSetNextHandler() {
        SnackDispenseHandler handler1 = new CokeHandler(coke);
        SnackDispenseHandler handler2 = new PepsiHandler(pepsi);

        handler1.setNextHandler(handler2);

        assertTrue(handler1.handleRequest("Coke", 1.50));
        outputStream.reset();
        assertTrue(handler1.handleRequest("Pepsi", 1.50));
    }

    @Test
    public void testPriceValidationBoundary() {
        assertTrue(cokeHandler.handleRequest("Coke", 1.50));

        outputStream.reset();
        assertFalse(cokeHandler.handleRequest("Coke", 1.49));

        outputStream.reset();
        assertTrue(cokeHandler.handleRequest("Coke", 1.51));
    }
}
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class SnackTest {
    
    private Snack snack;
    
    @BeforeEach
    public void setUp() {
        snack = new Snack("Coke", 1.50, 5);
    }
    
    @Test
    public void testConstructor() {
        assertEquals("Coke", snack.getName());
        assertEquals(1.50, snack.getPrice(), 0.001);
        assertEquals(5, snack.getQuantity());
    }
    
    @Test
    public void testGetName() {
        assertEquals("Coke", snack.getName());
    }
    
    @Test
    public void testGetPrice() {
        assertEquals(1.50, snack.getPrice(), 0.001);
    }
    
    @Test
    public void testGetQuantity() {
        assertEquals(5, snack.getQuantity());
    }
    
    @Test
    public void testIsAvailableWhenInStock() {
        assertTrue(snack.isAvailable());
    }
    
    @Test
    public void testIsAvailableWhenOutOfStock() {
        Snack emptySnack = new Snack("Pepsi", 1.50, 0);
        assertFalse(emptySnack.isAvailable());
    }
    
    @Test
    public void testDecrementQuantity() {
        snack.decrementQuantity();
        assertEquals(4, snack.getQuantity());
    }
    
    @Test
    public void testDecrementQuantityMultipleTimes() {
        snack.decrementQuantity();
        snack.decrementQuantity();
        snack.decrementQuantity();
        assertEquals(2, snack.getQuantity());
    }
    
    @Test
    public void testDecrementQuantityToZero() {
        for (int i = 0; i < 5; i++) {
            snack.decrementQuantity();
        }
        assertEquals(0, snack.getQuantity());
        assertFalse(snack.isAvailable());
    }
    
    @Test
    public void testDecrementQuantityWhenAlreadyZero() {
        Snack emptySnack = new Snack("Pepsi", 1.50, 0);
        emptySnack.decrementQuantity();
        assertEquals(0, emptySnack.getQuantity());
    }
    
    @Test
    public void testToString() {
        String expected = "Coke ($1.50) - Qty: 5";
        assertEquals(expected, snack.toString());
    }
    
    @Test
    public void testToStringAfterDecrement() {
        snack.decrementQuantity();
        String expected = "Coke ($1.50) - Qty: 4";
        assertEquals(expected, snack.toString());
    }
    
    @Test
    public void testDifferentPriceFormats() {
        Snack snack1 = new Snack("Chips", 2.00, 3);
        assertTrue(snack1.toString().contains("$2.00"));
        
        Snack snack2 = new Snack("Candy", 1.75, 3);
        assertTrue(snack2.toString().contains("$1.75"));
    }
    
    @Test
    public void testZeroQuantityInitialization() {
        Snack zeroSnack = new Snack("TestSnack", 3.00, 0);
        assertEquals(0, zeroSnack.getQuantity());
        assertFalse(zeroSnack.isAvailable());
    }
}

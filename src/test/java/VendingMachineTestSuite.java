import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
    SnackTest.class,
    StateTest.class,
    SnackDispenseHandlerTest.class,
    VendingMachineTest.class
})
public class VendingMachineTestSuite {
}

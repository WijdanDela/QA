package main.test;

import main.java.ProductStock;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductStockTest {

    ProductStock stock;

    @BeforeAll
    static void initAll() {
        System.out.println("Starting ProductStock Test Suite…");
    }

    @BeforeEach
    void init() {
        stock = new ProductStock("P100", "WH-1", 50, 10, 100);
    }

    @AfterEach
    void done() {
        System.out.println("✔ Test Completed");
    }

    @AfterAll
    static void finalMessage() {
        System.out.println(" ALL TESTS DONE!");
    }

    // -------------------------------------------------------
    // 1. Constructor Tests
    // -------------------------------------------------------

    @Test
    @Order(1)
    @DisplayName("Valid constructor should create valid object")
    @Tag("sanity")
    void testValidConstructor() {
        assertAll(
                () -> assertEquals("P100", stock.getProductId()),
                () -> assertEquals("WH-1", stock.getLocation()),
                () -> assertEquals(50, stock.getOnHand()),
                () -> assertEquals(0, stock.getReserved())
        );
    }

    @Test
    @Order(2)
    @DisplayName("Invalid constructor should throw exception")
    @Tag("regression")
    void testInvalidConstructor() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("", "", -1, -5, 0));
    }

    // -------------------------------------------------------
    // 2. addStock Tests
    // -------------------------------------------------------

    @Test
    @Order(3)
    @DisplayName("Add stock normally increases onHand")
    void testAddStockNormal() {
        stock.addStock(10);
        assertEquals(60, stock.getOnHand());
    }

    @Test
    @Order(4)
    @DisplayName("Add stock beyond max capacity should fail")
    void testAddStockBeyondCapacity() {
        assertThrows(IllegalStateException.class, () -> stock.addStock(1000));
    }

    @Test
    @Order(4)
    @DisplayName("Add stock with zero should fail")
    void testAddStockZero() {
        assertThrows(IllegalArgumentException.class, () -> stock.addStock(0));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 20})
    @Order(5)
    @DisplayName("Param Test: addStock with various values")
    void testAddStockParam(int amount) {
        stock.addStock(amount);
        assertTrue(stock.getOnHand() >= 50);
    }

    // -------------------------------------------------------
    // 3. Reservation Tests (Nested)
    // -------------------------------------------------------

    @Nested
    @DisplayName("Reservation and Release Tests")
    class ReservationTests {

        @Test
        @DisplayName("Reserve valid amount reduces available")
        void testReserveValid() {
            stock.reserve(10);
            assertEquals(10, stock.getReserved());
            assertEquals(40, stock.getAvailable());
        }

        @Test
        @DisplayName("Reserve zero should fail")
        void testReserveZero() {
            assertThrows(IllegalArgumentException.class, () -> stock.reserve(0));
        }

        @Test
        @DisplayName("Reserve more than available should fail")
        void testReserveTooMuch() {
            assertThrows(IllegalStateException.class,
                    () -> stock.reserve(1000));
        }

        @Test
        @DisplayName("Release reservation normally")
        void testReleaseValid() {
            stock.reserve(20);
            stock.releaseReservation(10);
            assertEquals(10, stock.getReserved());
        }

        @Test
        @DisplayName("Release negative should fail")
        void testReleaseNegative() {
            assertThrows(IllegalArgumentException.class,
                    () -> stock.releaseReservation(-5));
        }

        @Test
        @DisplayName("Release more than reserved should fail")
        void testReleaseTooMuch() {
            assertThrows(IllegalStateException.class,
                    () -> stock.releaseReservation(999));
        }
    }

    // -------------------------------------------------------
    // 4. shipReserved
    // -------------------------------------------------------

    @Test
    @Order(6)
    @DisplayName("Ship reserved should reduce both onHand and reserved")
    void testShipReserved() {
        stock.reserve(10);
        stock.shipReserved(10);
        assertEquals(40, stock.getOnHand());
        assertEquals(0, stock.getReserved());
    }

    @Test
    @Order(6)
    @DisplayName("Ship more than reserved should fail")
    void testShipReservedTooMuch() {
        stock.reserve(5);
        assertThrows(IllegalStateException.class, () -> stock.shipReserved(10));
    }

    // -------------------------------------------------------
    // 5. removeDamaged
    // -------------------------------------------------------

    @Test
    @Order(7)
    @DisplayName("Remove damaged reduces onHand")
    void testRemoveDamaged() {
        stock.removeDamaged(5);
        assertEquals(45, stock.getOnHand());
    }

    @Test
    @Order(7)
    @DisplayName("Remove zero damaged should fail")
    void testRemoveDamagedZero() {
        assertThrows(IllegalArgumentException.class,
                () -> stock.removeDamaged(0));
    }

    @Test
    @Order(8)
    @DisplayName("Remove damaged more than onHand should fail")
    void testRemoveDamagedFail() {
        assertThrows(IllegalStateException.class,
                () -> stock.removeDamaged(999));
    }

    // -------------------------------------------------------
    // 6. Reorder logic
    // -------------------------------------------------------

    @Test
    @Order(9)
    @DisplayName("ReorderNeeded should return true when available < threshold")
    void testReorderNeeded() {
        stock.reserve(45);
        assertTrue(stock.isReorderNeeded());
    }

    @Test
    @Order(9)
    @DisplayName("ReorderNeeded should return false when above threshold")
    void testReorderNotNeeded() {
        assertFalse(stock.isReorderNeeded());
    }

    // -------------------------------------------------------
    // 7. Update operations
    // -------------------------------------------------------

    @Test
    @Order(10)
    @DisplayName("Update reorder threshold")
    void testUpdateThreshold() {
        stock.updateReorderThreshold(5);
        assertEquals(5, stock.getReorderThreshold());
    }

    @Test
    @Order(10)
    @DisplayName("Update threshold with invalid value should fail")
    void testUpdateThresholdInvalid() {
        assertThrows(IllegalArgumentException.class, () -> stock.updateReorderThreshold(-3));
    }

    @Test
    @Order(11)
    @DisplayName("Update maxCapacity")
    void testUpdateMaxCapacity() {
        stock.updateMaxCapacity(200);
        assertEquals(200, stock.getMaxCapacity());
    }

    @Test
    @Order(11)
    @DisplayName("Update maxCapacity invalid value should fail")
    void testUpdateMaxCapacityInvalid() {
        assertThrows(IllegalArgumentException.class, () -> stock.updateMaxCapacity(0));
    }

    // -------------------------------------------------------
    // Future Feature
    // -------------------------------------------------------

    @Test
    @Order(12)
    @DisplayName("Change location feature (future)")
    void testChangeLocationFuture() {
        stock.changeLocation("W23");
        assertEquals("W23", stock.getLocation());
    }

    // -------------------------------------------------------
    // Timeout
    // -------------------------------------------------------

    @Test
    @Timeout(1)
    @Order(99)
    @DisplayName("Timeout test should pass fast")
    void testTimeout() throws InterruptedException {
        Thread.sleep(200);
        assertTrue(true);
    }
 // -------------------------------------------------------
 // EXTRA TESTS FOR HIGH COVERAGE (85%+)
 // -------------------------------------------------------

 @Test
 @Order(13)
 @DisplayName("getAvailable should return onHand - reserved")
 void testGetAvailable() {
     stock.reserve(20);
     assertEquals(30, stock.getAvailable());
 }

 @Test
 @Order(14)
 @DisplayName("Reserve all available stock")
 void testReserveAll() {
     stock.reserve(50);
     assertEquals(50, stock.getReserved());
     assertEquals(0, stock.getAvailable());
 }

 @Test
 @Order(15)
 @DisplayName("Ship reserved should fail when zero")
 void testShipReservedZero() {
     assertThrows(IllegalArgumentException.class, () -> stock.shipReserved(0));
 }

 @Test
 @Order(16)
 @DisplayName("Remove damaged negative should fail")
 void testRemoveDamagedNegative() {
     assertThrows(IllegalArgumentException.class, () -> stock.removeDamaged(-1));
 }

 @Test
 @Order(17)
 @DisplayName("Change location to same value should work")
 void testChangeLocationSame() {
     stock.changeLocation("WH-1");
     assertEquals("WH-1", stock.getLocation());
 }

 @Test
 @Order(18)
 @DisplayName("Update maxCapacity smaller than onHand should fail")
 void testUpdateMaxCapacitySmaller() {
     assertThrows(IllegalStateException.class, () -> stock.updateMaxCapacity(10));
 }

 @Test
 @Order(19)
 @DisplayName("Update reorder threshold equal to available should not need reorder")
 void testThresholdEqualToAvailable() {
     stock.updateReorderThreshold(50);
     assertFalse(stock.isReorderNeeded());
 }

 @Test
 @Order(20)
 @DisplayName("Constructor maxCapacity < onHand should fail")
 void testConstructorInvalidCapacity() {
     assertThrows(IllegalArgumentException.class,
             () -> new ProductStock("X1", "A1", 50, 10, 40));
 }

}

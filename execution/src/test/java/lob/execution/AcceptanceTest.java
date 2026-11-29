package lob.execution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lob.execution.entities.Order;

/**
 * End-to-end acceptance test: a real {@link Client}, wired against the real
 * market data, submitting one NASDAQ (USD) order and one TSX (CAD) order.
 *
 * <p>Written without streams or method references so the exact same file
 * works against either {@code Client} implementation (the Spring-based one
 * on the {@code solution} branch, or the plain one on {@code main}).
 */
public class AcceptanceTest {

    private Client client;

    @BeforeEach
    public void startClient() {
        client = new Client();
    }

    @AfterEach
    public void closeClient() {
        client.close();
    }

    @Test
    public void usdOrderOnNasdaqIsSlicedAtItsOwnUsdPrices() {
        List<Order> slices = client.executeOrder(Order.Side.BUY, "AAPL", 100_000, 190.00);

        assertFalse(slices.isEmpty());
        long total = 0;
        for (Order slice : slices) {
            total += slice.getAmount();
        }
        assertEquals(100_000, total);
        // AAPL trades on NASDAQ in USD, so the parent order's USD price is
        // never converted; slices are priced straight from marketdata.csv.
        assertEquals(189.50, slices.get(0).getPrice(), 0.0001);
    }

    @Test
    public void cadOrderOnTsxIsSlicedAtItsOwnCadPrices() {
        List<Order> slices = client.executeOrder(Order.Side.BUY, "FTS", 10_000, 50.00);

        assertFalse(slices.isEmpty());
        long total = 0;
        for (Order slice : slices) {
            total += slice.getAmount();
        }
        assertEquals(10_000, total);
        // FTS trades on the TSX in CAD; slices are priced from marketdata.csv,
        // which is already in CAD, so this is unaffected by the USD->CAD
        // conversion applied to the parent order's own price.
        assertEquals(58.20, slices.get(0).getPrice(), 0.0001);
    }

    @Test
    public void bothOrdersCanBeExecutedInTheSameSessionRegardlessOfVenue() {
        List<Order> usdSlices = client.executeOrder(Order.Side.BUY, "AAPL", 300, 190.00);
        List<Order> cadSlices = client.executeOrder(Order.Side.SELL, "FTS", 200, 50.00);

        for (Order slice : usdSlices) {
            assertTrue(slice.getSide() == Order.Side.BUY);
        }
        for (Order slice : cadSlices) {
            assertTrue(slice.getSide() == Order.Side.SELL);
        }

        long usdTotal = 0;
        for (Order slice : usdSlices) {
            usdTotal += slice.getAmount();
        }
        long cadTotal = 0;
        for (Order slice : cadSlices) {
            cadTotal += slice.getAmount();
        }
        assertEquals(300, usdTotal);
        assertEquals(200, cadTotal);
    }

    @Test
    public void switchingStrategyChangesHowBothOrdersAreSliced() {
        client.switchStrategy("vwap");

        List<Order> usdSlices = client.executeOrder(Order.Side.BUY, "AAPL", 100_000, 190.00);
        List<Order> cadSlices = client.executeOrder(Order.Side.BUY, "FTS", 10_000, 50.00);

        // VWAP weights by volume rather than splitting evenly, so the first
        // (highest-volume) slice should carry more than an even 1/14th or 1/14th share.
        assertTrue(usdSlices.get(0).getAmount() > 100_000 / 14);
        assertTrue(cadSlices.get(0).getAmount() > 10_000 / 14);
    }
}

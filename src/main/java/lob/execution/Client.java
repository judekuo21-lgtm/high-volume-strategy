package lob.execution;

import java.util.List;

import lob.execution.entities.Order;
import lob.execution.executor.ExecutionStrategy;
import lob.execution.executor.OrderExecutor;
import lob.execution.executor.TwapStrategy;
import lob.execution.executor.VwapStrategy;
import lob.execution.market.Market;
import lob.execution.market.MarketData;

/**
 * Entry point for a caller that wants to submit orders to the execution
 * engine: the constructor does the entire set-up (creating the
 * {@link Market} and wiring an {@link OrderExecutor} with the default
 * strategy), so a caller only ever needs to construct one {@code Client}
 * and then call {@link #executeOrder}.
 *
 * <p>Implements {@link AutoCloseable} to mirror the Spring-based solution's
 * {@code Client} (whose {@link #close} shuts down its application context);
 * this version holds no such resource, so {@link #close} is a no-op.
 */
public class Client implements AutoCloseable {

    private static final String TWAP = "twap";
    private static final String VWAP = "vwap";

    private final Market market;
    private final OrderExecutor orderExecutor;

    /**
     * Creates the {@link Market} and an {@link OrderExecutor} wired with the
     * TWAP strategy by default.
     */
    public Client() {
        this.market = new Market();
        this.orderExecutor = new OrderExecutor(new TwapStrategy());
    }

    /**
     * Builds an order from the given details and forwards it to the
     * {@link OrderExecutor}, which slices it against the ticker's market
     * data using the currently selected strategy.
     *
     * @param side   whether this is a buy or a sell
     * @param ticker the security being traded; its market data is looked up
     *               via {@link Market#getMarketData}
     * @param amount the quantity to trade
     * @param price  the order's price, always submitted in USD
     * @return the child orders produced by the execution strategy
     * @throws IllegalArgumentException if {@code ticker} has no market data,
     *         or propagated from the execution strategy
     */
    public List<Order> executeOrder(Order.Side side, String ticker, long amount, double price) {
        List<MarketData> marketData = market.getMarketData(ticker);
        if (marketData.isEmpty()) {
            throw new IllegalArgumentException("No market data for ticker: " + ticker);
        }
        Order order = new Order(side, ticker, amount, price);
        return orderExecutor.executeOrder(order, marketData);
    }

    /**
     * Switches the execution strategy used by subsequent calls to
     * {@link #executeOrder}. The mapping from key to strategy is hardcoded
     * here, unlike the Spring-based solution, which resolves strategies
     * from the application context.
     *
     * @param key {@code "twap"} or {@code "vwap"}
     * @throws IllegalArgumentException if {@code key} is neither
     */
    public void switchStrategy(String key) {
        ExecutionStrategy strategy;
        switch (key) {
            case TWAP:
                strategy = new TwapStrategy();
                break;
            case VWAP:
                strategy = new VwapStrategy();
                break;
            default:
                throw new IllegalArgumentException(
                        "No such execution strategy: " + key + " (known: [" + TWAP + ", " + VWAP + "])");
        }
        orderExecutor.setStrategy(strategy);
    }

    /**
     * No-op: this {@code Client} holds no resource that needs releasing.
     */
    @Override
    public void close() {
    }
}

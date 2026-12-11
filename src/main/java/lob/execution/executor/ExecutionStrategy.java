package lob.execution.executor;

import java.util.List;

import lob.execution.entities.Order;
import lob.execution.market.MarketData;

/**
 * The Strategy interface in the GoF Strategy pattern: converts one parent
 * order into a list of smaller, time-sequenced child orders that together
 * add up to the parent's full amount. {@link TwapStrategy} and
 * {@link VwapStrategy} are interchangeable implementations; {@link OrderExecutor}
 * is the context that holds and calls whichever one is configured.
 */
public interface ExecutionStrategy {

    /**
     * Slices a parent order into child orders scheduled against the given
     * market data history.
     *
     * @param order      the parent order to slice; its side and ticker are
     *                   copied onto every slice
     * @param marketData the historical observations to schedule slices
     *                   against, one slice per entry; implementations may
     *                   use price, volume, and time differently
     * @return the child orders, in time order, whose amounts sum to
     *         {@code order.getAmount()}
     * @throws IllegalArgumentException if {@code marketData} is empty, or
     *         otherwise unusable for this strategy (e.g. zero total volume
     *         for a volume-weighted strategy)
     */
    List<Order> execute(Order order, List<MarketData> marketData);
    String getName();
}

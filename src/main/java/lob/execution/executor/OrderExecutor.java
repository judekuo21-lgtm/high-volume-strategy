package lob.execution.executor;

import java.util.List;

import lob.execution.entities.Order;
import lob.execution.market.CurrencyConverter;
import lob.execution.market.MarketData;

/**
 * Strategy pattern context: executes a parent order using whichever
 * {@link ExecutionStrategy} it is currently configured with, without
 * knowing how that strategy slices the order.
 */
public class OrderExecutor {

    private static final String TSX = "TSX";

    private final CurrencyConverter currencyConverter = new CurrencyConverter();

    private ExecutionStrategy strategy;

    /**
     * Creates an executor that slices orders using the given strategy.
     */
    public OrderExecutor(ExecutionStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Switches the algorithm used by subsequent calls to {@link #executeOrder}
     * (e.g. TWAP -&gt; VWAP), without creating a new {@code OrderExecutor} or
     * touching any code that calls it.
     */
    public void setStrategy(ExecutionStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Slices {@code order} using the currently configured strategy.
     *
     * <p>Orders are always submitted priced in USD. {@code marketData} is
     * assumed to already be denominated in its venue's own currency, so if
     * {@code marketData} is for a TSX-listed security, {@code order}'s price
     * is first converted from USD to CAD to be comparable with it, before
     * the strategy slices the order.
     *
     * @param order      the parent order to slice
     * @param marketData the historical observations to schedule slices
     *                   against; see {@link ExecutionStrategy#execute}
     * @return the child orders produced by the configured strategy
     * @throws IllegalArgumentException propagated from the configured
     *         strategy if {@code marketData} is unusable for it
     */
    public List<Order> executeOrder(Order order, List<MarketData> marketData) {
        if (!marketData.isEmpty() && TSX.equals(marketData.get(0).getVenue())) {
            order = convertToCad(order);
        }
        return strategy.execute(order, marketData);
    }

    /**
     * Returns a copy of {@code order} with its price converted from USD to
     * CAD. Package-private so tests can verify the conversion directly: no
     * current {@link ExecutionStrategy} reads {@code order.getPrice()}, so
     * the effect is not otherwise observable from {@link #executeOrder}'s
     * returned slices.
     */
    Order convertToCad(Order order) {
        double priceInCad = currencyConverter.convert(order.getPrice(), CurrencyConverter.Currency.USD, CurrencyConverter.Currency.CAD);
        return new Order(order.getSide(), order.getTicker(), order.getAmount(), priceInCad, order.getTime());
    }
}

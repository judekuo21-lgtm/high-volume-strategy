package lob.execution.entities;

import java.time.LocalTime;

/**
 * A buy or sell order for a given ticker. {@code time} is when the order
 * was (or should be) placed; for a child slice produced by an execution
 * strategy it is the scheduled fire time of that slice.
 */
public class Order {

    public enum Side {
        BUY,
        SELL
    }

    private final Side side;
    private final String ticker;
    private final long amount;
    private final double price;
    private final LocalTime time;

    /**
     * Creates an order with an explicit time.
     *
     * @param side   whether this is a buy or a sell
     * @param ticker the security being traded
     * @param amount the quantity to trade
     * @param price  the order's price
     * @param time   when the order was (or should be) placed; the scheduled
     *               fire time for a child slice, or {@code null} for a parent
     *               order that has not yet been scheduled
     */
    public Order(Side side, String ticker, long amount, double price, LocalTime time) {
        this.side = side;
        this.ticker = ticker;
        this.amount = amount;
        this.price = price;
        this.time = time;
    }

    /**
     * Creates an order with no scheduled time; equivalent to calling
     * {@link #Order(Side, String, long, double, LocalTime)} with a null time.
     */
    public Order(Side side, String ticker, long amount, double price) {
        this(side, ticker, amount, price, null);
    }

    public Side getSide() {
        return side;
    }

    public String getTicker() {
        return ticker;
    }

    public long getAmount() {
        return amount;
    }

    public double getPrice() {
        return price;
    }

    public LocalTime getTime() {
        return time;
    }

    @Override
    public String toString() {
        return side + " " + amount + " " + ticker + " @ " + price + (time != null ? " at " + time : "");
    }
}

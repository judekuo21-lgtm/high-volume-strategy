package lob.execution.market;

import java.time.LocalTime;

/**
 * A single observed market data point for a ticker at a point in time:
 * the venue it traded on, the traded price, and the volume traded in
 * that time bucket.
 */
public class MarketData {

    private final String ticker;
    private final String venue;
    private final LocalTime time;
    private final double price;
    private final long volume;

    public MarketData(String ticker, String venue, LocalTime time, double price, long volume) {
        this.ticker = ticker;
        this.venue = venue;
        this.time = time;
        this.price = price;
        this.volume = volume;
    }

    public String getTicker() {
        return ticker;
    }

    public String getVenue() {
        return venue;
    }

    public LocalTime getTime() {
        return time;
    }

    public double getPrice() {
        return price;
    }

    public long getVolume() {
        return volume;
    }

    @Override
    public String toString() {
        return ticker + "(" + venue + ")@" + time + " price=" + price + " volume=" + volume;
    }
}

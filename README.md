# Order Execution Strategies - A Simulation

## Why large orders need an execution strategy

Buying or selling a *small* amount of a security is trivial. Trader sends order, it
fills at quoted price, done. Problems appear only when an order is **large
relative to the liquidity currently available in the market**. A pension fund
rebalancing a position, or a broker filling an institutional client's order, often
needs to trade a quantity that dwarfs what is sitting at the best bid/ask.

Sending that whole quantity as a single order causes three problems:

1. **Market impact.** The order book only has so much size at the best price. A
   large order "walks the book," consuming progressively worse price levels, so the
   average fill price is materially worse than the price quoted when the order
   started. This is called [slippage](https://www.investopedia.com/terms/s/slippage.asp) (due to volume, there may be other contributing factors).
2. **Information leakage.** A single large, conspicuous order signals to other
   market participants (including predatory algorithms) that a big buyer or seller
   is active, inviting them to trade ahead of the rest of the order and push the
   price further away.
3. **Unfillable size.** The visible liquidity at reasonable prices may simply be
   smaller than the order itself, so a single market order either fails to fill
   completely or fills the remainder at very poor prices.

The standard remedy is to*slice the parent order into many smaller child orders
spread out over time, so each slice is small enough to trade without moving the
market and without drawing attention. *How* to size and time those slices? Read on, there are some standard ways.



## The two strategies

Both strategies break the future trading period into time slots/buckets. This can be (as in our example), half-hour slots of an operating market for the duration of the day; but, of course, other granularities may be meaningfull. The strategy will decide what volume the trader should BUY or SELL during each of those upcoming slots. They differ in how the make the decision.

### TWAP — Time-Weighted Average Price

TWAP splits the order into equal-sized slices spread evenly across time, one
slice per available market-data timestamp. It makes no attempt to look at how much
volume typically trades at each point in the day.

- **Rationale:** this strategy is simple, predictable, and does not depend on any forecast of market
  activity being correct, i.e., it is not betting on  *when* liquidity will show up.
- **Good fit when:** historical volume is unreliable or unavailable (illiquid or
  newly listed names), or when a predictable, easily audited execution schedule is
  preferred over one that is optimized but harder to explain.
- **Disadvantages:** by ignoring volume, it can trade disproportionately large slices
  during naturally quiet periods, causing more market impact there than a
  volume-aware schedule would.

### VWAP — Volume-Weighted Average Price

VWAP splits the order in proportion to each time slot's historical share of
total volume. If a bucket historically carries 20% of the day's volume, it
receives 20% of the order.

- **Rationale:** sizing each slice relative to the market's own natural activity at
  that moment keeps the trader's participation rate roughly constant, minimizing
  market impact and camouflaging the order within normal trading activity. It also
  tends to pull the trader's own average execution price toward the VWAP benchmark
  (`Σ(price × volume) / Σ(volume)`), which is the [standard institutional execution](https://www.investopedia.com/ask/answers/031115/what-common-strategy-traders-implement-when-using-volume-weighted-average-price-vwap.asp)
  is commonly measured against.
- **Good fit when:** the security has a stable, predictable intraday volume curve
  (most liquid large-caps show a ["U-shape"](https://riskhub.org/blogs/intraday-patterns-in-financial-volatility): heavier volume at the open and close,
  lighter around midday).
- **Disadvantage:** it depends on today's volume resembling history. On days with
  unusual news or events, a fixed historical schedule can be badly mismatched to
  what's actually happening.


## Project Layout

The project offers a simulation of the above. A calling environment `Client` creates and submits orders to an `OrderExecutor` object. That object implements a `Strategy` pattern: the caller decides which execution strategy (`TwapStrategy` or `VwapStrategy`) is supposed to be followed. Meanwhile, all orders are received in USD. If the order is directed towards the TSX (the ticker is traded in TSX as per information inside `Market`), the price is converted to CAD prior to being sliced by the strategy, using `CurrencyConverter`. Past volume data are modeled using lists of `MarketData` retrieved from `Market`. Market data and conversion rate are retrieved from CSV files found in `src/main/resources`.

```
src/main/java/lob/execution/
  Client.java                   entry point: wires everything up, submits orders
  entities/
    Order.java                  parent/child order (side, ticker, amount, price, time)
  market/
    MarketData.java              one historical observation (venue, time, price, volume)
    Market.java                  loads MarketData from marketdata.csv, grouped by ticker
    CurrencyConverter.java       USD/CAD conversion, rate loaded from exchangerates.csv
  executor/
    ExecutionStrategy.java       the Strategy interface
    TwapStrategy.java            equal-time slicing
    VwapStrategy.java            volume-proportional slicing
    OrderExecutor.java           the Strategy pattern's context
src/main/resources/
  marketdata.csv                sample NASDAQ (AAPL, MSFT) and TSX (FTS) data
  exchangerates.csv             sample USD-to-CAD rate
src/test/java/lob/execution/
  AcceptanceTest.java                 end-to-end test; passes as-is
  SpringContextAcceptanceTest.java    checks the Spring configuration/components;
                                      excluded by default until you run
                                      `mvn test -DspringContextTest.skip=false`
  SpringAspectAcceptanceTest.java     checks the currency-conversion aspect;
                                      excluded by default until you run
                                      `mvn test -DspringAspectTest.skip=false`
```

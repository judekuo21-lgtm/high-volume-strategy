package lob.execution.executor;

import java.util.List;

import org.springframework.stereotype.Component;

import lob.execution.entities.Order;
import lob.execution.market.CurrencyConverter;
import lob.execution.market.MarketData;

@Component
public class OrderExecutor {

	private CurrencyConverter currencyConverter;
	private List<ExecutionStrategy> strategies;
	private ExecutionStrategy strategy;

	public OrderExecutor(List<ExecutionStrategy> strategies, CurrencyConverter currencyConverter) {
		this.strategies = strategies;
		this.currencyConverter = currencyConverter;
		switchStrategy("twap");
	}

	public void switchStrategy(String name) {
		for (ExecutionStrategy oneStrategy : strategies) {
			String strategyName = oneStrategy.getName();
			boolean namesMatch = strategyName.equals(name);
			if (namesMatch == true) {
				strategy = oneStrategy;
			}
		}
	}

	public List<Order> executeOrder(Order order, List<MarketData> marketData) {
		MarketData firstPoint = marketData.get(0);
		String venue = firstPoint.getVenue();
		boolean isTsx = venue.equals("TSX");

		if (isTsx == true) {
			order = convertToCad(order);
		}

		List<Order> slices = strategy.execute(order, marketData);
		return slices;
	}

	Order convertToCad(Order order) {
		double priceInUsd = order.getPrice();
		double priceInCad = currencyConverter.convert(priceInUsd, CurrencyConverter.Currency.USD,
				CurrencyConverter.Currency.CAD);
		Order orderInCad = new Order(order.getSide(), order.getTicker(), order.getAmount(), priceInCad,
				order.getTime());
		return orderInCad;
	}
}
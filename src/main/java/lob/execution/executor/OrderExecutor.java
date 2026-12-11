package lob.execution.executor;

import java.util.List;

import org.springframework.stereotype.Component;

import lob.execution.entities.Order;
import lob.execution.market.MarketData;

@Component
public class OrderExecutor {

	private List<ExecutionStrategy> strategies;
	private ExecutionStrategy strategy;

	public OrderExecutor(List<ExecutionStrategy> strategies) {
		this.strategies = strategies;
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
		List<Order> slices = strategy.execute(order, marketData);
		return slices;
	}
}
package lob.execution.aspects;

import java.util.List;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import lob.execution.entities.Order;
import lob.execution.market.CurrencyConverter;
import lob.execution.market.MarketData;

@Aspect
@Component
public class CurrencyConversionAspect {

	private CurrencyConverter currencyConverter;

	public CurrencyConversionAspect(CurrencyConverter currencyConverter) {
		this.currencyConverter = currencyConverter;
	}

	@Around("execution(* lob.execution.executor.OrderExecutor.executeOrder(..))")
	public Object convertToCad(ProceedingJoinPoint joinPoint) throws Throwable {
		Object[] arguments = joinPoint.getArgs();
		Order order = (Order) arguments[0];
		List<MarketData> marketData = (List<MarketData>) arguments[1];

		MarketData firstPoint = marketData.get(0);
		String venue = firstPoint.getVenue();
		boolean isTsx = venue.equals("TSX");

		if (isTsx == true) {
			double priceInUsd = order.getPrice();
			double priceInCad = currencyConverter.convert(priceInUsd, CurrencyConverter.Currency.USD,
					CurrencyConverter.Currency.CAD);
			Order orderInCad = new Order(order.getSide(), order.getTicker(), order.getAmount(), priceInCad,
					order.getTime());
			arguments[0] = orderInCad;
		}

		Object result = joinPoint.proceed(arguments);
		return result;
	}
}
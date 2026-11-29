package lob.execution;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import lob.execution.aspects.CurrencyConversionAspect;
import lob.execution.configuration.AppConfig;
import lob.execution.executor.OrderExecutor;
import lob.execution.executor.TwapStrategy;
import lob.execution.executor.VwapStrategy;
import lob.execution.market.CurrencyConverter;
import lob.execution.market.Market;

/**
 * Companion to {@link AcceptanceTest}: where that test passes identically
 * whether the execution engine is wired by hand or by Spring, these checks
 * only pass if it has actually been implemented with Spring - a real
 * {@code @Configuration} class, {@code @Component}-annotated classes, and
 * an AspectJ {@code @Aspect} doing the USD-to-CAD conversion.
 *
 * <p>Unlike {@link AcceptanceTest}, this class is specific to the
 * {@code solution} branch: it does not compile against the plain,
 * non-Spring {@code main} branch, since none of {@code AppConfig},
 * {@code @Configuration}, {@code @Component}, {@code @Aspect}, or
 * {@code CurrencyConversionAspect} exist there.
 */
public class SpringAcceptanceTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    public void startContext() {
        context = new AnnotationConfigApplicationContext(AppConfig.class);
    }

    @AfterEach
    public void closeContext() {
        context.close();
    }

    @Test
    public void appConfigIsASpringConfigurationClass() {
        assertTrue(AppConfig.class.isAnnotationPresent(Configuration.class));
    }

    @Test
    public void currencyConversionIsImplementedAsAnAspectJAspect() {
        assertTrue(CurrencyConversionAspect.class.isAnnotationPresent(Aspect.class));
        assertNotNull(context.getBean(CurrencyConversionAspect.class));
    }

    @Test
    public void marketCurrencyConverterStrategiesAndExecutorAreSpringComponents() {
        assertTrue(Market.class.isAnnotationPresent(Component.class));
        assertTrue(CurrencyConverter.class.isAnnotationPresent(Component.class));
        assertTrue(TwapStrategy.class.isAnnotationPresent(Component.class));
        assertTrue(VwapStrategy.class.isAnnotationPresent(Component.class));
        assertTrue(OrderExecutor.class.isAnnotationPresent(Component.class));
    }

    @Test
    public void marketCurrencyConverterStrategiesAndExecutorAreRegisteredAsBeans() {
        assertNotNull(context.getBean(Market.class));
        assertNotNull(context.getBean(CurrencyConverter.class));
        assertNotNull(context.getBean(TwapStrategy.class));
        assertNotNull(context.getBean(VwapStrategy.class));
        assertNotNull(context.getBean(OrderExecutor.class));
    }
}

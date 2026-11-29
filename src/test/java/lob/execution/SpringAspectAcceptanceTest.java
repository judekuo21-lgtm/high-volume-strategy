package lob.execution;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import lob.execution.aspects.CurrencyConversionAspect;
import lob.execution.configuration.AppConfig;

/**
 * Companion to {@link AcceptanceTest}: checks that the USD-to-CAD currency
 * conversion has actually been factored out into an AspectJ
 * {@code @Aspect} ({@link CurrencyConversionAspect}), registered as a bean
 * in the Spring context.
 *
 * <p>This class does not check the rest of the Spring conversion (the
 * configuration class, or the {@code @Component}-annotated classes); see
 * {@link SpringContextAcceptanceTest} for that.
 *
 * <p>Unlike {@link AcceptanceTest}, this class is specific to the
 * {@code solution} branch: it does not compile against the plain,
 * non-Spring {@code main} branch, since neither {@code AppConfig} nor
 * {@code CurrencyConversionAspect} exist there.
 */
public class SpringAspectAcceptanceTest {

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
    public void currencyConversionIsImplementedAsAnAspectJAspect() {
        assertTrue(CurrencyConversionAspect.class.isAnnotationPresent(Aspect.class));
        assertNotNull(context.getBean(CurrencyConversionAspect.class));
    }
}

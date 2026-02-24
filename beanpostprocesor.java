// ============================================================
// BEAN POST PROCESSOR
// El IoC container crea beans y luego controla la inyección.
// BeanPostProcessor permite trazar el orden de "inflación"
// de los beans, ejecutándose ANTES y DESPUÉS de los initializers.
// ============================================================

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

// Implementar BeanPostProcessor te da 2 hooks en el ciclo de vida:
@Component
public class MyPostProcessor implements BeanPostProcessor {

    // Se llama DESPUÉS de la inicialización del bean
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        System.out.println("AFTER init: " + beanName);
        return bean; // SIEMPRE devolver el bean (o un wrapper)
    }

    // Se llama ANTES de la inicialización del bean
    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        System.out.println("BEFORE init: " + beanName);
        return bean; // SIEMPRE devolver el bean
    }
}

// ============================================================
// ORDEN DEL CICLO DE VIDA DEL BEAN:
// 1. Constructor
// 2. Setter Injection
// 3. postProcessBeforeInitialization()
// 4. @PostConstruct / afterPropertiesSet() / init-method
// 5. postProcessAfterInitialization()
// ============================================================
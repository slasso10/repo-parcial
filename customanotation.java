// ============================================================
// CUSTOM ANNOTATIONS
// Los BeanPostProcessors son la base de anotaciones como @Autowired.
// Aquí creamos nuestra propia anotación usando la misma mecánica.
// ============================================================

import java.lang.annotation.*;

// PASO 1: Definir la anotación custom
// @Target: dónde se puede usar (METHOD, FIELD, TYPE, CONSTRUCTOR)
// @Retention: cuándo existe (RUNTIME = disponible en ejecución vía reflection)
@Target(value = ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MyAnno {
    // Puede tener atributos opcionales:
    // String value() default "";
}

// ============================================================

// PASO 2: Usar la anotación en una clase Service
import org.springframework.stereotype.Component;

@Component
public class EmployeeServiceImpl implements EmployeeService {

    private EmployeeDao dao;

    @MyAnno  // Marcamos este método con nuestra anotación custom
    public void setDao(EmployeeDao dao) {
        this.dao = dao;
    }
}

// ============================================================

// PASO 3: Crear un BeanPostProcessor que procese la anotación
// Spring usa reflection para encontrar @MyAnno y actuar en consecuencia
import org.springframework.beans.factory.config.BeanPostProcessor;
import java.lang.reflect.Method;

@Component
public class MyAnnoProcessor implements BeanPostProcessor {

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws Exception {
        // Revisar todos los métodos del bean con reflection
        for (Method method : bean.getClass().getMethods()) {
            if (method.isAnnotationPresent(MyAnno.class)) {
                // Aquí puedes inyectar algo, hacer logging, etc.
                System.out.println("Found @MyAnno on: " + method.getName());
            }
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws Exception {
        return bean;
    }
}
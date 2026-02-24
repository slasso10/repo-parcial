// ============================================================
// @PROPERTYSOURCE y application.properties - COMPLETO
// ============================================================

// application.properties (en src/main/resources/):
// app.name=MiAplicacion
// app.version=1.0
// app.timeout=30
// db.url=jdbc:mysql://localhost:3306/mydb
// db.user=root
// db.password=secret

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.stereotype.Component;

// OPCIÓN 1: @PropertySource en la clase @Configuration
@Configuration
@ComponentScan("com.example")
@PropertySource("classpath:application.properties")         // un archivo
// @PropertySource({"classpath:app.properties",             // múltiples archivos
//                  "classpath:db.properties"})
public class AppConfig {

    // @Value en la clase de config también funciona
    @Value("${db.url}")
    private String dbUrl;

    @Bean
    public DataSourceInfo dataSource() {
        return new DataSourceInfo(dbUrl);
    }
}

// OPCIÓN 2: @Value en cualquier bean Spring
@Component
public class AppSettings {

    @Value("${app.name}")
    private String appName;                          // "MiAplicacion"

    @Value("${app.version}")
    private String version;                          // "1.0"

    @Value("${app.timeout}")
    private int timeout;                             // 30 (auto-conversión)

    @Value("${app.inexistente:valorDefault}")
    private String conDefault;                       // "valorDefault" si no existe la propiedad

    // Inyección en constructor también funciona
    public AppSettings(@Value("${app.name}") String appName) {
        this.appName = appName;
    }
}

// ============================================================
// LIFECYCLE CALLBACKS - TODAS LAS FORMAS
// ============================================================

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.DisposableBean;

// ---- FORMA 1: Anotaciones (recomendado) ----
@Component
public class ServiceConAnnotations {

    @Value("${app.name}")
    private String appName;

    @PostConstruct  // ejecuta DESPUÉS de inyección, ANTES de estar disponible
    public void init() {
        System.out.println("Bean inicializado: " + appName);
        // validaciones, conexiones, carga inicial de datos, etc.
    }

    @PreDestroy     // ejecuta al cerrar el ApplicationContext
    public void cleanup() {
        System.out.println("Bean destruido");
        // liberar recursos, cerrar conexiones, etc.
    }
}

// ---- FORMA 2: Interfaces Spring (más acoplamiento) ----
@Component
public class ServiceConInterfaces implements InitializingBean, DisposableBean {

    @Override
    public void afterPropertiesSet() throws Exception {
        // equivalente a @PostConstruct
        System.out.println("afterPropertiesSet()");
    }

    @Override
    public void destroy() throws Exception {
        // equivalente a @PreDestroy
        System.out.println("destroy()");
    }
}

// ---- FORMA 3: XML (init-method / destroy-method) ----
// No requiere modificar la clase Java (menos acoplamiento):
public class ServiceSinAnnotations {

    public void myInit() {
        System.out.println("init vía XML");
    }

    public void myCleanup() {
        System.out.println("cleanup vía XML");
    }
}

// En applicationContext.xml:
// <bean id="service"
//       class="com.example.ServiceSinAnnotations"
//       init-method="myInit"
//       destroy-method="myCleanup"/>

// ---- FORMA 4: @Bean con initMethod/destroyMethod ----
@Configuration
public class BeanConfig {

    @Bean(initMethod = "myInit", destroyMethod = "myCleanup")
    public ServiceSinAnnotations myService() {
        return new ServiceSinAnnotations();
    }
}

// ============================================================
// ORDEN si se usan múltiples mecanismos simultáneamente:
//
// INIT:    @PostConstruct → afterPropertiesSet() → init-method
// DESTROY: @PreDestroy   → destroy()            → destroy-method
// ============================================================
// ============================================================
// PLANTILLA EXAMEN - SPRING ANNOTATIONS
// Copia, ajusta nombres y usa en tu examen
// ============================================================

package com.example;

import org.springframework.beans.factory.annotation.*;
import org.springframework.context.annotation.*;
import org.springframework.stereotype.*;
import javax.annotation.*;
import java.util.*;

// ============================================================
// INTERFACES (base del ejemplo)
// ============================================================
interface MiService {
    String ejecutar();
}

interface MiDao {
    String obtenerDatos();
}

// ============================================================
// BEANS CON @COMPONENT
// ============================================================

// DAO - Implementación 1
@Component
@Qualifier("impl1")  // Para resolver ambigüedad
public class MiDaoImpl implements MiDao {
    @Override
    public String obtenerDatos() { return "datos reales"; }
}

// DAO - Implementación 2 (causa ambigüedad con @Autowired por tipo)
@Component
@Qualifier("impl2")
public class MiDaoNull implements MiDao {
    @Override
    public String obtenerDatos() { return null; }
}

// SERVICE con inyección
@Component("miService")  // id personalizado
@Scope("singleton")      // default, una sola instancia
public class MiServiceImpl implements MiService {

    // ---- @Autowired field injection ----
    @Autowired
    @Qualifier("impl1")        // obligatorio cuando hay ambigüedad
    private MiDao dao;

    // ---- @Value literal ----
    @Value("30")
    private int timeout;

    // ---- @Value desde properties ----
    @Value("${app.nombre:DefaultApp}")  // con fallback
    private String appNombre;

    // ---- @Value con SpEL ----
    @Value("#{miDao.obtenerDatos()}")
    private String datosSpel;

    // ---- Lifecycle ----
    @PostConstruct
    public void init() {
        System.out.println("Bean inicializado, dao=" + dao);
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("Bean destruido");
    }

    @Override
    public String ejecutar() {
        return dao.obtenerDatos() + " - " + appNombre;
    }
}

// ============================================================
// CONFIGURACIÓN JAVA
// ============================================================

@Configuration
@ComponentScan("com.example")                         // escanear paquete
@PropertySource("classpath:application.properties")   // cargar props
@EnableAspectJAutoProxy                               // activar AOP
public class AppConfig {

    // Bean manual (alternativa a @Component)
    @Bean
    public MiDao miDaoManual() {
        return new MiDaoImpl();
    }

    // Bean con dependencias
    @Bean
    @Scope("prototype")  // nueva instancia cada vez
    public MiService miServiceManual(MiDao miDaoManual) {
        // Spring inyecta miDaoManual automáticamente
        return new MiServiceImpl();
    }
}

// ============================================================
// BEAN POST PROCESSOR
// ============================================================

@Component
public class MiPostProcessor implements org.springframework.beans.factory.config.BeanPostProcessor {

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName)
            throws org.springframework.beans.BeansException {
        // ANTES de @PostConstruct
        return bean; // siempre devolver bean
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName)
            throws org.springframework.beans.BeansException {
        // DESPUÉS de @PostConstruct
        return bean;
    }
}

// ============================================================
// CUSTOM ANNOTATION
// ============================================================

import java.lang.annotation.*;

@Target(ElementType.METHOD)       // aplica a métodos
@Retention(RetentionPolicy.RUNTIME) // disponible en ejecución
@interface MiAnotacion { }

// Procesador de la anotación custom
@Component
public class MiAnotacionProcessor implements org.springframework.beans.factory.config.BeanPostProcessor {

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName)
            throws org.springframework.beans.BeansException {
        for (java.lang.reflect.Method m : bean.getClass().getMethods()) {
            if (m.isAnnotationPresent(MiAnotacion.class)) {
                System.out.println("@MiAnotacion encontrada en: " + m.getName() + " del bean " + beanName);
            }
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName)
            throws org.springframework.beans.BeansException {
        return bean;
    }
}

// ============================================================
// AOP ASPECT
// ============================================================

import org.aspectj.lang.annotation.*;
import org.aspectj.lang.*;

@Aspect
@Component
public class LogAspect {

    // Pointcut reutilizable
    @Pointcut("execution(* com.example.*.*(..))")
    public void todoElPaquete() { }

    @Before("todoElPaquete()")
    public void antes(JoinPoint jp) {
        System.out.println("BEFORE: " + jp.getSignature());
    }

    @After("todoElPaquete()")
    public void despues(JoinPoint jp) {
        System.out.println("AFTER: " + jp.getSignature());
    }

    @AfterReturning(pointcut = "todoElPaquete()", returning = "resultado")
    public void retorno(JoinPoint jp, Object resultado) {
        System.out.println("RETURNED: " + resultado);
    }

    @Around("todoElPaquete()")
    public Object alrededor(ProceedingJoinPoint jp) throws Throwable {
        System.out.println("AROUND before");
        Object res = jp.proceed();
        System.out.println("AROUND after");
        return res;
    }
}

// ============================================================
// MAIN - USO DEL CONTEXTO
// ============================================================

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {
    public static void main(String[] args) {
        // Crear contexto con Java Config
        ApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);

        // Obtener bean
        MiService service = ctx.getBean("miService", MiService.class);
        System.out.println(service.ejecutar());

        // Cerrar contexto (dispara @PreDestroy)
        ((AnnotationConfigApplicationContext) ctx).close();
    }
}
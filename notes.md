# 🍃 SPRING CHEATSHEET - Computación en Internet II

## CICLO DE VIDA DEL BEAN

```
1. Constructor injection
2. Setter injection  
3. postProcessBeforeInitialization()   ← BeanPostProcessor
4. @PostConstruct / afterPropertiesSet() / init-method
5. postProcessAfterInitialization()    ← BeanPostProcessor
6. Bean listo para usar
7. @PreDestroy / destroy-method (al cerrar contexto)
```

---

## ANOTACIONES ESENCIALES

| Anotación | Dónde va | Qué hace |
|-----------|----------|----------|
| `@Component` | Clase | Registra el bean en el IoC container |
| `@Component("miId")` | Clase | Registra con id personalizado |
| `@Service` | Clase | Como @Component, semánticamente para servicios |
| `@Repository` | Clase | Como @Component, para DAOs |
| `@Autowired` | Campo/Setter/Constructor | Inyección por tipo |
| `@Qualifier("id")` | Campo/Setter junto a @Autowired | Especifica qué bean inyectar |
| `@Value("texto")` | Campo/Parámetro | Inyecta valor literal |
| `@Value("${prop}")` | Campo/Parámetro | Inyecta desde properties |
| `@Value("#{spel}")` | Campo/Parámetro | Inyecta con SpEL |
| `@PostConstruct` | Método | Se llama tras inyección |
| `@PreDestroy` | Método | Se llama antes de destruir bean |
| `@Configuration` | Clase | Clase de configuración Java |
| `@Bean` | Método en @Configuration | Define un bean manualmente |
| `@ComponentScan("pkg")` | Clase @Configuration | Activa escaneo de componentes |
| `@PropertySource("classpath:app.properties")` | Clase @Configuration | Carga archivo de properties |
| `@Scope("prototype")` | Clase bean | Crea nueva instancia cada vez |
| `@Aspect` | Clase | Define un aspecto AOP |
| `@Before/@After/@Around` | Método en @Aspect | Advice AOP |

---

## @AUTOWIRED - MODOS DE USO

```java
// Campo (field injection)
@Autowired
private EmployeeDao dao;

// Setter
@Autowired
public void setDao(EmployeeDao dao) { this.dao = dao; }

// Constructor (recomendado)
@Autowired
public MyService(EmployeeDao dao) { this.dao = dao; }

// Colección: inyecta TODOS los beans del tipo
@Autowired
private List<Validator> validators;
```

---

## @QUALIFIER - RESOLVER AMBIGÜEDAD

Cuando hay **2+ beans del mismo tipo** → Spring lanza `NoUniqueBeanDefinitionException`

```java
// Opción 1: nombre de campo = id del bean
@Autowired
private EmployeeDao employeeDaoImpl;  // ← "employeeDaoImpl" = id del bean

// Opción 2: @Qualifier con id
@Autowired
@Qualifier("employeeDaoImpl")
private EmployeeDao dao;

// Opción 3: @Qualifier custom (en el bean Y en la inyección)
@Component @Qualifier("daoImpl")
public class EmployeeDaoImpl implements EmployeeDao {}

@Autowired @Qualifier("daoImpl")
private EmployeeDao dao;
```

---

## @VALUE y SpEL

```java
// Literal
@Value("20")              private int modo;
@Value("true")            private boolean activo;

// Desde properties ($)
@Value("${app.nombre}")   private String nombre;
@Value("${timeout:10}")   private int timeout;  // default=10

// SpEL (#)
@Value("#{100 > 20 ? 'z' : 'c'}")  private String cond;   // "z"
@Value("#{10 == 1}")                private boolean b;     // false
@Value("#{employeeDao}")            private EmployeeDao d; // bean por id
@Value("#{empService.employees}")   // llama getEmployees() por reflection
@Value("#{empService.getAll()}")    // llama getAll() directamente
@Value("#{systemProperties['os.name']}")  // system properties
```

---

## CUSTOM ANNOTATION

```java
// 1. Definir
@Target(ElementType.METHOD)   // donde se puede usar
@Retention(RetentionPolicy.RUNTIME)  // disponible en runtime
public @interface MiAnotacion { }

// 2. Usar
@MiAnotacion
public void miMetodo() { }

// 3. Procesar (vía BeanPostProcessor)
@Component
public class MiProcessor implements BeanPostProcessor {
    public Object postProcessBeforeInitialization(Object bean, String name) {
        for (Method m : bean.getClass().getMethods()) {
            if (m.isAnnotationPresent(MiAnotacion.class)) { /* actuar */ }
        }
        return bean;
    }
    public Object postProcessAfterInitialization(Object bean, String name) { return bean; }
}
```

---

## BEAN POST PROCESSOR

```java
@Component
public class MyPostProcessor implements BeanPostProcessor {
    // Antes de initializers
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        return bean; // SIEMPRE devolver bean
    }
    // Después de initializers  
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        return bean; // SIEMPRE devolver bean
    }
}
```

---

## AOP

```java
// En @Configuration: @EnableAspectJAutoProxy

@Aspect @Component
public class LogAspect {
    
    // Pointcut: execution(retorno paquete.clase.metodo(params))
    private static final String PC = "execution(* com.example.service.*.*(..))";

    @Before(PC)
    public void antes(JoinPoint jp) { }

    @After(PC)
    public void despues(JoinPoint jp) { }

    @AfterReturning(pointcut = PC, returning = "result")
    public void retorno(JoinPoint jp, Object result) { }

    @Around(PC)
    public Object alrededor(ProceedingJoinPoint jp) throws Throwable {
        // código antes
        Object result = jp.proceed(); // ejecutar método original
        // código después
        return result;
    }
}
```

### Terminología AOP
- **Aspect**: módulo con un concern transversal (logging, seguridad)
- **JoinPoint**: punto de ejecución → en Spring siempre es una invocación de método
- **Pointcut**: predicado que selecciona JoinPoints (`execution(...)`)
- **Advice**: acción en el JoinPoint (`@Before`, `@After`, `@Around`)

---

## JAVA CONFIG

```java
@Configuration
@ComponentScan("com.example")
@PropertySource("classpath:app.properties")
@EnableAspectJAutoProxy          // activar AOP
public class AppConfig {
    
    @Bean
    public EmployeeDao employeeDao() {
        return new EmployeeDaoImpl();
    }
    
    @Bean
    @Scope("prototype")
    public EmployeeService employeeService(EmployeeDao dao) {
        return new EmployeeServiceImpl(dao);
    }
}

// Crear contexto:
ApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);
```

---

## XML CONFIG (alternativa)

```xml
<beans>
  <!-- Activar annotations -->
  <context:annotation-config/>
  <context:component-scan base-package="com.example"/>
  
  <!-- Bean manual -->
  <bean id="employeeDao" class="com.example.EmployeeDaoImpl"/>
  
  <!-- Con SpEL -->
  <bean id="numGuess" class="...NumberGuess">
    <property name="randomNum" value="#{ T(java.lang.Math).random() * 100 }"/>
  </bean>
</beans>
```

---

## SCOPES

| Scope | Comportamiento |
|-------|---------------|
| `singleton` (default) | Una sola instancia por container |
| `prototype` | Nueva instancia por cada `getBean()` |
| `request` | Una instancia por HTTP request (web) |
| `session` | Una instancia por HTTP session (web) |
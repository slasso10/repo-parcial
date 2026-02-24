// ============================================================
// @VALUE - INYECCIÓN DE VALORES SIMPLES
// Inyecta strings, números, booleans directamente en campos.
// Usa PropertyEditors para convertir String al tipo destino.
// ============================================================

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EmployeeService {

    // ---- Valores literales directos ----
    @Value("true")
    private String active;  // String "true"

    @Value("20")
    private int mode;       // Convertido automáticamente a int

    @Value("hello")
    private String greeting;
}

// ---- @Value en constructor ----
@Component
public class DepartmentService {

    private String name;
    private int id;

    @Autowired
    public DepartmentService(@Value("abc") String name, @Value("3456") int id) {
        this.name = name;
        this.id = id;
    }
}

// ---- @Value desde application.properties ----
// En application.properties:
//   app.name=MiAplicacion
//   app.timeout=30

@Component
public class AppConfig {

    @Value("${app.name}")        // Referencia a property con ${}
    private String appName;

    @Value("${app.timeout:10}") // Con valor default si no existe
    private int timeout;
}

// ============================================================
// SPRING EXPRESSION LANGUAGE (SpEL)
// Permite expresiones dinámicas en anotaciones y XML.
// Sintaxis: #{expresion}  vs  ${property}
// ============================================================

@Component
public class SpelExamples {

    // ---- Operaciones aritméticas ----
    @Value("#{100 + 50}")
    private int sum;  // 150

    // ---- Condicional ternario ----
    @Value("#{100 > 20 ? 'z' : 'c'}")
    private String condition;  // "z"

    // ---- Comparación ----
    @Value("#{10 == 1}")
    private boolean isFalse;  // false

    // ---- Acceder a otro bean por id ----
    @Value("#{employeeDao}")
    private EmployeeDao dao;  // Obtiene el bean con id "employeeDao"

    // ---- Acceder a propiedad de bean ----
    @Value("#{employeeService.employees}")
    private List<?> employees;  // Llama getEmployees() por reflection

    // ---- Llamar método de bean ----
    @Value("#{employeeService.allEmployees()}")
    private List<?> all;  // Llama allEmployees() directamente (con paréntesis)

    // ---- Encadenamiento ----
    @Value("#{employeeService.dao.getOne(1L)}")
    private Employee emp;  // employeeService.getDao().getOne(1L)

    // ---- System properties ----
    @Value("#{systemProperties['os.name']}")
    private String os;
}

// ============================================================
// En XML (para completitud):
// <bean id="numberGuess" class="...NumberGuess">
//   <property name="randomNumber" value="#{ T(java.lang.Math).random() * 100.0 }"/>
// </bean>
//
// SpEL PROGRAMÁTICO (sin Spring):
// ExpressionParser parser = new SpelExpressionParser();
// Expression expr = parser.parseExpression("'whatever'");
// String result = (String) expr.getValue();
// ============================================================
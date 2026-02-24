// ============================================================
// AOP - ASPECT-ORIENTED PROGRAMMING
// Paradigma que separa "cross-cutting concerns" del código de negocio.
// Ejemplos típicos: logging, seguridad, transacciones, caché.
//
// En OOP la modularización es por clases; en AOP por aspectos.
// AOP COMPLEMENTA OOP, no lo reemplaza.
// ============================================================

// ============================================================
// TERMINOLOGÍA AOP:
//
// Business Object: clase normal con lógica de negocio (sin Spring)
// Aspect:          módulo que encapsula un cross-cutting concern
// JoinPoint:       punto en ejecución (en Spring: siempre una invocación de método)
// Pointcut:        predicado que filtra qué JoinPoints aplica el Aspect
// Advice:          acción del aspect en un JoinPoint (before/after/around)
// ============================================================

import org.springframework.stereotype.Component;

// ---- Business Object (sin annotations Spring) ----
public class SampleAdder {
    public int add(int a, int b) {
        return a + b;
    }
}

// ============================================================
// DEPENDENCIES en pom.xml:
// <dependency>
//   <groupId>org.springframework</groupId>
//   <artifactId>spring-aspects</artifactId>
// </dependency>
// ============================================================

import org.aspectj.lang.annotation.*;
import org.aspectj.lang.JoinPoint;

// ---- Aspect: modulariza el concern de logging ----
@Aspect
@Component
public class LoggingAspect {

    // Pointcut: expresión que define QUÉ métodos interceptar
    // execution(* com.example.service.*.*(..))
    //   * = cualquier tipo de retorno
    //   com.example.service.* = cualquier clase del paquete
    //   *.* = cualquier método con cualquier nombre
    //   (..) = cualquier número de parámetros

    // Advice BEFORE: se ejecuta ANTES del método
    @Before("execution(* com.example.service.*.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        System.out.println("BEFORE: " + joinPoint.getSignature().getName());
    }

    // Advice AFTER: se ejecuta SIEMPRE DESPUÉS (como finally)
    @After("execution(* com.example.service.*.*(..))")
    public void logAfter(JoinPoint joinPoint) {
        System.out.println("AFTER: " + joinPoint.getSignature().getName());
    }

    // Advice AFTER RETURNING: solo si no hubo excepción
    @AfterReturning(
        pointcut = "execution(* com.example.service.*.*(..))",
        returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        System.out.println("RETURNED: " + result);
    }

    // Advice AROUND: envuelve el método completo (más poderoso)
    @Around("execution(* com.example.service.*.*(..))")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        System.out.println("AROUND before");
        Object result = joinPoint.proceed(); // ejecuta el método original
        System.out.println("AROUND after");
        return result;
    }
}

// ============================================================
// Activar AOP en Java Config:
// @Configuration
// @EnableAspectJAutoProxy
// public class AppConfig { }
//
// O en XML:
// <aop:aspectj-autoproxy/>
// ============================================================
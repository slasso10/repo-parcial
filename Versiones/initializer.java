package Versiones;

import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.context.ContextLoaderListener;
import org.springframework.web.context.support.XmlWebApplicationContext;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;

/**
 * *** CLASE MÁS IMPORTANTE DEL EXAMEN ***
 *
 * Esta clase hace que el contexto Spring PERSISTA entre requests.
 * Sin ella, el contexto muere al acabar cada request y los datos se pierden.
 *
 * CÓMO FUNCIONA:
 * 1. Tomcat arranca → detecta esta clase (implementa WebApplicationInitializer)
 * 2. Llama onStartup() UNA SOLA VEZ
 * 3. Crea el contexto Spring cargando applicationContext.xml
 * 4. Registra ContextLoaderListener → este "escucha" al ServletContext de Tomcat
 * 5. El contexto vive mientras Tomcat esté corriendo
 * 6. Los Servlets lo obtienen con WebApplicationContextUtils.getRequiredWebApplicationContext()
 *
 * ANALOGÍA: es como prender el motor del carro (contexto) una vez,
 *           no prenderlo y apagarlo cada vez que alguien entra.
 *
 * COPIADO DIRECTAMENTE del repo del profesor: spring-intro/auth/config/Initializer.java
 * Para adaptar: solo cambia el nombre del XML si es diferente.
 */
public class Initializer implements WebApplicationInitializer {

    @Override
    public void onStartup(ServletContext servletContext) throws ServletException {
        // 1. Crear el contexto Spring basado en XML
        XmlWebApplicationContext context = new XmlWebApplicationContext();

        // 2. Decirle dónde está el XML de configuración (en src/main/resources/)
        context.setConfigLocation("classpath:applicationContext.xml");

        // 3. Registrar el ContextLoaderListener → mantiene el contexto vivo
        //    y lo asocia al ciclo de vida del servidor Tomcat
        servletContext.addListener(new ContextLoaderListener(context));

        System.out.println("Contexto Spring inicializado y persistente");
    }
}
// ============================================================
// SPRING CON SERVLETS - WebApplicationContext
//
// En una app web, Spring usa WebApplicationContext en lugar de
// ApplicationContext. El contexto se crea al arrancar el servidor
// y se destruye al apagarlo.
//
// DIFERENCIA CLAVE:
// ApplicationContext      → app standalone (desktop, CLI)
// WebApplicationContext   → app web (Servlets, Spring MVC)
// ============================================================

// ============================================================
// PASO 1: web.xml - Configurar Spring en la app web
// src/main/webapp/WEB-INF/web.xml
// ============================================================

/*
<web-app>

    <!-- ContextLoaderListener: crea el ApplicationContext raíz
         al arrancar el servidor. Lee applicationContext.xml -->
    <listener>
        <listener-class>
            org.springframework.web.context.ContextLoaderListener
        </listener-class>
    </listener>

    <!-- Ubicación del XML de configuración de Spring -->
    <context-param>
        <param-name>contextConfigLocation</param-name>
        <param-value>/WEB-INF/applicationContext.xml</param-value>
    </context-param>

    <!-- Alternativa: usar Java Config en lugar de XML -->
    <!--
    <context-param>
        <param-name>contextClass</param-name>
        <param-value>
            org.springframework.web.context.support.AnnotationConfigWebApplicationContext
        </param-value>
    </context-param>
    <context-param>
        <param-name>contextConfigLocation</param-name>
        <param-value>com.example.AppConfig</param-value>
    </context-param>
    -->

</web-app>
*/

// ============================================================
// PASO 2: Servlet que obtiene beans del WebApplicationContext
// ============================================================

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;
import java.io.IOException;

@WebServlet("/employees")
public class EmployeeServlet extends HttpServlet {

    // NO usar @Autowired directamente en Servlet (no es un Spring bean)
    // Los Servlets los crea el contenedor web (Tomcat), no Spring.
    private EmployeeService employeeService;

    @Override
    public void init() throws ServletException {
        // Obtener el WebApplicationContext desde el ServletContext
        // (lo puso ahí ContextLoaderListener al arrancar)
        WebApplicationContext ctx = WebApplicationContextUtils
            .getRequiredWebApplicationContext(getServletContext());

        // Obtener el bean de Spring
        employeeService = ctx.getBean("employeeService", EmployeeService.class);
        // También: ctx.getBean(EmployeeService.class)  ← por tipo
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Usar el bean de Spring normalmente
        var employees = employeeService.getAllEmployees();

        req.setAttribute("employees", employees);
        req.getRequestDispatcher("/WEB-INF/views/employees.jsp")
           .forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String name = req.getParameter("name");
        employeeService.createEmployee(name);
        resp.sendRedirect(req.getContextPath() + "/employees");
    }
}

// ============================================================
// PASO 3: Interfaces y beans Spring normales
// ============================================================

interface EmployeeService {
    java.util.List<Employee> getAllEmployees();
    void createEmployee(String name);
}

interface EmployeeDao {
    java.util.List<Employee> findAll();
    void save(Employee e);
}

// Service - bean Spring normal con anotaciones
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("employeeService")  // registrado en el WebApplicationContext
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeDao dao;

    @Override
    public java.util.List<Employee> getAllEmployees() {
        return dao.findAll();
    }

    @Override
    public void createEmployee(String name) {
        dao.save(new Employee(name));
    }
}

// DAO - bean Spring
import org.springframework.stereotype.Repository;

@Repository("employeeDao")
public class EmployeeDaoImpl implements EmployeeDao {

    @Override
    public java.util.List<Employee> findAll() {
        // En la vida real: consulta a DB con JdbcTemplate, etc.
        return java.util.List.of(new Employee("Ana"), new Employee("Luis"));
    }

    @Override
    public void save(Employee e) {
        System.out.println("Guardado: " + e.getName());
    }
}

// ============================================================
// SCOPES WEB - disponibles solo en WebApplicationContext
// ============================================================

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

// request scope: nueva instancia por cada HTTP request
@Component
@Scope(WebApplicationContext.SCOPE_REQUEST)
// equivalente a: @Scope("request")
public class RequestScopedBean {
    private String data;
    // se crea en cada request y se destruye al terminar
}

// session scope: una instancia por sesión HTTP del usuario
@Component
@Scope(WebApplicationContext.SCOPE_SESSION)
// equivalente a: @Scope("session")
public class SessionScopedBean {
    private String username;
    // persiste mientras dure la sesión del usuario
}

// ============================================================
// RESUMEN: ApplicationContext vs WebApplicationContext
//
// ApplicationContext (standalone):
//   new ClassPathXmlApplicationContext("applicationContext.xml")
//   new AnnotationConfigApplicationContext(AppConfig.class)
//
// WebApplicationContext (web):
//   - Creado por ContextLoaderListener al arrancar Tomcat
//   - Accedido desde Servlet vía:
//     WebApplicationContextUtils.getRequiredWebApplicationContext(servletContext)
//   - Scopes extra: request, session (además de singleton/prototype)
//
// PATRÓN TÍPICO EN EXAMEN:
//   1. web.xml configura ContextLoaderListener
//   2. applicationContext.xml define los beans
//   3. Servlet.init() obtiene el contexto y los beans
//   4. Servlet.doGet/doPost usa los beans
// ============================================================
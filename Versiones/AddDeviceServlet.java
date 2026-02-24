package Versiones;

import java.io.IOException;
import java.io.PrintWriter;

import org.springframework.context.ApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import co.icesi.model.Device;
import co.icesi.service.DeviceService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * SERVLET 1: Agregar un dispositivo IoT.
 * GET  /add-device  → muestra el formulario HTML
 * POST /add-device  → procesa el formulario y llama al service
 *
 * LAS VALIDACIONES VAN EN EL SERVICE, NO AQUÍ.
 * El servlet solo captura los parámetros del request y los pasa al service.
 * Si el service lanza una excepción → mostramos el mensaje de error.
 */
@WebServlet(name = "addDeviceServlet", value = "/add-device")
public class AddDeviceServlet extends HttpServlet {

    private DeviceService service;

    @Override
    public void init() throws ServletException {
        ApplicationContext context =
            WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
        service = context.getBean(DeviceService.class);
    }

    /** Muestra el formulario de registro */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String error = req.getParameter("error");

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        out.println("<title>Agregar Dispositivo</title>");
        out.println("<style>body{font-family:Arial;margin:20px;} .error{color:red;} label{display:block;margin-top:10px;}</style>");
        out.println("</head><body>");
        out.println("<h1>Registrar Dispositivo IoT</h1>");

        if (error != null && !error.isEmpty()) {
            out.println("<p class='error'>&#9888; " + error + "</p>");
        }

        out.println("<form method='post' action='add-device'>");
        out.println("<label>Nombre: <input type='text' name='name' required/></label>");
        out.println("<label>Serial Number: <input type='text' name='serialNumber' required/></label>");
        out.println("<label>Ubicación: <input type='text' name='ubicacion' required/></label>");
        out.println("<label>Tipo: <input type='text' name='type' placeholder='sensor de temperatura, sensor de presión...' required/></label>");
        out.println("<br/><button type='submit'>Registrar</button>");
        out.println("<a href='devices' style='margin-left:10px'>← Ver lista</a>");
        out.println("</form>");
        out.println("</body></html>");
    }

    /** Procesa el formulario */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String name         = req.getParameter("name");
        String serialNumber = req.getParameter("serialNumber");
        String ubicacion    = req.getParameter("ubicacion");
        String type         = req.getParameter("type");

        try {
            // TODAS las validaciones están en el Service
            Device saved = service.addDevice(name, serialNumber, ubicacion, type);
            // Redirigir a la lista tras éxito
            resp.sendRedirect("devices");

        } catch (IllegalArgumentException e) {
            // Regla de negocio violada → volvemos al formulario con el error
            resp.sendRedirect("add-device?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
        }
    }
}

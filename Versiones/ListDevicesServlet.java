package Versiones;


import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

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
 * SERVLET 3: Lista todos los dispositivos en HTML.
 * GET /devices
 *
 * PATRÓN CLAVE (del repo spring-intro/auth del profesor):
 * En init() se obtiene el contexto Spring persistente y se saca el service.
 * Si haces "new ClassPathXmlApplicationContext()" en doGet() → FALLA el examen
 * porque crea un contexto nuevo cada vez (datos se pierden).
 */
@WebServlet(name = "listDevicesServlet", value = "/devices")
public class ListDevicesServlet extends HttpServlet {

    // El service se obtiene UNA SOLA VEZ en init() y se reutiliza
    private DeviceService service;

    @Override
    public void init() throws ServletException {
        // WebApplicationContextUtils obtiene el contexto que creó Initializer.java
        // Es el MISMO contexto para todos los servlets → datos compartidos
        ApplicationContext context =
            WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
        service = context.getBean(DeviceService.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        List<Device> devices = service.getAllDevices();

        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html><head><meta charset='UTF-8'>");
        out.println("<title>IoT Devices</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
        out.println("table { border-collapse: collapse; width: 100%; }");
        out.println("th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }");
        out.println("th { background-color: #1F4E79; color: white; }");
        out.println("tr:nth-child(even) { background-color: #f2f2f2; }");
        out.println(".active { color: green; font-weight: bold; }");
        out.println(".inactive { color: red; font-weight: bold; }");
        out.println("</style></head><body>");

        out.println("<h1>Dispositivos IoT Registrados</h1>");
        out.println("<p><a href='add-device'>+ Agregar Dispositivo</a></p>");

        if (devices.isEmpty()) {
            out.println("<p>No hay dispositivos registrados.</p>");
        } else {
            out.println("<table>");
            out.println("<thead><tr>");
            out.println("<th>ID</th><th>Nombre</th><th>Serial Number</th>");
            out.println("<th>Ubicación</th><th>Tipo</th><th>Estado</th><th>Acciones</th>");
            out.println("</tr></thead><tbody>");

            for (Device d : devices) {
                String statusClass = "ACTIVE".equals(d.getEstate()) ? "active" : "inactive";
                out.println("<tr>");
                out.println("<td>" + d.getId() + "</td>");
                out.println("<td>" + d.getName() + "</td>");
                out.println("<td>" + d.getSerialNumber() + "</td>");
                out.println("<td>" + d.getUbicacion() + "</td>");
                out.println("<td>" + d.getType() + "</td>");
                out.println("<td class='" + statusClass + "'>" + d.getEstate() + "</td>");
                out.println("<td>");
                out.println("<form method='post' action='update-status' style='display:inline'>");
                out.println("<input type='hidden' name='id' value='" + d.getId() + "'/>");
                String toggle = "ACTIVE".equals(d.getEstate()) ? "INACTIVE" : "ACTIVE";
                out.println("<input type='hidden' name='status' value='" + toggle + "'/>");
                out.println("<button type='submit'>→ " + toggle + "</button>");
                out.println("</form>");
                out.println("</td>");
                out.println("</tr>");
            }
            out.println("</tbody></table>");
        }
        out.println("</body></html>");
    }
}
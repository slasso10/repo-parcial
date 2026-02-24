package Versiones;


import java.io.IOException;

import org.springframework.context.ApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import co.icesi.service.DeviceService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * SERVLET 2: Actualizar estado de un dispositivo (ACTIVE / INACTIVE).
 * POST /update-status
 *
 * Recibe: id (Integer) + status (String: "ACTIVE" o "INACTIVE")
 * Redirige a la lista después de actualizar.
 */
@WebServlet(name = "updateStatusServlet", value = "/update-status")
public class UpdateStatusServlet extends HttpServlet {

    private DeviceService service;

    @Override
    public void init() throws ServletException {
        ApplicationContext context =
            WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
        service = context.getBean(DeviceService.class);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam     = req.getParameter("id");
        String statusParam = req.getParameter("status");

        try {
            Integer id = Integer.parseInt(idParam);
            // El service valida que el estado sea ACTIVE o INACTIVE
            service.updateStatus(id, statusParam);
            resp.sendRedirect("devices");

        } catch (Exception e) {
            resp.sendRedirect("devices?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));
        }
    }
}
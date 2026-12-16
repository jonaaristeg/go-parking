import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class InsertSuggestion extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        // Asegúrate de que ConnectionUtils esté en tu proyecto
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");
        PrintWriter toClient = res.getWriter();

        // Recuperamos el parámetro firstName para saber si mostrar el formulario o procesar datos
        String firstName = req.getParameter("firstName");

        if (firstName == null || firstName.trim().isEmpty()) {
            // Caso 1: No hay datos, mostramos el formulario vacío
            renderForm(toClient);
        } else {
            // Caso 2: El formulario ha sido enviado, procesamos la inserción
            String lastName = req.getParameter("lastName");
            String email    = req.getParameter("email");
            String phone    = req.getParameter("phone");
            String isUser   = req.getParameter("isUser");
            String message  = req.getParameter("message");

            try {
                String sql = "INSERT INTO Suggestions (First_Name, Last_Name, Email, Phone, Is_User, Message) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setString(1, firstName);
                stmt.setString(2, lastName);
                stmt.setString(3, email);
                stmt.setString(4, phone);
                stmt.setString(5, isUser);
                stmt.setString(6, message);
                
                stmt.executeUpdate();
                stmt.close();
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Tras insertar, redirigimos a la página de éxito
            res.sendRedirect("suggestion_success.html");
        }
    }

    private void renderForm(PrintWriter out) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head><meta charset='UTF-8'>");
        out.println("<title>Suggestions</title>");
        out.println("<link rel='stylesheet' href='style.css'></head>");
        out.println("<body><div class='mobile-container no-header'>");

		out.println("<h2>SUGGESTIONS</h2>");

        out.println("<form action='InsertSuggestion' method='GET'>");

        out.println("<div class='form-group'><label>First Name:</label>");
        out.println("<input type='text' name='firstName' required></div>");

        out.println("<div class='form-group'><label>Last Name:</label>");
        out.println("<input type='text' name='lastName' required></div>");

        out.println("<div class='form-group'><label>Email:</label>");
        out.println("<input type='email' name='email' required></div>");

        out.println("<div class='form-group'><label>Phone:</label>");
        out.println("<input type='text' name='phone'></div>");

        out.println("<div class='form-group'><label>Are you a user?</label>");
        out.println("<select name='isUser'>");
        out.println("<option value='yes'>Yes</option>");
        out.println("<option value='no'>No</option>");
        out.println("</select></div>");

        out.println("<div class='form-group'><label>Message:</label>");
        out.println("<textarea name='message' required></textarea></div>");

        out.println("<button type='submit' class='btn-white'>Submit</button>");
        out.println("</form>");

        out.println("<div class='bottom-nav'>");
        // Botón para volver atrás usando el historial del navegador
        out.println("<a href='javascript:history.back()' class='btn-white'>BACK</a>");
        out.println("</div>");

        out.println("</div></body></html>");
    }
}
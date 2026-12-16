import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.Connection;

public class ClientProfileUpdateConfirmation extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // Tildes y caracteres en español
        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");

        PrintWriter toClient = res.getWriter();

        String First_Name_Home = req.getParameter("First_Name_Home");
        String Id_User = req.getParameter("Id_User");

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>Modification Confirmed</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("</head>");
        toClient.println("<body>");

        toClient.println("<div class='mobile-container'>");
        toClient.println("<div class='header'>");
        toClient.println("<img src='logo.png' alt='Logo GOParking'>");
        toClient.println("</div>");
        toClient.println("<h2>MODIFICATION CONFIRMED</h2>");

        toClient.println("<p>Your data has been updated successfully.</p>");

        toClient.println("<div class='menu-buttons'>");
        toClient.println("<a href='ClientHome?First_Name=" + First_Name_Home + "&Id_User=" + Id_User + "' class='btn-white'>BACK</a>");
        toClient.println("</div>");

        toClient.println("</div>");

        toClient.println("</body>");
        toClient.println("</html>");
        toClient.close();
    }
}
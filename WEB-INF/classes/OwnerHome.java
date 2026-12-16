import java.io.*;
import java.net.URLEncoder;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.Connection;

public class OwnerHome extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");

        PrintWriter toClient = res.getWriter();

        String First_Name = req.getParameter("First_Name");
        String Id_User = req.getParameter("Id_User");

        if (First_Name == null) {
            First_Name = "";
        }
        if (Id_User == null) {
            Id_User = "";
        }

        String encodedFirstName = URLEncoder.encode(First_Name, "UTF-8"); // Convierte el nombre ne una forma segura para la URL, no errores de espacios, tildes

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>Owner Home</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("</head>");
        toClient.println("<body>");

        toClient.println("<div class='mobile-container'>");

        toClient.println("<div class='header'>");

        toClient.println("<div class='header-left'>");
        toClient.println("<img src='logo.png' alt='Logo GOParking'>");
        toClient.println("<span class='app-name'>goParking</span>");
        toClient.println("</div>");

        toClient.println("<div class='header-right'>");
        toClient.println("<a href='login.html' class='logout-btn'>Log Out</a>");
        toClient.println("</div>");

        toClient.println("</div>");

        /* CONTENIDO */
        toClient.println("<div class='welcome-row'>");
        toClient.println("<h2>Welcome to your Parking <span class='client-name-inline'><u>" 
                + escapeHtml(First_Name) + "</u></span></h2>"); // <u> significa subrayado // escapeHtml, se define abajo, para que no haya error
        toClient.println("</div>");

        toClient.println("<div class='menu-buttons owner-grid'>");

        toClient.println("<a href='OwnerProfile?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>Profile</a>");
        toClient.println("<a href='OwnerHistory?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>History</a>");
        toClient.println("<a href='OwnerStatistics?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>Statistics</a>");
        toClient.println("<a href='OwnerIssues?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>Issues</a>");

        toClient.println("</div>");

        toClient.println("</div>");

        toClient.println("</body>");
        toClient.println("</html>");
        toClient.close();
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }

        String result = text;
        result = result.replace("&", "&amp;");
        result = result.replace("<", "&lt;");
        result = result.replace(">", "&gt;");
        result = result.replace("\"", "&quot;");
        result = result.replace("'", "&#39;");
        return result;
    }
}
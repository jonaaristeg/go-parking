import java.io.*;
import java.net.URLEncoder;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class AdminHome extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");
        PrintWriter toClient = res.getWriter();

        String First_Name = req.getParameter("First_Name");
        String Id_User    = req.getParameter("Id_User");

        if (First_Name == null) First_Name = "Admin";
        String encodedFirstName = URLEncoder.encode(First_Name, "UTF-8");

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>Admin Home</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("</head>");
        toClient.println("<body>");
        toClient.println("<div class='mobile-container'>");
        toClient.println("<div class='header'><img src='logo.png' alt='Logo GOParking'></div>");
        toClient.println("<div class='welcome-row'><h2>Welcome</h2><h2 class='client-name-inline'><u>" + First_Name + "</u></h2></div>");
        toClient.println("<div class='menu-buttons'>");
        toClient.println("<a href='UpdateBookingStatus?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>Update Booking Status</a>");
        toClient.println("</div>");
        toClient.println("</div>");
        toClient.println("</body>");
        toClient.println("</html>");
    }
}
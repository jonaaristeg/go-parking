import java.io.*;
import java.net.URLEncoder;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class ClientHome extends HttpServlet {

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

        String First_Name = "User";
		String Id_User = req.getParameter("Id_User");

		if (Id_User == null) {
			Id_User = "";
		}

		try {
			PreparedStatement ps = connection.prepareStatement(
				"SELECT First_name FROM Users WHERE Id_User = ?"
			);

			ps.setInt(1, Integer.parseInt(Id_User));
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				First_Name = rs.getString("First_name");
			}

			rs.close();
			ps.close();

		} catch (Exception e) {
			First_Name = "User";
		}

        String encodedFirstName = URLEncoder.encode(First_Name, "UTF-8");

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>Client Home</title>");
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

        toClient.println("<div class='welcome-row'>");
        toClient.println("<h2>Welcome <span class='client-name-inline'><u>" + escapeHtml(First_Name) + "</u></span></h2>");
        toClient.println("</div>");

        toClient.println("<div class='menu-buttons'>");

        toClient.println("<a href='ClientProfile?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>Profile</a>");
        toClient.println("<a href='BookPage?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>Book Parking</a>");
        toClient.println("<a href='ActiveBookings?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>Active Bookings</a>");
        toClient.println("<a href='HistoryClient?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>Booking History</a>");
        toClient.println("<a href='Issues?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>Issues</a>");
        toClient.println("<a href='InsertSuggestion?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='menu-card'>Suggestions</a>");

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
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.Connection;

public class OwnerProfileUpdateConfirmation extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // Configuración de codificación para prevenir caracteres raros
        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");

        PrintWriter toClient = res.getWriter();

        String First_Name = req.getParameter("First_Name");
        String Id_User = req.getParameter("Id_User");

        String oldParking_name = req.getParameter("oldParking_name");
        String newParking_name = req.getParameter("newParking_name");
        String oldAddress = req.getParameter("oldAddress");
        String newAddress = req.getParameter("newAddress");
        String oldTotal_Spaces = req.getParameter("oldTotal_Spaces");
        String newTotal_Spaces = req.getParameter("newTotal_Spaces");
        String oldEV_Places = req.getParameter("oldEV_Places");
        String newEV_Places = req.getParameter("newEV_Places");
        String oldAccessible_Places = req.getParameter("oldAccessible_Places");
        String newAccessible_Places = req.getParameter("newAccessible_Places");
        String oldPrice_Per_Hour = req.getParameter("oldPrice_Per_Hour");
        String newPrice_Per_Hour = req.getParameter("newPrice_Per_Hour");
        String oldContact_phone = req.getParameter("oldContact_phone");
        String newContact_phone = req.getParameter("newContact_phone");

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");

        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        toClient.println("<title>Modification Confirmed</title>");
        toClient.println("<link rel='stylesheet' href='style.css?v=2'>");
        toClient.println("</head>");

        toClient.println("<body>");

        toClient.println("<div class='mobile-container'>");

        toClient.println("<div class='header'>");
        toClient.println("<img src='logo.png'>");
        toClient.println("</div>");

        toClient.println("<h2>MODIFICATION CONFIRMED</h2>");
        toClient.println("<p>Your parking data has been updated successfully.</p>");

        boolean hasChanges = false;
        StringBuilder changesHtml = new StringBuilder();

        if (oldParking_name != null && newParking_name != null) {
            hasChanges = true;
            changesHtml.append(buildChangeItem("Parking Name", oldParking_name, newParking_name));
        }

        if (oldAddress != null && newAddress != null) {
            hasChanges = true;
            changesHtml.append(buildChangeItem("Address", oldAddress, newAddress));
        }

        if (oldTotal_Spaces != null && newTotal_Spaces != null) {
            hasChanges = true;
            changesHtml.append(buildChangeItem("Total Spaces", oldTotal_Spaces, newTotal_Spaces));
        }

        if (oldEV_Places != null && newEV_Places != null) {
            hasChanges = true;
            changesHtml.append(buildChangeItem("EV Places", oldEV_Places, newEV_Places));
        }

        if (oldAccessible_Places != null && newAccessible_Places != null) {
            hasChanges = true;
            changesHtml.append(buildChangeItem("Accessible Places", oldAccessible_Places, newAccessible_Places));
        }

        if (oldPrice_Per_Hour != null && newPrice_Per_Hour != null) {
            hasChanges = true;
            changesHtml.append(buildChangeItem("Price Per Hour", oldPrice_Per_Hour + "&euro;", newPrice_Per_Hour + "&euro;"));
        }

        if (oldContact_phone != null && newContact_phone != null) {
            hasChanges = true;
            changesHtml.append(buildChangeItem("Contact Phone", oldContact_phone, newContact_phone));
        }

        if (hasChanges) {
            toClient.println("<div class='changes-container'>");
            toClient.println("<div class='changes-title'>Changes Made</div>");
            toClient.println(changesHtml.toString());
            toClient.println("</div>");
        }

        toClient.println("<div class='confirmation-back'>");
        toClient.println("<a href='OwnerHome?First_Name=" + First_Name + "&Id_User=" + Id_User + "' class='btn-white'>BACK</a>");
        toClient.println("</div>");

        toClient.println("</div>");

        toClient.println("</body>");
        toClient.println("</html>");

        toClient.close();
    }

    private String buildChangeItem(String label, String oldValue, String newValue) {
        return "<div class='change-item'>" +
                "<div class='change-label'>" + label + "</div>" +
                "<div class='change-values'>" +
                "<span class='old-value'>" + oldValue + "</span>" +
                "<span class='arrow'>&rarr;</span>" +
                "<span class='new-value'>" + newValue + "</span>" +
                "</div></div>";
    }
}
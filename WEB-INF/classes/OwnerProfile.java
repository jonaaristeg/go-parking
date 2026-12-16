import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.Connection;

public class OwnerProfile extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // Configuración de codificación para evitar caracteres raros
        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");

        PrintWriter toClient = res.getWriter();

        String Id_User = req.getParameter("Id_User");
        String First_Name = req.getParameter("First_Name");

        ParkingData parking = ParkingData.getParkingByUserId(connection, Id_User);

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        toClient.println("<title>Profile</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");

        // Script unificado: habilita inputs y cambia visibilidad de botones
        toClient.println("<script>");
        toClient.println("function enableEdit() {");
        toClient.println("  var inputs = document.getElementsByClassName('editable');");
        toClient.println("  for(var i=0; i<inputs.length; i++) { ");
        toClient.println("    inputs[i].readOnly = false; ");
        toClient.println("    inputs[i].style.background = '#fff'; ");
        toClient.println("    inputs[i].style.borderColor = 'rgba(47,93,98,0.35)'; ");
        toClient.println("  }");
        toClient.println("  document.getElementById('editBtn').style.display = 'none';");
        toClient.println("  document.getElementById('saveBtn').style.display = 'inline-block';");
        toClient.println("}");
        toClient.println("</script>");

        toClient.println("</head>");
        toClient.println("<body>");

        toClient.println("<div class='mobile-container'>");
        toClient.println("<h2 class='profile-title'>PROFILE</h2>");

        if (parking != null) {
            toClient.println("<form action='OwnerProfileUpdate' method='GET'>");

            toClient.println("<input type='hidden' name='Id_User' value='" + parking.Id_User + "'>");
            toClient.println("<input type='hidden' name='Id_parking' value='" + parking.Id_parking + "'>");
            toClient.println("<input type='hidden' name='First_Name' value='" + (First_Name != null ? First_Name : "") + "'>");

            /*
             * Parking name
             */
            toClient.println("<div class='form-group'>");
            toClient.println("<label>Parking name:</label>");
            toClient.println("<input type='text' name='Parking_name' value='" + (parking.Parking_name != null ? parking.Parking_name : "") + "' class='editable' readonly>");
            toClient.println("</div>");

            /*
             * Address
             */
            toClient.println("<div class='form-group'>");
            toClient.println("<label>Address:</label>");
            toClient.println("<input type='text' name='Address' value='" + (parking.Address != null ? parking.Address : "") + "' class='editable' readonly>");
            toClient.println("</div>");

            /*
             * Total places
             */
            toClient.println("<div class='form-group'>");
            toClient.println("<label>Total places:</label>");
            toClient.println("<input type='text' name='Total_Spaces' value='" + parking.Total_Spaces + "' class='editable' readonly>");
            toClient.println("</div>");

            /*
             * EV places
             */
            toClient.println("<div class='form-group'>");
            toClient.println("<label>EV places:</label>");
            toClient.println("<input type='text' name='EV_Places' value='" + (parking.EV_Places != null ? parking.EV_Places : "") + "' class='editable' readonly>");
            toClient.println("</div>");

            /*
             * Accessible places
             */
            toClient.println("<div class='form-group'>");
            toClient.println("<label>Accessible places:</label>");
            toClient.println("<input type='text' name='Accessible_Places' value='" + (parking.Accessible_Places != null ? parking.Accessible_Places : "") + "' class='editable' readonly>");
            toClient.println("</div>");

            /*
             * Price per hour
             */
            toClient.println("<div class='form-group'>");
            toClient.println("<label>Price per hour:</label>");
            toClient.println("<input type='text' name='Price_Per_Hour' value='" + parking.Price_Per_Hour + "' class='editable' readonly>");
            toClient.println("</div>");

            /*
             * Contact phone
             */
            toClient.println("<div class='form-group'>");
            toClient.println("<label>Contact phone:</label>");
            toClient.println("<input type='text' name='Contact_phone' value='" + (parking.Contact_phone != null ? parking.Contact_phone : "") + "' class='editable' readonly>");
            toClient.println("</div>");

            toClient.println("<div class='profile-buttons'>");

            // Botón Editar visible al inicio
            toClient.println("<button type='button' id='editBtn' onclick='enableEdit()' class='btn-white'>Edit Info</button>");

            // Botón volver siempre visible
            toClient.println("<a href='OwnerHome?First_Name=" + First_Name + "&Id_User=" + Id_User + "' class='btn-white'>Back</a>");

            // Botón guardar oculto al inicio
            toClient.println("<button type='submit' id='saveBtn' class='btn-white profile-save-btn' style='display: none; background:#2ecc71; color:white;'>Save Changes</button>");

            toClient.println("</div>");
            toClient.println("</form>");
        }

        toClient.println("</div>");
        toClient.println("</body>");
        toClient.println("</html>");
    }
}
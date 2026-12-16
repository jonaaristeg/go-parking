import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.Connection;
import java.net.URLEncoder;

public class OwnerProfileUpdate extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String Id_User = req.getParameter("Id_User");
        String Id_parking = req.getParameter("Id_parking");
        String First_Name = req.getParameter("First_Name");

        String Parking_name = req.getParameter("Parking_name");
        String Address = req.getParameter("Address");
        String Total_Spaces = req.getParameter("Total_Spaces");
        String EV_Places = req.getParameter("EV_Places");
        String Accessible_Places = req.getParameter("Accessible_Places");
        String Price_Per_Hour = req.getParameter("Price_Per_Hour");
        String Contact_phone = req.getParameter("Contact_phone");

        System.out.println("=== OWNER PROFILE UPDATE ===");
        System.out.println("Id_User = " + Id_User);
        System.out.println("Id_parking = " + Id_parking);
        System.out.println("First_Name = " + First_Name);
        System.out.println("Parking_name = " + Parking_name);
        System.out.println("Address = " + Address);
        System.out.println("Total_Spaces = " + Total_Spaces);
        System.out.println("EV_Places = " + EV_Places);
        System.out.println("Accessible_Places = " + Accessible_Places);
        System.out.println("Price_Per_Hour = " + Price_Per_Hour);
        System.out.println("Contact_phone = " + Contact_phone);

        // 1) Leer datos antiguos antes de actualizar
        ParkingData oldParking = ParkingData.getParkingByUserId(connection, Id_User);

        // 2) Actualizar
        ParkingData.updateParking(connection, Id_parking, Parking_name, Address,
                Total_Spaces, EV_Places, Accessible_Places, Price_Per_Hour, Contact_phone);

        // 3) Construir URL con solo los cambios
        String redirectURL = "OwnerProfileUpdateConfirmation?Id_User=" + URLEncoder.encode(Id_User, "UTF-8")
                + "&First_Name=" + URLEncoder.encode(First_Name, "UTF-8");

        if (oldParking != null) {
            if (!equalsValue(oldParking.Parking_name, Parking_name)) { //equalsValue se define abajo
                redirectURL += "&oldParking_name=" + URLEncoder.encode(oldParking.Parking_name, "UTF-8");
                redirectURL += "&newParking_name=" + URLEncoder.encode(Parking_name, "UTF-8");
            }

            if (!equalsValue(oldParking.Address, Address)) {
                redirectURL += "&oldAddress=" + URLEncoder.encode(oldParking.Address, "UTF-8");
                redirectURL += "&newAddress=" + URLEncoder.encode(Address, "UTF-8");
            }

            if (oldParking.Total_Spaces != Integer.parseInt(Total_Spaces)) {
                redirectURL += "&oldTotal_Spaces=" + URLEncoder.encode(String.valueOf(oldParking.Total_Spaces), "UTF-8");
                redirectURL += "&newTotal_Spaces=" + URLEncoder.encode(Total_Spaces, "UTF-8");
            }

            if (!equalsValue(oldParking.EV_Places, EV_Places)) {
                redirectURL += "&oldEV_Places=" + URLEncoder.encode(oldParking.EV_Places, "UTF-8");
                redirectURL += "&newEV_Places=" + URLEncoder.encode(EV_Places, "UTF-8");
            }

            if (!equalsValue(oldParking.Accessible_Places, Accessible_Places)) {
                redirectURL += "&oldAccessible_Places=" + URLEncoder.encode(oldParking.Accessible_Places, "UTF-8");
                redirectURL += "&newAccessible_Places=" + URLEncoder.encode(Accessible_Places, "UTF-8");
            }

            if (oldParking.Price_Per_Hour != Double.parseDouble(Price_Per_Hour)) {
                redirectURL += "&oldPrice_Per_Hour=" + URLEncoder.encode(String.valueOf(oldParking.Price_Per_Hour), "UTF-8");
                redirectURL += "&newPrice_Per_Hour=" + URLEncoder.encode(Price_Per_Hour, "UTF-8");
            }

            if (!equalsValue(oldParking.Contact_phone, Contact_phone)) {
                redirectURL += "&oldContact_phone=" + URLEncoder.encode(oldParking.Contact_phone, "UTF-8");
                redirectURL += "&newContact_phone=" + URLEncoder.encode(Contact_phone, "UTF-8");
            }
        }

        res.sendRedirect(redirectURL);
    }

    private boolean equalsValue(String oldValue, String newValue) {
        if (oldValue == null && newValue == null) return true;
        if (oldValue == null || newValue == null) return false;
        return oldValue.equals(newValue);
    }
}
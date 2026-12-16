import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class ConfirmBookingAjax extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("application/json; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");

        PrintWriter out = res.getWriter();

        try {
            String idUser        = req.getParameter("Id_User");
            String licensePlate  = req.getParameter("License_Plate");
            String idSpace       = req.getParameter("Id_Space");
            String idParking     = req.getParameter("Id_Parking");
            String startDate     = req.getParameter("startDate");
            String startTime     = req.getParameter("startTime");
            String endTime       = req.getParameter("endTime");
            String paymentMethod = req.getParameter("paymentMethod");
            String totalPriceStr = req.getParameter("totalPrice");

            // 1. Obtener ID del vehículo
            int idVehicle = 0;
            PreparedStatement psV = connection.prepareStatement("SELECT Id_vehicle FROM Vehicles WHERE License_Plate = ?");
            psV.setString(1, licensePlate);
            ResultSet rsV = psV.executeQuery();
            if(rsV.next()) idVehicle = rsV.getInt("Id_vehicle");
            rsV.close(); psV.close();

            // 2. Insertar Reserva
            String startDT = startDate + " " + startTime + ":00";
            String endDT   = startDate + " " + endTime + ":00";

            String sqlIn = "INSERT INTO Bookings (Id_User, Id_vehicle, Id_parking, Id_Space, Start_Time, End_Time, Status, Payment_Method, Total_Price) VALUES (?,?,?,?,?,?,'Active',?,?)";

            PreparedStatement psIn = connection.prepareStatement(sqlIn);
            psIn.setInt(1, Integer.parseInt(idUser));
            psIn.setInt(2, idVehicle);
            psIn.setInt(3, Integer.parseInt(idParking));
            psIn.setInt(4, Integer.parseInt(idSpace));
            psIn.setString(5, startDT);
            psIn.setString(6, endDT);
            psIn.setString(7, paymentMethod);
            psIn.setDouble(8, Double.parseDouble(totalPriceStr));

            psIn.executeUpdate();
            psIn.close();

            out.print("{\"ok\": true}");

        } catch (Exception e) {
            out.print("{\"ok\": false, \"message\": \"" + e.getMessage().replace("\"", "'") + "\"}");
        }
    }
}
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.net.URLEncoder;

public class ConfirmBooking extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");
        PrintWriter toClient = res.getWriter();

        String idUser = req.getParameter("Id_User");
        String licensePlate = req.getParameter("License_Plate");
        String idSpace = req.getParameter("Id_Space");
        String idParking = req.getParameter("Id_Parking");
        String startDate = req.getParameter("startDate");
        String startTime = req.getParameter("startTime");
        String endTime = req.getParameter("endTime");
        String paymentMethod = req.getParameter("paymentMethod");
        String totalPriceStr = req.getParameter("totalPrice");

        try {
            // 1. Get data for the summary
            int idVehicle = 0;
            String firstName = "User";
            String spaceNum = "";
            String parkingName = "";

            // Queries
            PreparedStatement psV = connection.prepareStatement("SELECT Id_vehicle FROM Vehicles WHERE License_Plate = ?");
            psV.setString(1, licensePlate);
            ResultSet rsV = psV.executeQuery();
            if(rsV.next()) idVehicle = rsV.getInt("Id_vehicle");

            PreparedStatement psU = connection.prepareStatement("SELECT First_name FROM Users WHERE Id_User = ?");
            psU.setInt(1, Integer.parseInt(idUser));
            ResultSet rsU = psU.executeQuery();
            if(rsU.next()) firstName = rsU.getString("First_name");

            PreparedStatement psS = connection.prepareStatement("SELECT Space_Number FROM Spaces WHERE Id_Space = ?");
            psS.setInt(1, Integer.parseInt(idSpace));
            ResultSet rsS = psS.executeQuery();
            if(rsS.next()) spaceNum = rsS.getString("Space_Number");

            PreparedStatement psP = connection.prepareStatement("SELECT Parking_name FROM Parkings WHERE Id_parking = ?");
            psP.setInt(1, Integer.parseInt(idParking));
            ResultSet rsP = psP.executeQuery();
            if(rsP.next()) parkingName = rsP.getString("Parking_name");

            // 2. INSERT BOOKING
            String startDT = startDate + " " + startTime + ":00";
            String endDT = startDate + " " + endTime + ":00";
            String sqlIn = "INSERT INTO Bookings (Id_User, Id_vehicle, Id_parking, Id_Space, Start_Time, End_Time, Status, Payment_Method, Total_Price) VALUES (?,?,?,?,?,?,'Active',?,?)";
            
            double priceDouble = Double.parseDouble(totalPriceStr);
            
            PreparedStatement psIn = connection.prepareStatement(sqlIn);
            psIn.setInt(1, Integer.parseInt(idUser));
            psIn.setInt(2, idVehicle);
            psIn.setInt(3, Integer.parseInt(idParking));
            psIn.setInt(4, Integer.parseInt(idSpace));
            psIn.setString(5, startDT);
            psIn.setString(6, endDT);
            psIn.setString(7, paymentMethod);
            psIn.setDouble(8, priceDouble); // La base de datos siempre recibe punto
            psIn.executeUpdate();

            // Formatear precio con coma para la vista
            String priceWithComma = String.format("%.2f", priceDouble).replace('.', ',');

            // 3. DETAILED CONFIRMATION SCREEN
            toClient.println("<html><head><link rel='stylesheet' href='style.css'></head><body>");
            toClient.println("<div class='mobile-container' style='text-align:center;'>");
            toClient.println("<h2 style='color:#2ecc71;'>Booking Confirmed!</h2>");
            
            toClient.println("<div style='background:white; padding:20px; border-radius:10px; color:black; text-align:left; border:2px solid #2ecc71; margin-top:20px;'>");
            toClient.println("<p><b>Parking:</b> " + parkingName + "</p>");
            toClient.println("<p><b>Vehicle:</b> " + licensePlate + "</p>");
            toClient.println("<p><b>Space:</b> <span style='font-size:1.2em; font-weight:bold;'>" + spaceNum + "</span></p>");
            toClient.println("<hr>");
            toClient.println("<p><b>Date:</b> " + startDate + "</p>");
            toClient.println("<p><b>Schedule:</b> " + startTime + " - " + endTime + "</p>");
            toClient.println("<p><b>Total Price (Euros):</b> " + priceWithComma + "</p>");
            toClient.println("</div>");
            
            String encodedName = URLEncoder.encode(firstName, "UTF-8");
            toClient.println("<br><a href='ClientHome?Id_User=" + idUser + "&First_Name=" + encodedName + "' class='btn-white'>Back to Home</a>");
            toClient.println("</div></body></html>");

        } catch (Exception e) { 
            toClient.println("<html><body><p>Error: " + e.getMessage() + "</p></body></html>"); 
        }
    }
}
import java.io.*;
import java.net.URLEncoder;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class UpdateBooking extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String ajax = req.getParameter("ajax");
        String idBooking = req.getParameter("Id_Booking");
        String idUser = req.getParameter("Id_User");
        String firstName = req.getParameter("First_Name");

        String startDate = req.getParameter("startDate");
        String startTime = req.getParameter("startTime");
        String endDate = req.getParameter("endDate");
        String endTime = req.getParameter("endTime");

        boolean ok = false;
        String message = "Booking could not be updated.";
        double totalPrice = 0.0;

        String startDT = startDate + " " + startTime + ":00";
        String endDT = endDate + " " + endTime + ":00";

        try {
            int idSpace = 0;
            int idParking = 0;
            String status = "";

            PreparedStatement psData = connection.prepareStatement(
                "SELECT Id_Space, Id_parking, Status FROM Bookings WHERE Id_Booking=?"
            );
            psData.setInt(1, Integer.parseInt(idBooking));
            ResultSet rsData = psData.executeQuery();

            if (rsData.next()) {
                idSpace = rsData.getInt("Id_Space");
                idParking = rsData.getInt("Id_parking");
                status = rsData.getString("Status");
            }

            rsData.close();
            psData.close();

            if (!"Active".equalsIgnoreCase(status)) {
                message = "Only active bookings can be updated.";
            } else {
                PreparedStatement psCheck = connection.prepareStatement(
                    "SELECT COUNT(*) FROM Bookings " +
                    "WHERE Id_Space=? AND Id_Booking<>? " +
                    "AND Status='Active' " +
                    "AND Start_Time < ? AND End_Time > ?"
                );

                psCheck.setInt(1, idSpace);
                psCheck.setInt(2, Integer.parseInt(idBooking));
                psCheck.setString(3, endDT);
                psCheck.setString(4, startDT);

                ResultSet rsCheck = psCheck.executeQuery();

                int conflicts = 0;
                if (rsCheck.next()) {
                    conflicts = rsCheck.getInt(1);
                }

                rsCheck.close();
                psCheck.close();

                if (conflicts > 0) {
                    message = "This space is not available for the selected time.";
                } else {
                    int totalHours = calculateHours(startDate, startTime, endDate, endTime);

                    PreparedStatement psPrice = connection.prepareStatement(
                        "SELECT Price_Per_Hour FROM Parkings WHERE Id_parking=?"
                    );
                    psPrice.setInt(1, idParking);

                    ResultSet rsPrice = psPrice.executeQuery();

                    double pricePerHour = 0.0;
                    if (rsPrice.next()) {
                        pricePerHour = rsPrice.getDouble("Price_Per_Hour");
                    }

                    rsPrice.close();
                    psPrice.close();

                    totalPrice = pricePerHour * totalHours;

                    PreparedStatement psUpdate = connection.prepareStatement(
                        "UPDATE Bookings SET Start_Time=?, End_Time=?, Total_Price=? WHERE Id_Booking=?"
                    );

                    psUpdate.setString(1, startDT);
                    psUpdate.setString(2, endDT);
                    psUpdate.setDouble(3, totalPrice);
                    psUpdate.setInt(4, Integer.parseInt(idBooking));

                    psUpdate.executeUpdate();
                    psUpdate.close();

                    ok = true;
                    message = "Booking updated successfully.";
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            message = "Error updating booking.";
        }

        if ("true".equals(ajax)) {
            res.setContentType("application/json; charset=UTF-8");
            PrintWriter out = res.getWriter();

            String formattedPrice = String.format("%.2f", totalPrice).replace('.', ',') + " &euro;";

            out.println("{");
            out.println("\"ok\":" + ok + ",");
            out.println("\"message\":\"" + escapeJson(message) + "\",");
            out.println("\"idBooking\":\"" + escapeJson(idBooking) + "\",");
            out.println("\"startTime\":\"" + escapeJson(startDT) + "\",");
            out.println("\"endTime\":\"" + escapeJson(endDT) + "\",");
            out.println("\"totalPrice\":\"" + escapeJson(formattedPrice) + "\"");
            out.println("}");

            out.close();
        } else {
            String encodedFirstName = URLEncoder.encode(firstName, "UTF-8");
            String encodedIdUser = URLEncoder.encode(idUser, "UTF-8");
            res.sendRedirect("ActiveBookings?First_Name=" + encodedFirstName + "&Id_User=" + encodedIdUser);
        }
    }

    private int calculateHours(String startDate, String startTime, String endDate, String endTime) {
        int startH = Integer.parseInt(startTime.substring(0, 2));
        int endH = Integer.parseInt(endTime.substring(0, 2));

        int totalHours;

        if (startDate.equals(endDate)) {
            if (endH <= startH) {
                endH += 24;
            }
            totalHours = endH - startH;
        } else {
            totalHours = (24 - startH) + endH;
        }

        if (totalHours <= 0) {
            totalHours = 1;
        }

        return totalHours;
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "");
    }
}
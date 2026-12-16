import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class UpdateBookingForm extends HttpServlet {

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

        String idBooking = req.getParameter("Id_Booking");
        String idUser = req.getParameter("Id_User");
        String firstName = req.getParameter("First_Name");

        if (idBooking == null) idBooking = "";
        if (idUser == null) idUser = "";
        if (firstName == null) firstName = "";

        String startDate = "";
        String startTime = "";
        String endDate = "";
        String endTime = "";

        try {
            PreparedStatement stmt = connection.prepareStatement(
                "SELECT Start_Time, End_Time FROM Bookings WHERE Id_Booking=?"
            );

            stmt.setInt(1, Integer.parseInt(idBooking));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String startTimeDB = rs.getString("Start_Time");
                String endTimeDB = rs.getString("End_Time");

                String[] startParts = startTimeDB.split(" ");
                startDate = startParts[0];
                startTime = startParts[1].substring(0, 5);

                String[] endParts = endTimeDB.split(" ");
                endDate = endParts[0];
                endTime = endParts[1].substring(0, 5);
            }

            rs.close();
            stmt.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        if ("true".equals(req.getParameter("ajax"))) {
            printAjaxForm(toClient, idBooking, idUser, firstName, startDate, startTime, endDate, endTime);
        } else {
            printFullPage(toClient, idBooking, idUser, firstName, startDate, startTime, endDate, endTime);
        }

        toClient.close();
    }

    private void printAjaxForm(PrintWriter toClient, String idBooking, String idUser, String firstName,
                               String startDate, String startTime, String endDate, String endTime) {

        toClient.println("<h2 style='margin-top:0;'>UPDATE BOOKING</h2>");

        toClient.println("<form id='updateBookingAjaxForm' onsubmit='submitUpdateBooking(event)'>");

        toClient.println("<input type='hidden' name='ajax' value='true'>");
        toClient.println("<input type='hidden' name='Id_Booking' value='" + escapeHtml(idBooking) + "'>");
        toClient.println("<input type='hidden' name='Id_User' value='" + escapeHtml(idUser) + "'>");
        toClient.println("<input type='hidden' name='First_Name' value='" + escapeHtml(firstName) + "'>");

        toClient.println("<div class='form-group'><label>New start date:</label><input type='date' name='startDate' value='" + escapeHtml(startDate) + "' required></div>");
        toClient.println("<div class='form-group'><label>New start time:</label><input type='time' name='startTime' value='" + escapeHtml(startTime) + "' required></div>");
        toClient.println("<div class='form-group'><label>New end date:</label><input type='date' name='endDate' value='" + escapeHtml(endDate) + "' required></div>");
        toClient.println("<div class='form-group'><label>New end time:</label><input type='time' name='endTime' value='" + escapeHtml(endTime) + "' required></div>");

        toClient.println("<div style='display:flex; justify-content:flex-end; gap:15px; margin-top:25px;'>");
        toClient.println("<button type='button' class='btn-white' onclick='closeUpdateModal()'>Back</button>");
        toClient.println("<button type='submit' class='btn-confirm'>Confirm update</button>");
        toClient.println("</div>");

        toClient.println("</form>");
    }

    private void printFullPage(PrintWriter toClient, String idBooking, String idUser, String firstName,
                               String startDate, String startTime, String endDate, String endTime) {

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>Update Booking</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("</head>");
        toClient.println("<body>");
        toClient.println("<div class='mobile-container no-header'>");

        printAjaxForm(toClient, idBooking, idUser, firstName, startDate, startTime, endDate, endTime);

        toClient.println("</div>");
        toClient.println("</body>");
        toClient.println("</html>");
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
}
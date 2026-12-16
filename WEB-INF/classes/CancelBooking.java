import java.io.*;
import java.net.URLEncoder;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class CancelBooking extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String idBooking = req.getParameter("Id_Booking");
        String idUser = req.getParameter("Id_User");
        String firstName = req.getParameter("First_Name");
        String ajax = req.getParameter("ajax");

        if (idUser == null) idUser = "";
        if (firstName == null) firstName = "";

        boolean ok = false;
        String message = "Booking could not be cancelled.";

        try {
            String sql = "UPDATE Bookings SET Status='Cancelled' WHERE Id_Booking=? AND Status='Active'";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(idBooking));

            int rows = stmt.executeUpdate();
            stmt.close();

            if (rows > 0) {
                ok = true;
                message = "Booking cancelled successfully.";
            }

        } catch (Exception e) {
            e.printStackTrace();
            message = "Error cancelling booking.";
        }

        if ("true".equals(ajax)) {
            res.setContentType("application/json; charset=UTF-8");
            PrintWriter out = res.getWriter();

            out.println("{");
            out.println("\"ok\":" + ok + ",");
            out.println("\"message\":\"" + escapeJson(message) + "\"");
            out.println("}");

            out.close();
        } else {
            String encodedFirstName = URLEncoder.encode(firstName, "UTF-8");
            String encodedIdUser = URLEncoder.encode(idUser, "UTF-8");

            res.sendRedirect("ActiveBookings?First_Name=" + encodedFirstName + "&Id_User=" + encodedIdUser);
        }
    }

    private String escapeJson(String text) {
        if (text == null) return "";

        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "");
    }
}
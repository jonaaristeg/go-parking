import java.io.*;
import java.net.URLEncoder;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class SaveRating extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String ajax = req.getParameter("ajax");
        String bookingId = req.getParameter("Id_Booking");
        String idUser = req.getParameter("Id_User");
        String firstName = req.getParameter("First_Name");
        String rating = req.getParameter("Rating");
        String comments = req.getParameter("Comments");

        if (firstName == null) firstName = "";
        if (idUser == null) idUser = "";
        if (comments == null) comments = "";

        boolean ok = false;
        String message = "Rating could not be saved.";

        try {
            PreparedStatement ps = connection.prepareStatement(
                "UPDATE Bookings SET Rating=?, Comments=? WHERE Id_Booking=?"
            );

            ps.setInt(1, Integer.parseInt(rating));
            ps.setString(2, comments);
            ps.setInt(3, Integer.parseInt(bookingId));

            int rows = ps.executeUpdate();
            ps.close();

            if (rows > 0) {
                ok = true;
                message = "Rating saved successfully.";
            }

        } catch (Exception e) {
            e.printStackTrace();
            message = "Error saving rating.";
        }

        if ("true".equals(ajax)) {
            res.setContentType("application/json; charset=UTF-8");
            PrintWriter out = res.getWriter();

            out.println("{");
            out.println("\"ok\":" + ok + ",");
            out.println("\"message\":\"" + escapeJson(message) + "\",");
            out.println("\"idBooking\":\"" + escapeJson(bookingId) + "\",");
            out.println("\"rating\":\"" + escapeJson(rating) + "\"");
            out.println("}");

            out.close();

        } else {
            String encodedFirstName = URLEncoder.encode(firstName, "UTF-8");
            String encodedIdUser = URLEncoder.encode(idUser, "UTF-8");

            res.sendRedirect("HistoryClient?First_Name=" + encodedFirstName + "&Id_User=" + encodedIdUser);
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
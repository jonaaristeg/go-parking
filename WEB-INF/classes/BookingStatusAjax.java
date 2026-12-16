import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class BookingStatusAjax extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setContentType("application/json; charset=UTF-8");
        res.setHeader("Cache-Control", "no-cache");
        PrintWriter out = res.getWriter();

        try {
            int active    = countByStatus("Active");
            int completed = countByStatus("Completed");
            int cancelled = countByStatus("Cancelled");
            int pending   = countPending();

            out.println("{");
            out.println("  \"active\": "    + active    + ",");
            out.println("  \"completed\": " + completed + ",");
            out.println("  \"cancelled\": " + cancelled + ",");
            out.println("  \"pending\": "   + pending);
            out.println("}");

        } catch (Exception e) {
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private int countByStatus(String status) {
        try {
            PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM Bookings WHERE Status = ?");
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) { int c = rs.getInt(1); rs.close(); ps.close(); return c; }
            rs.close(); ps.close();
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    private int countPending() {
        try {
            PreparedStatement ps = connection.prepareStatement(
                "SELECT COUNT(*) FROM Bookings WHERE Status = 'Active' AND End_Time < NOW()");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) { int c = rs.getInt(1); rs.close(); ps.close(); return c; }
            rs.close(); ps.close();
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }
}
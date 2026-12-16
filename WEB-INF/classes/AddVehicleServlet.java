import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class AddVehicleServlet extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String idUser      = req.getParameter("Id_User");
        String plate       = req.getParameter("newPlate");
        String isElectric  = req.getParameter("newElectric")    != null ? "Yes" : "No";
        String isAccessible = req.getParameter("newAccessible") != null ? "Yes" : "No";

        boolean isAjax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));

        try {
            String sql = "INSERT INTO Vehicles (Id_User, License_Plate, Is_Electric, Needs_Accessible_Space) " +
                         "VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setInt(1, Integer.parseInt(idUser));
            pstmt.setString(2, plate);
            pstmt.setString(3, isElectric);
            pstmt.setString(4, isAccessible);

            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();

            if (rowsAffected > 0) {
                if (isAjax) {

                    res.setContentType("application/json; charset=UTF-8");
                    PrintWriter out = res.getWriter();
                    out.println("{");
                    out.println("  \"success\": true,");
                    out.println("  \"plate\": \"" + escapeJson(plate) + "\",");
                    out.println("  \"isElectric\": \"" + isElectric + "\",");
                    out.println("  \"isAccessible\": \"" + isAccessible + "\"");
                    out.println("}");
                    out.close();
                } else {

                    res.sendRedirect("ClientProfile?Id_User=" + idUser);
                }
            } else {
                sendError(res, isAjax, "Could not register the vehicle. Please try again.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getMessage() != null && e.getMessage().contains("Duplicate")) {
                sendError(res, isAjax, "Error: This license plate is already registered.");
            } else {
                sendError(res, isAjax, "Database error: " + (e.getMessage() != null ? e.getMessage() : "unknown"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendError(res, isAjax, "System error: " + (e.getMessage() != null ? e.getMessage() : "unknown"));
        }
    }
    private void sendError(HttpServletResponse res, boolean isAjax, String message) throws IOException {
        if (isAjax) {
            res.setContentType("application/json; charset=UTF-8");
            PrintWriter out = res.getWriter();
            out.println("{\"success\": false, \"error\": \"" + escapeJson(message) + "\"}");
            out.close();
        } else {
            res.setContentType("text/html; charset=UTF-8");
            PrintWriter out = res.getWriter();
            out.println("<script>");
            out.println("alert('" + message.replace("'", "\\'") + "');");
            out.println("window.history.back();");
            out.println("</script>");
        }
    }
    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }
}

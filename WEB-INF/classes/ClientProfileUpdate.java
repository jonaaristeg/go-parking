import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.net.URLEncoder;

public class ClientProfileUpdate extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String idUser = req.getParameter("Id_User");
        boolean isAjax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));

        try {
            PreparedStatement psU = connection.prepareStatement(
                "UPDATE Users SET First_name=?, Last_name=?, DNI=?, Phone_Number=?, Email=? WHERE Id_User=?");
            psU.setString(1, req.getParameter("First_Name"));
            psU.setString(2, req.getParameter("Surname"));
            psU.setString(3, req.getParameter("DNI"));
            psU.setString(4, req.getParameter("Phone_Number"));
            psU.setString(5, req.getParameter("Email"));
            psU.setInt(6, Integer.parseInt(idUser));
            psU.executeUpdate();

            int count = Integer.parseInt(req.getParameter("vehicle_count"));
            for (int i = 1; i <= count; i++) {
                String plate      = req.getParameter("License_Plate_" + i);
                String electric   = (req.getParameter("Is_Electric_" + i)           != null) ? "Yes" : "No";
                String accessible = (req.getParameter("Needs_Accessible_Space_" + i) != null) ? "Yes" : "No";

                PreparedStatement psV = connection.prepareStatement(
                    "UPDATE Vehicles SET Is_Electric=?, Needs_Accessible_Space=? WHERE Id_User=? AND License_plate=?");
                psV.setString(1, electric);
                psV.setString(2, accessible);
                psV.setInt(3, Integer.parseInt(idUser));
                psV.setString(4, plate);
                psV.executeUpdate();
            }

            if (isAjax) {
                res.setContentType("application/json; charset=UTF-8");
                res.getWriter().println("{\"success\": true}");
            } else {
                res.sendRedirect("ClientProfileUpdateConfirmation?Id_User=" + idUser +
                    "&First_Name_Home=" + URLEncoder.encode(req.getParameter("First_Name"), "UTF-8"));
            }

        } catch (Exception e) {
            e.printStackTrace();
            if (isAjax) {
                res.setContentType("application/json; charset=UTF-8");
                res.getWriter().println("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
            } else {
                res.sendRedirect("ClientProfileUpdateConfirmation?Id_User=" + idUser +
                    "&First_Name_Home=" + URLEncoder.encode(req.getParameter("First_Name") != null ? req.getParameter("First_Name") : "", "UTF-8"));
            }
        }
    }
}

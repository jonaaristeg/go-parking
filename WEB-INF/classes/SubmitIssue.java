import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SubmitIssue extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String ajax = req.getParameter("ajax");

        String idUser = req.getParameter("Id_User");
        String firstName = req.getParameter("First_Name");
        String idParking = req.getParameter("Id_Parking");
        String subject = req.getParameter("Subject");
        String description = req.getParameter("Description");

        boolean ok = false;
        String message = "There was a problem saving the issue.";

        try {
            int newIdIssue = 1;

            PreparedStatement psMax = connection.prepareStatement(
                "SELECT MAX(Id_issue) AS MaxIssue FROM Issues"
            );
            ResultSet rsMax = psMax.executeQuery();

            if (rsMax.next()) {
                newIdIssue = rsMax.getInt("MaxIssue") + 1;
            }

            rsMax.close();
            psMax.close();

            String reportDate = new SimpleDateFormat("dd/MM/yyyy H:mm:ss").format(new Date());

            String sqlInsert =
                "INSERT INTO Issues " +
                "(Id_issue, Id_user, Id_parking, Subject, Description, Report_Date, Resolved) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement psInsert = connection.prepareStatement(sqlInsert);
            psInsert.setInt(1, newIdIssue);
            psInsert.setInt(2, Integer.parseInt(idUser));
            psInsert.setInt(3, Integer.parseInt(idParking));
            psInsert.setString(4, subject);
            psInsert.setString(5, description);
            psInsert.setString(6, reportDate);
            psInsert.setBoolean(7, false);

            psInsert.executeUpdate();
            psInsert.close();

            ok = true;
            message = "Your issue has been registered successfully.";

        } catch (Exception e) {
            e.printStackTrace();
            ok = false;
            message = "There was a problem saving the issue.";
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
            if (ok) {
                res.sendRedirect("Issues?First_Name=" + firstName + "&Id_User=" + idUser);
            } else {
                res.sendRedirect("Issues?First_Name=" + firstName + "&Id_User=" + idUser);
            }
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
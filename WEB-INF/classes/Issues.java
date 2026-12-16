import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class Issues extends HttpServlet {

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

        String Id_User = req.getParameter("Id_User");
        String First_Name = req.getParameter("First_Name");

        if (Id_User == null) Id_User = "";
        if (First_Name == null) First_Name = "";

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>Report Issue</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("</head>");
        toClient.println("<body>");

        toClient.println("<div class='mobile-container no-header'>");

        toClient.println("<h2>REPORT AN ISSUE</h2>");

        toClient.println("<form id='issueForm' onsubmit='submitIssueAjax(event)'>");
        toClient.println("<input type='hidden' name='ajax' value='true'>");
        toClient.println("<input type='hidden' name='Id_User' value='" + escapeHtml(Id_User) + "'>");
        toClient.println("<input type='hidden' name='First_Name' value='" + escapeHtml(First_Name) + "'>");

        toClient.println("<div class='form-group'>");
        toClient.println("<label>Select parking:</label>");
        toClient.println("<select name='Id_Parking' required>");
        toClient.println("<option value=''>Choose a parking</option>");

        try {
            String sqlParkings = "SELECT Id_parking, Parking_name FROM Parkings ORDER BY Id_parking";
            PreparedStatement stmtParkings = connection.prepareStatement(sqlParkings);
            ResultSet rsParkings = stmtParkings.executeQuery();

            while (rsParkings.next()) {
                int idParking = rsParkings.getInt("Id_parking");
                String parkingName = rsParkings.getString("Parking_name");
                toClient.println("<option value='" + idParking + "'>" + escapeHtml(parkingName) + "</option>");
            }

            rsParkings.close();
            stmtParkings.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        toClient.println("</select>");
        toClient.println("</div>");

        toClient.println("<div class='form-group'>");
        toClient.println("<label>Subject:</label>");
        toClient.println("<select name='Subject' required>");
        toClient.println("<option value=''>Choose a subject</option>");
        toClient.println("<option value='Payment machine error'>Payment machine error</option>");
        toClient.println("<option value='Access code failure'>Access code failure</option>");
        toClient.println("<option value='Barrier not working'>Barrier not working</option>");
        toClient.println("<option value='Lighting issue'>Lighting issue</option>");
        toClient.println("<option value='Space occupied'>Space occupied</option>");
        toClient.println("<option value='Security concern'>Security concern</option>");
        toClient.println("</select>");
        toClient.println("</div>");

        toClient.println("<div class='form-group' style='flex-direction:column; align-items:flex-start;'>");
        toClient.println("<label style='margin-bottom:10px;'>Description:</label>");
        toClient.println("<textarea name='Description' rows='6' style='width:100%;' required></textarea>");
        toClient.println("</div>");

        toClient.println("<div style='display:flex; gap:15px; margin-top:20px;'>");
        toClient.println("<button type='submit' class='btn-white'>Send issue</button>");
        toClient.println("<a href='ClientHome?First_Name=" + escapeHtml(First_Name) + "&Id_User=" + escapeHtml(Id_User) + "' class='btn-white'>Back</a>");
        toClient.println("</div>");

        toClient.println("</form>");
        toClient.println("</div>");

        toClient.println("<div id='issueSentModal' class='modal-overlay'>");
        toClient.println("<div class='modal-box'>");
        toClient.println("<h2>Issue sent</h2>");
        toClient.println("<p class='modal-text'>Your issue has been registered successfully.</p>");
        toClient.println("<div class='modal-actions'>");
        toClient.println("<button type='button' class='btn-white' onclick='newIssue()'>New issue</button>");
        toClient.println("<button type='button' class='btn-confirm' onclick='goHome()'>Home</button>");
        toClient.println("</div>");
        toClient.println("</div>");
        toClient.println("</div>");

        toClient.println("<script>");

        toClient.println("function submitIssueAjax(event) {");
        toClient.println("  event.preventDefault();");
        toClient.println("  var form = document.getElementById('issueForm');");
        toClient.println("  var formData = new FormData(form);");

        toClient.println("  fetch('SubmitIssue', {");
        toClient.println("    method: 'POST',");
        toClient.println("    body: new URLSearchParams(formData)");
        toClient.println("  })");
        toClient.println("  .then(function(response) { return response.json(); })");
        toClient.println("  .then(function(data) {");
        toClient.println("    if (!data.ok) { alert(data.message); return; }");
        toClient.println("    document.getElementById('issueSentModal').style.display = 'flex';");
        toClient.println("  })");
        toClient.println("  .catch(function() { alert('Error sending issue.'); });");
        toClient.println("}");

        toClient.println("function newIssue() {");
        toClient.println("  document.getElementById('issueSentModal').style.display = 'none';");
        toClient.println("  document.getElementById('issueForm').reset();");
        toClient.println("}");

        toClient.println("function goHome() {");
        toClient.println("  window.location.href = 'ClientHome?First_Name=" + escapeJs(First_Name) + "&Id_User=" + escapeJs(Id_User) + "';");
        toClient.println("}");

        toClient.println("</script>");

        toClient.println("</body>");
        toClient.println("</html>");
        toClient.close();
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    private String escapeJs(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("'", "\\'")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "");
    }
}
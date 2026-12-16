import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.util.Vector;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class OwnerIssues extends HttpServlet {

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
        String sortOrder = req.getParameter("sortOrder");

        if (sortOrder == null || sortOrder.equals("")) {
            sortOrder = "newest";
        }

        ParkingData parking = ParkingData.getParkingByUserId(connection, Id_User);
        Vector<IssueData> vec = new Vector<IssueData>();

        if (parking != null) {
            vec = IssueData.getIssuesByParking(connection, String.valueOf(parking.Id_parking), sortOrder);
        }

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");

        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        toClient.println("<title>Owner Issues</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("</head>");

        toClient.println("<body>");

        toClient.println("<div class='mobile-container no-header owner-issues-container'>");

        toClient.println("<div class='owner-statistics-header'>");

        toClient.println("<div class='owner-statistics-title-area'>");
        toClient.println("<a href='OwnerHome?First_Name=" + First_Name + "&Id_User=" + Id_User + "' class='owner-statistics-back-top'>BACK</a>");
        toClient.println("<h1 class='owner-statistics-title'>Issues</h1>");
        toClient.println("</div>");

        toClient.println("</div>");

        toClient.println("<div class='history-table-wrapper'>");
        toClient.println("<table class='history-table owner-issues-table'>");

        toClient.println("<thead>");
        toClient.println("<tr>");
        toClient.println("<th>Subject</th>");
        toClient.println("<th>Description</th>");

        toClient.println("<th class='owner-issues-date-column'>");
        toClient.println("Date<br>");
        toClient.println("<select name='sortOrder' class='owner-issues-sort-select' "
                + "onchange='window.location.href=\"OwnerIssues?Id_User=" + Id_User
                + "&First_Name=" + First_Name
                + "&sortOrder=\" + this.value'>");

        toClient.println("<option value='newest'" + ("newest".equals(sortOrder) ? " selected" : "") + ">Newest first</option>");
        toClient.println("<option value='oldest'" + ("oldest".equals(sortOrder) ? " selected" : "") + ">Oldest first</option>");
        toClient.println("</select>");
        toClient.println("</th>");

        toClient.println("<th class='owner-issues-select-column'>Select</th>");
        toClient.println("</tr>");
        toClient.println("</thead>");

        toClient.println("<tbody id='issuesTableBody'>");

        if (vec.size() == 0) {
            toClient.println("<tr>");
            toClient.println("<td colspan='4' class='owner-issues-empty'>No pending issues found</td>");
            toClient.println("</tr>");
        } else {
            for (int i = 0; i < vec.size(); i++) {
                IssueData issue = vec.elementAt(i);

                toClient.println("<tr id='issueRow" + issue.Id_issue + "'>");
                toClient.println("<td>" + issue.Subject + "</td>");
                toClient.println("<td>" + issue.Description + "</td>");
                toClient.println("<td>" + issue.Report_Date + "</td>");

                toClient.println("<td class='owner-issues-select-column'>");

                toClient.println("<input type='checkbox' class='resolve-checkbox' "
                        + "onclick=\"openResolveModal('"
                        + issue.Id_issue + "', '"
                        + issue.Subject.replace("'", "\\'") + "', '"
                        + issue.Report_Date + "')\">");

                toClient.println("</td>");
                toClient.println("</tr>");
            }
        }

        toClient.println("</tbody>");
        toClient.println("</table>");
        toClient.println("</div>");

        /*
         * MODAL
         */
        toClient.println("<div id='issueModalOverlay' class='modal-overlay'>");
        toClient.println("  <div class='modal-box'>");
        toClient.println("    <h2>Resolve issue?</h2>");
        toClient.println("    <p class='modal-text'>You are about to mark this issue as resolved.</p>");

        toClient.println("    <div class='issue-summary'>");
        toClient.println("      <p><strong>Subject:</strong> <span id='modalSubject'></span></p>");
        toClient.println("      <p><strong>Date:</strong> <span id='modalDate'></span></p>");
        toClient.println("    </div>");

        toClient.println("    <p class='modal-warning'>This issue will be removed from the pending issues list.</p>");

        toClient.println("    <div class='modal-actions'>");
        toClient.println("      <button type='button' onclick='closeResolveModal()' class='btn-cancel'>Cancel</button>");
        toClient.println("      <button type='button' onclick='confirmResolveIssue()' class='btn-confirm'>Confirm</button>");
        toClient.println("    </div>");

        toClient.println("  </div>");
        toClient.println("</div>");

        toClient.println("<div id='successMessage' class='success-message'>");
        toClient.println("Issue marked as resolved successfully.");
        toClient.println("</div>");

        toClient.println("<script>");

        toClient.println("var selectedIssueId = null;");

        toClient.println("function openResolveModal(idIssue, subject, reportDate) {");
        toClient.println("    selectedIssueId = idIssue;");
        toClient.println("    document.getElementById('modalSubject').innerHTML = subject;");
        toClient.println("    document.getElementById('modalDate').innerHTML = reportDate;");
        toClient.println("    document.getElementById('issueModalOverlay').style.display = 'flex';");
        toClient.println("}");

        toClient.println("function closeResolveModal() {");
        toClient.println("    document.getElementById('issueModalOverlay').style.display = 'none';");
        toClient.println("    selectedIssueId = null;");

        toClient.println("    var checkboxes = document.getElementsByClassName('resolve-checkbox');");
        toClient.println("    for (var i = 0; i < checkboxes.length; i++) {");
        toClient.println("        checkboxes[i].checked = false;");
        toClient.println("    }");
        toClient.println("}");

        toClient.println("function confirmResolveIssue() {");
        toClient.println("    if (selectedIssueId == null) {");
        toClient.println("        return;");
        toClient.println("    }");

        toClient.println("    var xmlhttp = new XMLHttpRequest();");

        toClient.println("    xmlhttp.onreadystatechange = function() {");
        toClient.println("        if (xmlhttp.readyState == 4 && xmlhttp.status == 200) {");

        toClient.println("            if (xmlhttp.responseText.trim() == 'OK') {");

        toClient.println("                document.getElementById('issueModalOverlay').style.display = 'none';");

        toClient.println("                var row = document.getElementById('issueRow' + selectedIssueId);");
        toClient.println("                if (row != null) {");
        toClient.println("                    row.parentNode.removeChild(row);");
        toClient.println("                }");

        toClient.println("                document.getElementById('successMessage').style.display = 'block';");

        toClient.println("                setTimeout(function() {");
        toClient.println("                    document.getElementById('successMessage').style.display = 'none';");
        toClient.println("                }, 2500);");

        toClient.println("                selectedIssueId = null;");

        toClient.println("            } else {");
        toClient.println("                alert('Error resolving the issue.');");
        toClient.println("            }");

        toClient.println("        }");
        toClient.println("    };");

        toClient.println("    xmlhttp.open('POST', 'ResolveIssueAjax', true);");
        toClient.println("    xmlhttp.setRequestHeader('Content-type', 'application/x-www-form-urlencoded');");
        toClient.println("    xmlhttp.send('idIssue=' + encodeURIComponent(selectedIssueId));");

        toClient.println("}");

        toClient.println("</script>");

        toClient.println("</div>");
        toClient.println("</body>");
        toClient.println("</html>");

        toClient.close();
    }
}
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.Connection;
import java.util.Vector;

public class OwnerHistory extends HttpServlet {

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

        String Date_Hist = req.getParameter("Date_Hist");
        String EV_Filter = req.getParameter("EV_Filter");
        String Accessible_Filter = req.getParameter("Accessible_Filter");

        ParkingData parking = ParkingData.getParkingByUserId(connection, Id_User);

        Vector<HistoryData> vec = new Vector<HistoryData>();

        if (parking != null) {
            vec = HistoryData.getHistoryByFilters(
                connection,
                String.valueOf(parking.Id_parking),
                Date_Hist,
                EV_Filter,
                Accessible_Filter
            );
        }

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>Owner History</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("</head>");
        toClient.println("<body>");

		toClient.println("<div class='mobile-container no-header'>");

       

        // TITLE + BACK BUTTON
        toClient.println("<div class='top-bar-centered'>");
		toClient.println("<h2 class='page-title-centered'>History</h2>");
		toClient.println("<div class='top-actions-right'>");
		toClient.println("<a href='OwnerHome?First_Name=" + First_Name + "&Id_User=" + Id_User + "' class='btn-white'>Back</a>");
		toClient.println("</div>");
		toClient.println("</div>");

        /*
         * FILTERS WITH AJAX
         * No submit button is needed.
         */
        toClient.println("<div>");

        toClient.println("<input type='hidden' id='Id_User' value='" + Id_User + "'>");
        toClient.println("<input type='hidden' id='First_Name' value='" + First_Name + "'>");

        toClient.println("<div class='form-group'>");
        toClient.println("<label>Date:</label>");
        toClient.println("<input type='date' id='Date_Hist' name='Date_Hist' "
                + "value='" + (Date_Hist == null ? "" : Date_Hist) + "' "
                + "onchange='filterHistory()'>");
        toClient.println("</div>");

        toClient.println("<div class='form-group'>");
        toClient.println("<label>Electric vehicle:</label>");
        toClient.println("<select id='EV_Filter' name='EV_Filter' onchange='filterHistory()'>");
        toClient.println("<option value='All'" + ((EV_Filter == null || EV_Filter.equals("All")) ? " selected" : "") + ">All</option>");
        toClient.println("<option value='Yes'" + ("Yes".equals(EV_Filter) ? " selected" : "") + ">Yes</option>");
        toClient.println("<option value='No'" + ("No".equals(EV_Filter) ? " selected" : "") + ">No</option>");
        toClient.println("</select>");
        toClient.println("</div>");

        toClient.println("<div class='form-group'>");
        toClient.println("<label>Accessible parking space:</label>");
        toClient.println("<select id='Accessible_Filter' name='Accessible_Filter' onchange='filterHistory()'>");
        toClient.println("<option value='All'" + ((Accessible_Filter == null || Accessible_Filter.equals("All")) ? " selected" : "") + ">All</option>");
        toClient.println("<option value='Yes'" + ("Yes".equals(Accessible_Filter) ? " selected" : "") + ">Yes</option>");
        toClient.println("<option value='No'" + ("No".equals(Accessible_Filter) ? " selected" : "") + ">No</option>");
        toClient.println("</select>");
        toClient.println("</div>");

        toClient.println("</div>");

        toClient.println("<div class='history-table-wrapper'>");
        toClient.println("<table class='history-table'>");

        toClient.println("<thead>");
        toClient.println("<tr>");
        toClient.println("<th>Date</th>");
        toClient.println("<th>Total</th>");
        toClient.println("<th>Vehicle</th>");
        toClient.println("<th>Rating</th>");
        toClient.println("</tr>");
        toClient.println("</thead>");

        /*
         * IMPORTANT:
         * This id is used by AJAX to replace only the table content.
         */
        toClient.println("<tbody id='historyTableBody'>");

        if (vec.size() == 0) {
            toClient.println("<tr><td colspan='4' style='text-align:center;'>No history found</td></tr>");
        } else {
            for (int i = 0; i < vec.size(); i++) {
                HistoryData h = vec.elementAt(i);

                toClient.println("<tr>");
                toClient.println("<td>" + h.Date_Hist + "</td>");
                toClient.println("<td>" + h.Total_hours + "h</td>");
                toClient.println("<td>" + (h.License_Plate == null ? "-" : h.License_Plate) + "</td>");
                toClient.println("<td>" + h.Rating + "/5</td>");
                toClient.println("</tr>");
            }
        }

        toClient.println("</tbody>");
        toClient.println("</table>");
        toClient.println("</div>");

      

        /*
         * AJAX SCRIPT
         */
        toClient.println("<script>");

        toClient.println("function filterHistory() {");

        toClient.println("    var Id_User = document.getElementById('Id_User').value;");
        toClient.println("    var Date_Hist = document.getElementById('Date_Hist').value;");
        toClient.println("    var EV_Filter = document.getElementById('EV_Filter').value;");
        toClient.println("    var Accessible_Filter = document.getElementById('Accessible_Filter').value;");

        toClient.println("    var xmlhttp = new XMLHttpRequest();");

        toClient.println("    xmlhttp.onreadystatechange = function() {");
        toClient.println("        if (xmlhttp.readyState == 4 && xmlhttp.status == 200) {");
        toClient.println("            document.getElementById('historyTableBody').innerHTML = xmlhttp.responseText;");
        toClient.println("        }");
        toClient.println("    };");

        toClient.println("    xmlhttp.open('GET', 'OwnerHistoryAjax?Id_User=' + encodeURIComponent(Id_User)");
        toClient.println("        + '&Date_Hist=' + encodeURIComponent(Date_Hist)");
        toClient.println("        + '&EV_Filter=' + encodeURIComponent(EV_Filter)");
        toClient.println("        + '&Accessible_Filter=' + encodeURIComponent(Accessible_Filter), true);");

        toClient.println("    xmlhttp.send();");

        toClient.println("}");

        toClient.println("</script>");

        toClient.println("</div>");
        toClient.println("</body>");
        toClient.println("</html>");

        toClient.close();
    }
}
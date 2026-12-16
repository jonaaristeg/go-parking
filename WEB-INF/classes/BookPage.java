import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class BookPage extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String ajaxFlag = req.getParameter("ajax");
        if ("true".equals(ajaxFlag)) {
            handleAjaxAvailability(req, res);
            return;
        }

        res.setContentType("text/html; charset=UTF-8");
        PrintWriter toClient = res.getWriter();

        String First_Name   = req.getParameter("First_Name");
        String Id_User      = req.getParameter("Id_User");
        String License_Plate = req.getParameter("License_Plate");
        String startDate    = req.getParameter("startDate");
        String startTime    = req.getParameter("startTime");
        String durationStr  = req.getParameter("duration");

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        toClient.println("<title>Book a Space - GOParking</title>");
        toClient.println("<link rel='stylesheet' href='style.css?v=8'>");
        toClient.println("</head>");
        toClient.println("<body>");
        toClient.println("<div class='mobile-container'>");



        toClient.println("<div class='welcome-row'><h2>Book your Space</h2></div>");

        toClient.println("<div class='booking-card'>");

        toClient.println("<form id='bookForm' action='BookPage' method='GET' onsubmit='return checkAvailability(event)' class='modern-form'>");
        toClient.println("<input type='hidden' name='First_Name' value='" + (First_Name != null ? First_Name : "") + "'>");
        toClient.println("<input type='hidden' name='Id_User'    value='" + Id_User + "'>");

        toClient.println("<div class='form-group'>");
        toClient.println("<label>Select your Vehicle:</label>");
        toClient.println("<select name='License_Plate' id='sel_plate' required class='full-width-select'>");
        try {
            PreparedStatement psV = connection.prepareStatement(
                "SELECT License_Plate FROM Vehicles WHERE Id_user = ?");
            psV.setInt(1, Integer.parseInt(Id_User));
            ResultSet rsV = psV.executeQuery();
            while (rsV.next()) {
                String lp = rsV.getString("License_Plate");
                String sel = (lp.equals(License_Plate)) ? "selected" : "";
                toClient.println("<option value='" + lp + "' " + sel + ">" + lp + "</option>");
            }
        } catch (Exception e) {
            toClient.println("<option value=''>Error loading vehicles</option>");
        }
        toClient.println("</select>");
        toClient.println("</div>");

        toClient.println("<div class='form-row'>");
        toClient.println("  <div class='form-group half'>");
        toClient.println("    <label>Date:</label>");
        toClient.println("    <input type='date' name='startDate' id='inp_date' required value='" + (startDate != null ? startDate : "") + "'>");
        toClient.println("  </div>");
        toClient.println("  <div class='form-group half'>");
        toClient.println("    <label>Start Time:</label>");
        toClient.println("    <input type='time' name='startTime' id='inp_time' required value='" + (startTime != null ? startTime : "") + "'>");
        toClient.println("  </div>");
        toClient.println("</div>");

        toClient.println("<div class='form-group'>");
        toClient.println("<label>Duration:</label>");
        toClient.println("<select name='duration' id='sel_duration' required>");
        for (int i = 1; i <= 24; i++) {
            String sel = (String.valueOf(i).equals(durationStr)) ? "selected" : "";
            toClient.println("<option value='" + i + "' " + sel + ">" + i + " hour" + (i > 1 ? "s" : "") + "</option>");
        }
        toClient.println("</select>");
        toClient.println("</div>");

        toClient.println("<div class='action-container' style='text-align:center;'>");
        toClient.println("<button type='submit' class='btn-outline' style='width:100%;'>Check Availability</button>");

        toClient.println("<div id='loadingMsg' style='display:none; margin-top:15px; text-align:center;'>");
        toClient.println("  <div class='ajax-spinner'></div>");
        toClient.println("  <p style='font-style:italic; color:#666; font-size:0.9em; margin-top:8px;'>");
        toClient.println("    Looking for available spots in real-time...");
        toClient.println("  </p>");
        toClient.println("</div>");
        toClient.println("</div>");

        toClient.println("</form>");
        toClient.println("</div>");
        toClient.println("<div id='resultsContainer'>");
        if (startDate != null && startTime != null && durationStr != null && License_Plate != null) {
            toClient.println(buildResultsHtml(Id_User, License_Plate, startDate, startTime, durationStr));
        }
        toClient.println("</div>");

        toClient.println("<div class='bottom-nav' style='position:relative; margin-top:30px;'>");
        toClient.println("<a href='ClientHome?Id_User=" + Id_User + "' class='btn-white'>Back</a>");
        toClient.println("</div>");
        toClient.println("<style>");
        toClient.println(".ajax-spinner {");
        toClient.println("  width: 36px; height: 36px; margin: 0 auto;");
        toClient.println("  border: 4px solid #e0e0e0;");
        toClient.println("  border-top-color: #3498db;");
        toClient.println("  border-radius: 50%;");
        toClient.println("  animation: spin 0.8s linear infinite;");
        toClient.println("}");
        toClient.println("@keyframes spin { to { transform: rotate(360deg); } }");
        toClient.println("#resultsContainer { transition: opacity 0.3s; }");
        toClient.println("#resultsContainer.loading { opacity: 0.4; pointer-events: none; }");
        toClient.println("</style>");

        toClient.println("<script>");
        toClient.println("function checkAvailability(e) {");
        toClient.println("  e.preventDefault();");
        toClient.println("  var startDate = document.getElementById('inp_date').value;");
        toClient.println("  var startTime = document.getElementById('inp_time').value;");
        toClient.println("  var duration  = document.getElementById('sel_duration').value;");
        toClient.println("  var plate     = document.getElementById('sel_plate').value;");
        toClient.println("  var idUser    = '" + Id_User + "';");
        toClient.println("  var firstName = '" + (First_Name != null ? First_Name : "") + "';");

        toClient.println("  if (!startDate || !startTime || !duration || !plate) {");
        toClient.println("    alert('Please fill in all fields.'); return false;");
        toClient.println("  }");
        toClient.println("  var chosen = new Date(startDate + 'T' + startTime);");
        toClient.println("  var now    = new Date();");
        toClient.println("  if (chosen < now) {");
        toClient.println("    alert('The selected date and time is in the past. Please choose a future slot.');");
        toClient.println("    return false;");
        toClient.println("  }");
        toClient.println("  document.getElementById('loadingMsg').style.display = 'block';");
        toClient.println("  document.getElementById('resultsContainer').classList.add('loading');");
        toClient.println("  var url = 'BookPage?ajax=true'");
        toClient.println("    + '&Id_User=' + encodeURIComponent(idUser)");
        toClient.println("    + '&First_Name=' + encodeURIComponent(firstName)");
        toClient.println("    + '&License_Plate=' + encodeURIComponent(plate)");
        toClient.println("    + '&startDate=' + encodeURIComponent(startDate)");
        toClient.println("    + '&startTime=' + encodeURIComponent(startTime)");
        toClient.println("    + '&duration=' + encodeURIComponent(duration);");

        toClient.println("  fetch(url)");
        toClient.println("    .then(function(r) { return r.json(); })");
        toClient.println("    .then(function(data) {");
        toClient.println("      document.getElementById('loadingMsg').style.display = 'none';");
        toClient.println("      document.getElementById('resultsContainer').classList.remove('loading');");
        toClient.println("      if (data.overlap) {");
        toClient.println("        alert('Attention: You already have a booking for this date and time. Please choose a different slot.');");
        toClient.println("        return;");
        toClient.println("      }");
        toClient.println("      document.getElementById('resultsContainer').innerHTML = data.html;");
        toClient.println("    })");
        toClient.println("    .catch(function(err) {");
        toClient.println("      document.getElementById('loadingMsg').style.display = 'none';");
        toClient.println("      document.getElementById('resultsContainer').classList.remove('loading');");
        toClient.println("      alert('Connection error. Please try again.');");
        toClient.println("      console.error(err);");
        toClient.println("    });");

        toClient.println("  return false;");
        toClient.println("}");
        toClient.println("</script>");

        toClient.println("</div>");
        toClient.println("</body></html>");
        toClient.close();
    }

    private void handleAjaxAvailability(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        res.setContentType("application/json; charset=UTF-8");
        PrintWriter out = res.getWriter();

        String Id_User      = req.getParameter("Id_User");
        String License_Plate = req.getParameter("License_Plate");
        String startDate    = req.getParameter("startDate");
        String startTime    = req.getParameter("startTime");
        String durationStr  = req.getParameter("duration");
        try {
            int duration = Integer.parseInt(durationStr);
            int startH = Integer.parseInt(startTime.split(":")[0]);
            int endH = (startH + duration) % 24;
            String endTime = String.format("%02d:%s", endH, startTime.split(":")[1]);

            java.sql.Timestamp tsStart = java.sql.Timestamp.valueOf(startDate + " " + startTime + ":00");
            java.sql.Timestamp tsEnd   = java.sql.Timestamp.valueOf(startDate + " " + endTime   + ":00");

            String sqlCheck = "SELECT COUNT(*) FROM Bookings WHERE Id_User = ? AND Status <> 'Cancelled' " +
                              "AND Start_Time < ? AND End_Time > ?";
            PreparedStatement psCheck = connection.prepareStatement(sqlCheck);
            psCheck.setInt(1, Integer.parseInt(Id_User));
            psCheck.setTimestamp(2, tsEnd);
            psCheck.setTimestamp(3, tsStart);
            ResultSet rsCheck = psCheck.executeQuery();

            if (rsCheck.next() && rsCheck.getInt(1) > 0) {
                out.println("{\"overlap\":true,\"html\":\"\"}");
                out.close();
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        String html = buildResultsHtml(Id_User, License_Plate, startDate, startTime, durationStr);
        String escaped = html
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\r", "")
            .replace("\n", "\\n");

        out.println("{\"overlap\":false,\"html\":\"" + escaped + "\"}");
        out.close();
    }

    private String buildResultsHtml(String Id_User, String License_Plate,
                                     String startDate, String startTime, String durationStr) {
        StringBuilder sb = new StringBuilder();

        String endTime = "";
        try {
            int duration = Integer.parseInt(durationStr);
            int startH = Integer.parseInt(startTime.split(":")[0]);
            int endH = (startH + duration) % 24;
            endTime = String.format("%02d:%s", endH, startTime.split(":")[1]);
        } catch (Exception e) {
            endTime = startTime;
        }

        sb.append("<div class='results-container'>");
        sb.append("<h3>Available Spaces</h3>");
        sb.append("<div class='map-container'>");
        sb.append("<img src='mapa_blanco_negro.png' alt='Map'>");

        String[] positions = {
            "top: 40%; left: 43%;", "top: 42%; left: 50%;",
            "top: 29%; left: 53%;", "top: 23%; left: 47%;",
            "top: 78%; left: 51%;", "top: 17%; left: 62%;"
        };

        try {
            String targetType = "Standard";
            PreparedStatement psPref = connection.prepareStatement(
                "SELECT Is_Electric, Needs_Accessible_Space FROM Vehicles WHERE License_Plate = ?");
            psPref.setString(1, License_Plate);
            ResultSet rsPref = psPref.executeQuery();
            if (rsPref.next()) {
                boolean isElec = "Yes".equalsIgnoreCase(rsPref.getString("Is_Electric"));
                boolean isAcc  = "Yes".equalsIgnoreCase(rsPref.getString("Needs_Accessible_Space"));
                if (isElec && isAcc) targetType = "Full";
                else if (isElec)     targetType = "Electric";
                else if (isAcc)      targetType = "Accessible";
            }

            for (int i = 1; i <= 6; i++) {
                java.sql.Timestamp tsStart = java.sql.Timestamp.valueOf(startDate + " " + startTime + ":00");
                java.sql.Timestamp tsEnd   = java.sql.Timestamp.valueOf(startDate + " " + endTime   + ":00");

                String sqlCount =
                    "SELECT COUNT(*) FROM Spaces WHERE Id_parking = ? AND Space_Type = ? " +
                    "AND Id_Space NOT IN (SELECT Id_Space FROM Bookings " +
                    "WHERE Start_Time < ? AND End_Time > ? AND Status <> 'Cancelled')";

                PreparedStatement psC = connection.prepareStatement(sqlCount);
                psC.setInt(1, i);
                psC.setString(2, targetType);
                psC.setTimestamp(3, tsEnd);
                psC.setTimestamp(4, tsStart);
                ResultSet rsC = psC.executeQuery();

                int available = 0;
                if (rsC.next()) available = rsC.getInt(1);

                String colorClass = (available > 0) ? "dot-green" : "dot-red";
                if (available > 0 && available < 5) colorClass = "dot-orange";
                String pos = positions[i - 1];

                if (available > 0) {
                    String url = "ParkingDetails?Id_User=" + Id_User +
                                 "&License_Plate=" + License_Plate +
                                 "&Id_Parking=" + i +
                                 "&startDate=" + startDate +
                                 "&startTime=" + startTime +
                                 "&endTime=" + endTime;
                    sb.append("<a href='" + url + "' class='map-dot " + colorClass + "' style='" + pos + "'>" + available + "</a>");
                } else {
                    sb.append("<div class='map-dot " + colorClass + "' style='" + pos + "'>0</div>");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        sb.append("</div>");
        sb.append("</div>");
        return sb.toString();
    }
}

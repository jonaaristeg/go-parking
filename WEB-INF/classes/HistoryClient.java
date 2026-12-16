import java.io.*;
import java.net.URLEncoder;
import java.util.Locale;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class HistoryClient extends HttpServlet {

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

        String firstName = req.getParameter("First_Name");
        String idUser = req.getParameter("Id_User");

        if (firstName == null) firstName = "";
        if (idUser == null) idUser = "";

        String encodedFirstName = URLEncoder.encode(firstName, "UTF-8");

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>Booking History</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("</head>");
        toClient.println("<body>");

        toClient.println("<div class='mobile-container no-header'>");

        toClient.println("<div class='top-bar-centered'>");
        toClient.println("<h2 class='page-title-centered'>Booking History</h2>");
        toClient.println("<div class='top-actions-right'>");
        toClient.println("<a href='ClientHome?First_Name=" + encodedFirstName + "&Id_User=" + idUser + "' class='btn-white'>Back</a>");
        toClient.println("<a href='MyStatisticsClient?First_Name=" + encodedFirstName + "&Id_User=" + idUser + "' class='btn-white'>My Statistics</a>");
        toClient.println("</div>");
        toClient.println("</div>");

        toClient.println("<div class='history-table-wrapper'>");
        toClient.println("<table class='history-table'>");
        toClient.println("<thead>");
        toClient.println("<tr>");
        toClient.println("<th>Parking</th>");
        toClient.println("<th>Start time</th>");
        toClient.println("<th>End time</th>");
        toClient.println("<th>Total price</th>");
        toClient.println("<th>Ratings</th>");
        toClient.println("</tr>");
        toClient.println("</thead>");
        toClient.println("<tbody>");

        boolean hasRows = false;

        try {
            String sql =
                "SELECT * FROM Bookings " +
                "WHERE Id_User = ? AND Status = ? " +
                "ORDER BY End_Time DESC";

            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, Integer.parseInt(idUser));
            ps.setString(2, "Completed");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                hasRows = true;

                String bookingId = getStringByCandidates(rs, "Id_Booking", "Booking_Id", "IdBooking");

                String parkingId = getStringByCandidates(rs,
                    "Id_Parking", "Parking_Id", "IdParking", "Parking", "Id_Space", "Space_Id");

                String parkingName = resolveParkingName(parkingId);
                if (parkingName == null || parkingName.trim().isEmpty()) parkingName = "-";

                Timestamp startTime = getTimestampByCandidates(rs,
                    "Start_Time", "StartTime", "Date_Time", "Date", "Booking_Date", "Start_Date");

                Timestamp endTime = getTimestampByCandidates(rs,
                    "End_Time", "EndTime", "End_Date");

                Double totalPrice = getDoubleByCandidates(rs,
                    "Total_Price", "TotalPrice", "Price");

                String startText = (startTime == null) ? "-" : startTime.toString();
                String endText = (endTime == null) ? "-" : endTime.toString();

                String priceText = "-";
                if (totalPrice != null) {
                    priceText = String.format(Locale.US, "%.2f", totalPrice).replace(".", ",") + " &euro;";
                }

                String ratingHtml = buildRatingHtml(rs, bookingId);

                toClient.println("<tr>");
                toClient.println("<td>" + escapeHtml(parkingName) + "</td>");
                toClient.println("<td>" + escapeHtml(startText) + "</td>");
                toClient.println("<td>" + escapeHtml(endText) + "</td>");
                toClient.println("<td>" + priceText + "</td>");
                toClient.println("<td id='rating-cell-" + escapeHtml(bookingId) + "'>" + ratingHtml + "</td>");
                toClient.println("</tr>");
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            toClient.println("<tr><td colspan='5'>Error loading booking history: "
                    + escapeHtml(e.getMessage()) + "</td></tr>");
        }

        if (!hasRows) {
            toClient.println("<tr><td colspan='5'>No completed bookings found.</td></tr>");
        }

        toClient.println("</tbody>");
        toClient.println("</table>");
        toClient.println("</div>");
        toClient.println("</div>");

        // MODAL RATING
        toClient.println("<div id='ratingModal' class='modal-overlay'>");
        toClient.println("<div class='modal-box rate-modal-box'>");
        toClient.println("<div id='ratingModalContent'></div>");
        toClient.println("</div>");
        toClient.println("</div>");

        toClient.println("<script>");

        toClient.println("function openRatingModal(idBooking) {");
        toClient.println("  var modal = document.getElementById('ratingModal');");
        toClient.println("  var content = document.getElementById('ratingModalContent');");
        toClient.println("  modal.style.display = 'flex';");
        toClient.println("  content.innerHTML = '<p style=\"text-align:center;\">Loading...</p>';");

        toClient.println("  fetch('RateBooking?ajax=true&Id_Booking=' + encodeURIComponent(idBooking)");
        toClient.println("    + '&Id_User=' + encodeURIComponent('" + escapeJs(idUser) + "')");
        toClient.println("    + '&First_Name=' + encodeURIComponent('" + escapeJs(firstName) + "'))");
        toClient.println("    .then(function(response) { return response.text(); })");
        toClient.println("    .then(function(html) { content.innerHTML = html; })");
        toClient.println("    .catch(function() { content.innerHTML = '<p>Error loading rating form.</p>'; });");
        toClient.println("}");

        toClient.println("function closeRatingModal() {");
        toClient.println("  document.getElementById('ratingModal').style.display = 'none';");
        toClient.println("}");

        toClient.println("function submitRatingAjax(event) {");
        toClient.println("  event.preventDefault();");
        toClient.println("  var form = document.getElementById('ratingAjaxForm');");
        toClient.println("  var formData = new FormData(form);");

        toClient.println("  fetch('SaveRating', {");
        toClient.println("    method: 'POST',");
        toClient.println("    body: new URLSearchParams(formData)");
        toClient.println("  })");
        toClient.println("  .then(function(response) { return response.json(); })");
        toClient.println("  .then(function(data) {");
        toClient.println("    if (!data.ok) { alert(data.message); return; }");
        toClient.println("    document.getElementById('rating-cell-' + data.idBooking).innerHTML = data.rating + '/5';");
        toClient.println("    closeRatingModal();");
        toClient.println("  })");
        toClient.println("  .catch(function() { alert('Error saving rating.'); });");

        toClient.println("  return false;");
        toClient.println("}");

        toClient.println("</script>");

        toClient.println("</body>");
        toClient.println("</html>");
        toClient.close();
    }

    private String buildRatingHtml(ResultSet rs, String bookingId) {
        try {
            if (!hasColumn(rs, "Rating")) return "-";

            String ratingText = rs.getString("Rating");
            if (ratingText != null) ratingText = ratingText.trim();

            if (ratingText == null || ratingText.isEmpty() || "0".equals(ratingText)) {
                return "<button type='button' class='btn-white' onclick=\"openRatingModal('" 
                        + escapeHtml(bookingId) + "')\">Rate</button>";
            }

            int rating = Integer.parseInt(ratingText);
            if (rating >= 1 && rating <= 5) return rating + "/5";

            return "-";

        } catch (Exception e) {
            return "-";
        }
    }

    private String resolveParkingName(String parkingId) {
        if (parkingId == null || parkingId.trim().isEmpty()) return null;

        ResultSet rs = null;
        Statement st = null;

        try {
            st = connection.createStatement();
            rs = st.executeQuery("SELECT * FROM Parkings");

            while (rs.next()) {
                String currentId = getStringByCandidates(rs,
                    "Id_Parking", "Parking_Id", "IdParking", "Parking", "Id_Space", "Space_Id");

                if (parkingId.equals(currentId)) {
                    String parkingName = getStringByCandidates(rs,
                        "Name", "Parking_Name", "Name_Parking", "ParkingName", "Description", "Address");

                    if (parkingName != null && !parkingName.trim().isEmpty()) {
                        return parkingName;
                    }

                    return parkingId;
                }
            }

        } catch (Exception e) {
            return parkingId;
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignored) {}
            try { if (st != null) st.close(); } catch (Exception ignored) {}
        }

        return parkingId;
    }

    private String getStringByCandidates(ResultSet rs, String... candidates) throws SQLException {
        for (String col : candidates) {
            if (hasColumn(rs, col)) return rs.getString(col);
        }
        return null;
    }

    private Timestamp getTimestampByCandidates(ResultSet rs, String... candidates) throws SQLException {
        for (String col : candidates) {
            if (hasColumn(rs, col)) {
                try {
                    return rs.getTimestamp(col);
                } catch (Exception e) {
                    String text = rs.getString(col);
                    if (text != null && !text.trim().isEmpty()) {
                        try { return Timestamp.valueOf(text); } catch (Exception ignored) {}
                    }
                }
            }
        }
        return null;
    }

    private Double getDoubleByCandidates(ResultSet rs, String... candidates) throws SQLException {
        for (String col : candidates) {
            if (hasColumn(rs, col)) {
                try {
                    return rs.getDouble(col);
                } catch (Exception e) {
                    String text = rs.getString(col);
                    if (text != null) {
                        text = text.replace("€", "").replace(",", ".").trim();
                        try { return Double.parseDouble(text); } catch (Exception ignored) {}
                    }
                }
            }
        }
        return null;
    }

    private boolean hasColumn(ResultSet rs, String columnName) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int count = meta.getColumnCount();

        for (int i = 1; i <= count; i++) {
            if (columnName.equalsIgnoreCase(meta.getColumnName(i))) return true;
        }

        return false;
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
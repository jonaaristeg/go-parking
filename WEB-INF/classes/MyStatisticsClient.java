import java.io.*;
import java.net.URLEncoder;
import java.util.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class MyStatisticsClient extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");

        PrintWriter toClient = res.getWriter();

        String firstName = req.getParameter("First_Name");
        String idUser = req.getParameter("Id_User");

        if (firstName == null) {
            firstName = "";
        }

        String encodedFirstName = URLEncoder.encode(firstName, "UTF-8");

        LinkedHashMap<String, ParkingStat> statsByParking = new LinkedHashMap<>();
        int totalBookings = 0;
        double totalSpent = 0.0;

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
                String parkingId = getStringByCandidates(rs,
                    "Id_Parking", "Parking_Id", "IdParking", "Parking", "Id_Space", "Space_Id");

                String parkingName = resolveParkingName(parkingId);
                if (parkingName == null || parkingName.trim().isEmpty()) {
                    parkingName = parkingId;
                }
                if (parkingName == null || parkingName.trim().isEmpty()) {
                    parkingName = "Unknown parking";
                }

                Double totalPrice = getDoubleByCandidates(rs,
                    "Total_Price", "TotalPrice", "Price");

                if (totalPrice == null) {
                    totalPrice = 0.0;
                }

                totalBookings++;
                totalSpent += totalPrice;

                ParkingStat stat = statsByParking.get(parkingName);
                if (stat == null) {
                    stat = new ParkingStat(parkingName);
                    statsByParking.put(parkingName, stat);
                }

                stat.count++;
                stat.totalSpent += totalPrice;
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            toClient.println("<!DOCTYPE html>");
            toClient.println("<html><head><meta charset='UTF-8'><link rel='stylesheet' href='style.css'></head><body>");
            toClient.println("<div class='mobile-container'>");
            toClient.println("<h2>Error loading statistics</h2>");
            toClient.println("<p>" + escapeHtml(e.getMessage()) + "</p>");
            toClient.println("<div class='bottom-nav history-actions'>");
            toClient.println("<a href='HistoryClient?First_Name=" + encodedFirstName + "&Id_User=" + idUser + "' class='btn-white'>Back</a>");
            toClient.println("</div>");
            toClient.println("</div></body></html>");
            return;
        }

        int maxCount = 1;
        for (ParkingStat stat : statsByParking.values()) {
            if (stat.count > maxCount) {
                maxCount = stat.count;
            }
        }

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>My Statistics</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("</head>");
        toClient.println("<body>");

        toClient.println("<div class='mobile-container no-header'>");
		toClient.println("<div class='welcome-row'><h2>My Statistics</h2></div>");

        toClient.println("<div class='stats-layout'>");

        toClient.println("<div class='stats-chart-card'>");
        toClient.println("<div class='stats-chart-title'>Reservations by parking</div>");

        if (statsByParking.isEmpty()) {
            toClient.println("<p>No completed bookings found.</p>");
        } else {
            toClient.println("<div class='stats-chart' id='statsChart'>");

            for (ParkingStat stat : statsByParking.values()) {
                int height = (int) Math.round((stat.count * 220.0) / maxCount);
                if (height < 28) {
                    height = 28;
                }

                toClient.println(
                    "<div class='stat-bar-item'>" +
                        "<div class='stat-bar' " +
                            "data-parking='" + escapeHtml(stat.name) + "' " +
                            "data-count='" + stat.count + "' " +
                            "data-spend='" + formatNumberForJs(stat.totalSpent) + "' " +
                            "style='height:" + height + "px;'>" +
                            "<span class='stat-bar-value'>" + stat.count + "</span>" +
                        "</div>" +
                        "<div class='stat-bar-label'>" + escapeHtml(stat.name) + "</div>" +
                    "</div>"
                );
            }

            toClient.println("</div>");
            toClient.println("<div class='stats-hint'>Click a bar to filter the cards. Click again to show all.</div>");
        }

        toClient.println("</div>");

        toClient.println("<div class='stats-summary-card'>");
        toClient.println("<div class='stats-summary-title' id='statsFilterTitle'>Overall summary</div>");

        toClient.println("<div class='stats-mini-card'>");
        toClient.println("<div class='stats-mini-label'>Total bookings</div>");
        toClient.println("<div class='stats-mini-value' id='totalBookingsCard'>" + totalBookings + "</div>");
        toClient.println("</div>");

        toClient.println("<div class='stats-mini-card'>");
        toClient.println("<div class='stats-mini-label'>Total spent</div>");
        toClient.println("<div class='stats-mini-value' id='totalSpentCard'>" + formatEuroHtml(totalSpent) + "</div>");
        toClient.println("</div>");

        toClient.println("</div>");
        toClient.println("</div>");

        toClient.println("<div class='bottom-nav history-actions'>");
        toClient.println("<a href='HistoryClient?First_Name=" + encodedFirstName + "&Id_User=" + idUser + "' class='btn-white'>Back</a>");
        toClient.println("<a href='ClientHome?First_Name=" + encodedFirstName + "&Id_User=" + idUser + "' class='btn-white'>Home</a>");
        toClient.println("</div>");

        toClient.println("<script>");
        toClient.println("const totalBookingsAll = " + totalBookings + ";");
        toClient.println("const totalSpentAll = " + formatNumberForJs(totalSpent) + ";");
        toClient.println("const bookingsCard = document.getElementById('totalBookingsCard');");
        toClient.println("const spentCard = document.getElementById('totalSpentCard');");
        toClient.println("const filterTitle = document.getElementById('statsFilterTitle');");
        toClient.println("const bars = document.querySelectorAll('.stat-bar');");
        toClient.println("let activeBar = null;");

        toClient.println("function formatEuro(value) {");
        toClient.println("  return new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' }).format(value);");
        toClient.println("}");

        toClient.println("function setOverall() {");
        toClient.println("  bookingsCard.textContent = totalBookingsAll;");
        toClient.println("  spentCard.textContent = formatEuro(totalSpentAll);");
        toClient.println("  filterTitle.textContent = 'Overall summary';");
        toClient.println("}");

        toClient.println("bars.forEach(bar => {");
        toClient.println("  bar.addEventListener('click', function() {");
        toClient.println("    if (activeBar === this) {");
        toClient.println("      this.classList.remove('active');");
        toClient.println("      activeBar = null;");
        toClient.println("      setOverall();");
        toClient.println("      return;");
        toClient.println("    }");

        toClient.println("    bars.forEach(b => b.classList.remove('active'));");
        toClient.println("    this.classList.add('active');");
        toClient.println("    activeBar = this;");

        toClient.println("    const parking = this.dataset.parking;");
        toClient.println("    const count = this.dataset.count;");
        toClient.println("    const spend = parseFloat(this.dataset.spend);");

        toClient.println("    bookingsCard.textContent = count;");
        toClient.println("    spentCard.textContent = formatEuro(spend);");
        toClient.println("    filterTitle.textContent = parking;");
        toClient.println("  });");
        toClient.println("});");
        toClient.println("</script>");

        toClient.println("</div>");
        toClient.println("</body>");
        toClient.println("</html>");
    }

    private String resolveParkingName(String parkingId) {
        if (parkingId == null || parkingId.trim().isEmpty()) {
            return null;
        }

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
            try {
                if (rs != null) rs.close();
            } catch (Exception ignored) {
            }
            try {
                if (st != null) st.close();
            } catch (Exception ignored) {
            }
        }

        return parkingId;
    }

    private String getStringByCandidates(ResultSet rs, String... candidates) throws SQLException {
        for (String col : candidates) {
            if (hasColumn(rs, col)) {
                return rs.getString(col);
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
                        try {
                            return Double.parseDouble(text);
                        } catch (Exception ignored) {
                        }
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
            if (columnName.equalsIgnoreCase(meta.getColumnName(i))) {
                return true;
            }
        }
        return false;
    }

    private String formatEuroHtml(double value) {
        return String.format(Locale.US, "%.2f", value).replace(".", ",") + " &euro;";
    }

    private String formatNumberForJs(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }

        String result = text;
        result = result.replace("&", "&amp;");
        result = result.replace("<", "&lt;");
        result = result.replace(">", "&gt;");
        result = result.replace("\"", "&quot;");
        result = result.replace("'", "&#39;");
        return result;
    }

    private static class ParkingStat {
        String name;
        int count;
        double totalSpent;

        ParkingStat(String name) {
            this.name = name;
            this.count = 0;
            this.totalSpent = 0.0;
        }
    }
}
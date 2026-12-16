import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class OwnerStatistics extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("text/html; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");
        PrintWriter toClient = res.getWriter();

        String Id_User = req.getParameter("Id_User");
        String First_Name = req.getParameter("First_Name");

        String selectedMonth = req.getParameter("month");
        String selectedYear = req.getParameter("year");

        if (selectedMonth == null || selectedMonth.isEmpty()) {
            selectedMonth = "0";
        }

        if (selectedYear == null || selectedYear.isEmpty()) {
            selectedYear = "0";
        }

        ParkingData parking = ParkingData.getParkingByUserId(connection, Id_User);

        StatisticsData pieStats = new StatisticsData(0, 0, 0, 0);
        StatisticsData summaryStats = new StatisticsData(0, 0.0);
        String peakHour = "--:--";
        int unresolvedIssues = 0;

        int minHistoryYear = 2025;
        int maxHistoryYear = 2025;

        if (parking != null) {
            String idPark = String.valueOf(parking.Id_parking);

            maxHistoryYear = StatisticsData.getMaxHistoryYear(connection, idPark);

            if (maxHistoryYear < minHistoryYear) {
                maxHistoryYear = minHistoryYear;
            }

            pieStats = StatisticsData.getVehicleStatsByMonth(connection, idPark, selectedMonth, selectedYear);
            summaryStats = StatisticsData.getMonthlySummary(connection, idPark, selectedMonth, selectedYear);
            peakHour = StatisticsData.getPeakHour(connection, idPark, selectedMonth, selectedYear);
            unresolvedIssues = StatisticsData.getUnresolvedIssuesCount(connection, idPark, selectedMonth, selectedYear);
        }

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>Statistics - GoParking</title>");
        toClient.println("<link rel='stylesheet' type='text/css' href='style.css'>");
        toClient.println("<script type='text/javascript' src='https://www.gstatic.com/charts/loader.js'></script>");

        toClient.println("<script type='text/javascript'>");
        toClient.println("google.charts.load('current', {'packages':['corechart']});");
        toClient.println("google.charts.setOnLoadCallback(drawChart);");

        toClient.println("function drawChart() {");
        toClient.println("var data = google.visualization.arrayToDataTable([");
        toClient.println("['Type', 'Amount'],");
        toClient.println("['EV + Accessible', " + pieStats.evAndAccessible + "],");
        toClient.println("['Only EV', " + pieStats.evOnly + "],");
        toClient.println("['Only Accessible', " + pieStats.accessibleOnly + "],");
        toClient.println("['Neither', " + pieStats.neither + "]");
        toClient.println("]);");

        toClient.println("var options = {");
        toClient.println("chartArea:{width:'85%',height:'80%'},");
        toClient.println("colors: ['#3498db', '#e74c3c', '#f1c40f', '#2ecc71'],");
        toClient.println("backgroundColor: 'transparent',");
        toClient.println("legend: {position: 'bottom'}");
        toClient.println("};");

        toClient.println("var chart = new google.visualization.PieChart(document.getElementById('piechart'));");
        toClient.println("chart.draw(data, options);");
        toClient.println("}");
        toClient.println("</script>");

        toClient.println("</head>");
        toClient.println("<body>");

        toClient.println("<div class='mobile-container'>");

        toClient.println("<div class='owner-statistics-page'>");

        toClient.println("<div class='owner-statistics-header'>");

        toClient.println("<div class='owner-statistics-title-area'>");
        toClient.println("<a href='OwnerHome?Id_User=" + Id_User + "&First_Name=" + First_Name + "' class='owner-statistics-back-top'>BACK</a>");
        toClient.println("<h1 class='owner-statistics-title'>Statistics</h1>");
        toClient.println("</div>");

        toClient.println("<div class='owner-statistics-filter'>");
        toClient.println("<form method='GET' class='owner-statistics-form'>");

        toClient.println("<input type='hidden' name='Id_User' value='" + Id_User + "'>");
        toClient.println("<input type='hidden' name='First_Name' value='" + First_Name + "'>");

        /*
         * FILTER BY MONTH
         */
        toClient.println("<label>Month:</label>");
        toClient.println("<select name='month'>");

        String[] mNames = {
            "All Year", "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        };

        for (int i = 0; i < mNames.length; i++) { // es [] mirar que se usa length
            String sel = selectedMonth.equals(String.valueOf(i)) ? "selected" : "";
            toClient.println("<option value='" + i + "' " + sel + ">" + mNames[i] + "</option>");
        }

        toClient.println("</select>");

        /*
         * FILTER BY YEAR
         */
        toClient.println("<label>Year:</label>");
        toClient.println("<select name='year'>");

        String selAllYears = selectedYear.equals("0") ? "selected" : "";
        toClient.println("<option value='0' " + selAllYears + ">All Years</option>");

        for (int y = minHistoryYear; y <= maxHistoryYear; y++) {
            String sel = selectedYear.equals(String.valueOf(y)) ? "selected" : "";
            toClient.println("<option value='" + y + "' " + sel + ">" + y + "</option>");
        }

        toClient.println("</select>");

        toClient.println("<button type='submit' class='owner-statistics-filter-btn'>FILTER</button>");

        toClient.println("</form>");
        toClient.println("</div>");

        toClient.println("</div>");

        toClient.println("<div class='owner-statistics-grid'>");

        toClient.println("<div class='owner-statistics-chart-card'>");
        toClient.println("<div class='owner-statistics-card-title'>Vehicle Distribution</div>");
        toClient.println("<div id='piechart' class='owner-statistics-chart'></div>");
        toClient.println("</div>");

        toClient.println("<div class='owner-statistics-summary'>");

        toClient.println("<div class='owner-statistics-mini-card'>");
        toClient.println("<div class='owner-statistics-label'>Total Bookings</div>");
        toClient.println("<div class='owner-statistics-value'>" + summaryStats.bookings + "</div>");
        toClient.println("</div>");

        toClient.println("<div class='owner-statistics-mini-card revenue'>");
        toClient.println("<div class='owner-statistics-label'>Total Revenue</div>");
        toClient.println("<div class='owner-statistics-value'>&euro; " + String.format("%.2f", summaryStats.totalRevenue) + "</div>");
        toClient.println("</div>");

        toClient.println("<div class='owner-statistics-mini-card peak'>");
        toClient.println("<div class='owner-statistics-label'>Peak Hour</div>");
        toClient.println("<div class='owner-statistics-value orange'>" + peakHour + "</div>");
        toClient.println("</div>");

        toClient.println("<div class='owner-statistics-mini-card issues'>");
        toClient.println("<div class='owner-statistics-label'>Total Unresolved Issues</div>");
        toClient.println("<div class='owner-statistics-value purple'>" + unresolvedIssues + "</div>");
        toClient.println("</div>");

        toClient.println("</div>");

        toClient.println("</div>");

        toClient.println("</div>");

        toClient.println("</div>");

        toClient.println("</body>");
        toClient.println("</html>");
    }
}
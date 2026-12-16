import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StatisticsData {

     int month;
     int bookings;
     double totalRevenue;
     int evAndAccessible;
     int evOnly;
     int accessibleOnly;
     int neither;

    public StatisticsData(int month, int bookings) {
        this.month = month;
        this.bookings = bookings;
    }

    public StatisticsData(int bookings, double totalRevenue) {
        this.bookings = bookings;
        this.totalRevenue = totalRevenue;
    }

    public StatisticsData(int evAndAccessible, int evOnly, int accessibleOnly, int neither) {
        this.evAndAccessible = evAndAccessible;
        this.evOnly = evOnly;
        this.accessibleOnly = accessibleOnly;
        this.neither = neither;
    }

    public static int getMaxHistoryYear(Connection connection, String idParking) {
        int maxYear = 2025;

        String sql =
            "SELECT MAX(YEAR(Date_Hist)) AS MaxYear " +
            "FROM Historial " +
            "WHERE Id_Parking = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(idParking));

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int year = rs.getInt("MaxYear");

                if (!rs.wasNull()) {
                    maxYear = year;
                }
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return maxYear;
    }

    public static String getPeakHour(Connection connection, String idParking, String selectedMonth, String selectedYear) {
        String sql = "SELECT TOP 1 HOUR(h.Date_Hist) AS PeakHour, COUNT(*) AS Total " +
                     "FROM Historial h " +
                     "WHERE h.Id_Parking = ? ";

        if (!selectedMonth.equals("0")) {
            sql += "AND MONTH(h.Date_Hist) = ? ";
        }

        if (!selectedYear.equals("0")) {
            sql += "AND YEAR(h.Date_Hist) = ? ";
        }

        sql += "GROUP BY HOUR(h.Date_Hist) ORDER BY COUNT(*) DESC";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            int index = 1;
            stmt.setInt(index++, Integer.parseInt(idParking));

            if (!selectedMonth.equals("0")) {
                stmt.setInt(index++, Integer.parseInt(selectedMonth));
            }

            if (!selectedYear.equals("0")) {
                stmt.setInt(index++, Integer.parseInt(selectedYear));
            }

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int hour = rs.getInt("PeakHour");

                rs.close();
                stmt.close();

                return String.format("%02d:00", hour);
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "--:--";
    }

    public static StatisticsData getVehicleStatsByMonth(Connection connection, String idParking, String selectedMonth, String selectedYear) {
        String sql =
            "SELECT " +
            "SUM(IIF(v.Is_Electric='Yes' AND v.Needs_Accessible_Space='Yes', 1, 0)) AS EvAndAccessible, " +
            "SUM(IIF(v.Is_Electric='Yes' AND v.Needs_Accessible_Space='No', 1, 0)) AS EvOnly, " +
            "SUM(IIF(v.Is_Electric='No' AND v.Needs_Accessible_Space='Yes', 1, 0)) AS AccessibleOnly, " +
            "SUM(IIF(v.Is_Electric='No' AND v.Needs_Accessible_Space='No', 1, 0)) AS Neither " +
            "FROM Historial h " +
            "INNER JOIN Vehicles v ON h.Id_vehicle = v.Id_vehicle " +
            "WHERE h.Id_Parking = ? ";

        if (!selectedMonth.equals("0")) {
            sql += "AND MONTH(h.Date_Hist) = ? ";
        }

        if (!selectedYear.equals("0")) {
            sql += "AND YEAR(h.Date_Hist) = ? ";
        }

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            int index = 1;
            stmt.setInt(index++, Integer.parseInt(idParking));

            if (!selectedMonth.equals("0")) {
                stmt.setInt(index++, Integer.parseInt(selectedMonth));
            }

            if (!selectedYear.equals("0")) {
                stmt.setInt(index++, Integer.parseInt(selectedYear));
            }

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                StatisticsData stats = new StatisticsData(
                    rs.getInt("EvAndAccessible"),
                    rs.getInt("EvOnly"),
                    rs.getInt("AccessibleOnly"),
                    rs.getInt("Neither")
                );

                rs.close();
                stmt.close();

                return stats;
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new StatisticsData(0, 0, 0, 0);
    }

    public static StatisticsData getMonthlySummary(Connection connection, String idParking, String selectedMonth, String selectedYear) {
        String sql =
            "SELECT COUNT(*) AS TotalBookings, " +
            "IIF(SUM(b.Total_Price) IS NULL, 0, SUM(b.Total_Price)) AS TotalRevenue " +
            "FROM Historial h " +
            "INNER JOIN Bookings b ON h.Id_Booking = b.Id_Booking " +
            "WHERE h.Id_Parking = ? ";

        if (!selectedMonth.equals("0")) {
            sql += "AND MONTH(h.Date_Hist) = ? ";
        }

        if (!selectedYear.equals("0")) {
            sql += "AND YEAR(h.Date_Hist) = ? ";
        }

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            int index = 1;
            stmt.setInt(index++, Integer.parseInt(idParking));

            if (!selectedMonth.equals("0")) {
                stmt.setInt(index++, Integer.parseInt(selectedMonth));
            }

            if (!selectedYear.equals("0")) {
                stmt.setInt(index++, Integer.parseInt(selectedYear));
            }

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                StatisticsData stats = new StatisticsData(
                    rs.getInt("TotalBookings"),
                    rs.getDouble("TotalRevenue")
                );

                rs.close();
                stmt.close();

                return stats;
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new StatisticsData(0, 0.0);
    }

    public static int getUnresolvedIssuesCount(Connection connection, String idParking, String selectedMonth, String selectedYear) {
        int total = 0;

        String sql =
            "SELECT COUNT(*) AS TotalIssues " +
            "FROM Issues " +
            "WHERE Id_Parking = ? " +
            "AND (Resolved = false OR Resolved = 0) ";

        if (!selectedMonth.equals("0")) {
            sql += "AND MONTH(Report_Date) = ? ";
        }

        if (!selectedYear.equals("0")) {
            sql += "AND YEAR(Report_Date) = ? ";
        }

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            int index = 1;
            stmt.setInt(index++, Integer.parseInt(idParking));

            if (!selectedMonth.equals("0")) {
                stmt.setInt(index++, Integer.parseInt(selectedMonth));
            }

            if (!selectedYear.equals("0")) {
                stmt.setInt(index++, Integer.parseInt(selectedYear));
            }

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                total = rs.getInt("TotalIssues");
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return total;
    }
}
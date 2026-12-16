import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class HistoryData {

    String Date_Hist;
    int Total_hours;
    String License_Plate;
    int Rating;

    HistoryData(String Date_Hist, int Total_hours, String License_Plate, int Rating) {
        this.Date_Hist = Date_Hist;
        this.Total_hours = Total_hours;
        this.License_Plate = License_Plate;
        this.Rating = Rating;
    }

    public static Vector<HistoryData> getHistoryByFilters(Connection connection, String Id_Parking,
                                                          String Date_Hist, String EV_Filter, String Accessible_Filter) {

        Vector<HistoryData> vec = new Vector<HistoryData>();

        String sql = "SELECT h.Date_Hist, h.Total_hours, v.License_Plate, h.Rating "
                   + "FROM Historial h INNER JOIN Vehicles v ON h.Id_vehicle = v.Id_vehicle "
                   + "WHERE h.Id_Parking=? ";

        if (Date_Hist != null && !Date_Hist.equals("")) {
            sql += "AND DATEVALUE(h.Date_Hist)=? "; //DATE VALUE ES UNA FUNCION DE ACCESS QUE SOLO SE QUEDA CON LA FECHA
        }

        if (EV_Filter != null && !EV_Filter.equals("") && !EV_Filter.equals("All")) {
            sql += "AND v.Is_Electric=? ";
        }

        if (Accessible_Filter != null && !Accessible_Filter.equals("") && !Accessible_Filter.equals("All")) {
            sql += "AND v.Needs_Accessible_Space=? ";
        }

        sql += "ORDER BY h.Date_Hist DESC";

        System.out.println("SQL FINAL = " + sql);

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);

            int i = 1;
            stmt.setInt(i, Integer.parseInt(Id_Parking));
            i++;

            if (Date_Hist != null && !Date_Hist.equals("")) {
                java.sql.Date sqlDate = java.sql.Date.valueOf(Date_Hist);
                stmt.setDate(i, sqlDate);
                i++;
            }

            if (EV_Filter != null && !EV_Filter.equals("") && !EV_Filter.equals("All")) {
                stmt.setString(i, EV_Filter);
                i++;
            }

            if (Accessible_Filter != null && !Accessible_Filter.equals("") && !Accessible_Filter.equals("All")) {
                stmt.setString(i, Accessible_Filter);
                i++;
            }

            ResultSet result = stmt.executeQuery();

            while (result.next()) {
                HistoryData h = new HistoryData(
                    result.getString("Date_Hist"),
                    result.getInt("Total_hours"),
                    result.getString("License_Plate"),
                    result.getInt("Rating")
                );

                vec.addElement(h);
            }

            System.out.println("Registros encontrados = " + vec.size());

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return vec;
    }
}
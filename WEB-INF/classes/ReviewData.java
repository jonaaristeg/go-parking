import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Vector;

public class ReviewData { 
    public String Username;
    public int Rating;
    public String Comments;
    public String End_Time; // Cambiado a End_Time

    public ReviewData(String Username, int Rating, String Comments, String End_Time) { 
        this.Username = Username;
        this.Rating = Rating;
        this.Comments = Comments;
        this.End_Time = End_Time;
    }

    public static Vector<ReviewData> getReviewsByParking(Connection connection, String Id_Parking) {
        Vector<ReviewData> vec = new Vector<>();
        if (connection == null) return vec;

        // Seleccionamos b.End_Time en lugar de Start_Time
        String sql = "SELECT u.Username, b.Rating, b.Comments, b.End_Time " +
                     "FROM Bookings b INNER JOIN Users u ON b.Id_User = u.Id_User " +
                     "WHERE b.Id_parking = ? AND b.Rating IS NOT NULL AND b.Comments IS NOT NULL " +
                     "ORDER BY b.End_Time DESC"; 

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(Id_Parking));
            ResultSet rs = stmt.executeQuery();
            while(rs.next()) {
                vec.add(new ReviewData(
                    rs.getString("Username"), 
                    rs.getInt("Rating"), 
                    rs.getString("Comments"),
                    rs.getString("End_Time") 
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return vec;
    }
    
    public static double getAverageRating(Connection connection, String Id_Parking) {
        double avg = 0.0;
        if (connection == null) return avg;

        String sql = "SELECT AVG(Rating) as AvgRating FROM Bookings WHERE Id_parking = ? AND Rating IS NOT NULL";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(Id_Parking));
            ResultSet rs = stmt.executeQuery();
            if(rs.next()) {
                avg = rs.getDouble("AvgRating");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return avg;
    }
}
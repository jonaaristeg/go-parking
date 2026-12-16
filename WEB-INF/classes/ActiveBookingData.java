import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class ActiveBookingData {

    int Id_Booking;
    String Parking_Name;
    String Space_Number;
    String License_Plate;
    String Start_Time;
    String End_Time;
    String Payment_Method;
    double Total_Price;
    String Status;

    ActiveBookingData(int Id_Booking, String Parking_Name, String Space_Number,
                      String License_Plate, String Start_Time, String End_Time,
                      String Payment_Method, double Total_Price, String Status) {
        this.Id_Booking = Id_Booking;
        this.Parking_Name = Parking_Name;
        this.Space_Number = Space_Number;
        this.License_Plate = License_Plate;
        this.Start_Time = Start_Time;
        this.End_Time = End_Time;
        this.Payment_Method = Payment_Method;
        this.Total_Price = Total_Price;
        this.Status = Status;
    }

    public static Vector<ActiveBookingData> getActiveBookingsByUser(Connection connection, String Id_User) {

        Vector<ActiveBookingData> vec = new Vector<ActiveBookingData>();

        String sql = "SELECT b.Id_Booking, p.Parking_name, s.Space_Number, v.License_Plate, " +
                     "b.Start_Time, b.End_Time, b.Payment_Method, b.Total_Price, b.Status " +
                     "FROM ((Bookings b " +
                     "INNER JOIN Parkings p ON b.Id_parking = p.Id_parking) " +
                     "INNER JOIN Spaces s ON b.Id_Space = s.Id_Space) " +
                     "INNER JOIN Vehicles v ON b.Id_vehicle = v.Id_vehicle " +
                     "WHERE b.Id_User = ? AND b.Status = 'Active' " +
                     "ORDER BY b.Start_Time DESC";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(Id_User));
            ResultSet result = stmt.executeQuery();

            while (result.next()) {
                ActiveBookingData ab = new ActiveBookingData(
                    result.getInt("Id_Booking"),
                    result.getString("Parking_name"),
                    result.getString("Space_Number"),
                    result.getString("License_Plate"),
                    result.getString("Start_Time"),
                    result.getString("End_Time"),
                    result.getString("Payment_Method"),
                    result.getDouble("Total_Price"),
                    result.getString("Status")
                );

                vec.addElement(ab);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return vec;
    }
}
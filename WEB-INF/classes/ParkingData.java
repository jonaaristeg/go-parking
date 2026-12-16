import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ParkingData {

    int Id_parking;
    int Id_User;
    String Parking_name;
    String Address;
    int Total_Spaces;
    String EV_Places;
    String Accessible_Places;
    double Price_Per_Hour;
    String Contact_phone;

    ParkingData(int Id_parking, int Id_User, String Parking_name, String Address,
                int Total_Spaces, String EV_Places, String Accessible_Places,
                double Price_Per_Hour, String Contact_phone) {

        this.Id_parking = Id_parking;
        this.Id_User = Id_User;
        this.Parking_name = Parking_name;
        this.Address = Address;
        this.Total_Spaces = Total_Spaces;
        this.EV_Places = EV_Places;
        this.Accessible_Places = Accessible_Places;
        this.Price_Per_Hour = Price_Per_Hour;
        this.Contact_phone = Contact_phone;
    }

 public static ParkingData getParkingByUserId(Connection connection, String Id_User) {
    ParkingData parking = null; //Inicializacion de Parking

    String sql = "SELECT Id_parking, Id_User, Parking_name, Address, Total_Spaces, EV_Places, Accessible_Places, Price_Per_Hour, Contact_phone ";
    sql += "FROM Parkings ";
    sql += "WHERE Id_User=?";

    System.out.println("getParkingByUserId: " + sql);
    System.out.println("Id_User recibido en ParkingData = " + Id_User);

    try {
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, Integer.parseInt(Id_User));

        ResultSet result = stmt.executeQuery(); //En select devuelve un objeto ResultSet

        if (result.next()) { //if porque solo es 1 parking
            System.out.println("PARKING ENCONTRADO");

            parking = new ParkingData(
                    result.getInt("Id_parking"),
                    result.getInt("Id_User"),
                    result.getString("Parking_name"),
                    result.getString("Address"),
                    result.getInt("Total_Spaces"),
                    result.getString("EV_Places"),
                    result.getString("Accessible_Places"),
                    result.getDouble("Price_Per_Hour"),
                    result.getString("Contact_phone")
            );
        }

        if (parking == null) {
            System.out.println("NO SE HA ENCONTRADO PARKING PARA ESE ID_USER");
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return parking;
}

    public static void updateParking(Connection connection, String Id_parking, String Parking_name,
                                 String Address, String Total_Spaces, String EV_Places,
                                 String Accessible_Places, String Price_Per_Hour, String Contact_phone) {

    String sql = "UPDATE Parkings ";
    sql += "SET Parking_name=?, Address=?, Total_Spaces=?, EV_Places=?, Accessible_Places=?, Price_Per_Hour=?, Contact_phone=? ";
    sql += "WHERE Id_parking=?";

    System.out.println("updateParking: " + sql);
    System.out.println("Id_parking = " + Id_parking);
    System.out.println("Parking_name = " + Parking_name);
    System.out.println("Address = " + Address);
    System.out.println("Total_Spaces = " + Total_Spaces);
    System.out.println("EV_Places = " + EV_Places);
    System.out.println("Accessible_Places = " + Accessible_Places);
    System.out.println("Price_Per_Hour = " + Price_Per_Hour);
    System.out.println("Contact_phone = " + Contact_phone);

    try {
        PreparedStatement stmt = connection.prepareStatement(sql);

        stmt.setString(1, Parking_name);
        stmt.setString(2, Address);
        stmt.setInt(3, Integer.parseInt(Total_Spaces));
        stmt.setString(4, EV_Places);
        stmt.setString(5, Accessible_Places);
        stmt.setDouble(6, Double.parseDouble(Price_Per_Hour));
        stmt.setString(7, Contact_phone);
        stmt.setInt(8, Integer.parseInt(Id_parking));

        int rows = stmt.executeUpdate(); //En update deuvelve un numero entero
        System.out.println("Filas actualizadas = " + rows);

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
}
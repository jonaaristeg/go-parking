import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClientData {
    public int Id_User;
    public String Username;
    public String Password;
    public String First_name;
    public String Surname;
    public String DNI;
    public String Phone_Number;
    public String Email;
    public String License_plate;
    public String Is_Electric;
    public String Needs_Accessible_Space;

    public ClientData(int Id_User, String Username, String Password, String First_name, String Surname,
                      String DNI, String Phone_Number, String Email, String License_plate,
                      String Is_Electric, String Needs_Accessible_Space) {
        this.Id_User = Id_User;
        this.Username = Username;
        this.Password = Password;
        this.First_name = First_name;
        this.Surname = Surname;
        this.DNI = DNI;
        this.Phone_Number = Phone_Number;
        this.Email = Email;
        this.License_plate = License_plate;
        this.Is_Electric = Is_Electric;
        this.Needs_Accessible_Space = Needs_Accessible_Space;
    }

    private static String getSafeString(ResultSet rs, String column) throws SQLException {
        String val = rs.getString(column);
        return val == null ? "" : val;
    }

    // --- LOGIN COMPLETO ---
    public static ClientData getClientByFullLogin(Connection connection, String Username, String Password, String License_plate) {
        ClientData client = null;
        if (connection == null) return null;

        String sql = "SELECT u.Id_User, u.Username, u.Password, u.First_name, u.Last_name, u.DNI, u.Phone_Number, u.Email, " +
                     "v.License_plate, v.Is_Electric, v.Needs_Accessible_Space " +
                     "FROM Users u INNER JOIN Vehicles v ON u.Id_User = v.Id_User " +
                     "WHERE u.Username=? AND u.Password=? AND v.License_plate=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, Username);
            stmt.setString(2, Password);
            stmt.setString(3, License_plate);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                client = new ClientData(
                        rs.getInt("Id_User"), getSafeString(rs, "Username"), getSafeString(rs, "Password"),
                        getSafeString(rs, "First_name"), getSafeString(rs, "Last_name"), getSafeString(rs, "DNI"),
                        getSafeString(rs, "Phone_Number"), getSafeString(rs, "Email"), getSafeString(rs, "License_plate"),
                        getSafeString(rs, "Is_Electric"), getSafeString(rs, "Needs_Accessible_Space")
                );
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return client;
    }

    // --- BUSCAR POR ID ---
    public static ClientData getClientByUserId(Connection connection, String Id_User) {
        ClientData client = null;
        if (connection == null) return null;

        String sql = "SELECT u.Id_User, u.Username, u.Password, u.First_name, u.Last_name, u.DNI, u.Phone_Number, u.Email, " +
                     "v.License_plate, v.Is_Electric, v.Needs_Accessible_Space " +
                     "FROM Users u INNER JOIN Vehicles v ON u.Id_User = v.Id_User " +
                     "WHERE u.Id_User=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(Id_User));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                client = new ClientData(
                        rs.getInt("Id_User"), getSafeString(rs, "Username"), getSafeString(rs, "Password"),
                        getSafeString(rs, "First_name"), getSafeString(rs, "Last_name"), getSafeString(rs, "DNI"),
                        getSafeString(rs, "Phone_Number"), getSafeString(rs, "Email"), getSafeString(rs, "License_plate"),
                        getSafeString(rs, "Is_Electric"), getSafeString(rs, "Needs_Accessible_Space")
                );
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return client;
    }

    // --- ACTUALIZAR PERFIL (CORREGIDO PARA EVITAR DATOS VACÍOS) ---
    public static void updateClient(Connection connection, String idUser, String firstName, String surname, String dni, String phone, String email, String licensePlate, String isElectric, String needsAccessible) {
        if (connection == null) return;
        try {
            // 1. Actualizar Users
            String sqlUser = "UPDATE Users SET First_name=?, Last_name=?, DNI=?, Phone_Number=?, Email=? WHERE Id_User=?";
            PreparedStatement stmtUser = connection.prepareStatement(sqlUser);
            stmtUser.setString(1, firstName);
            stmtUser.setString(2, surname);
            stmtUser.setString(3, dni);
            stmtUser.setString(4, phone);
            stmtUser.setString(5, email);
            stmtUser.setInt(6, Integer.parseInt(idUser));
            stmtUser.executeUpdate();

            // 2. Actualizar Vehicles (IMPORTANTE: Aseguramos que los valores sean "Yes" o "No" para que coincidan con tus archivos .txt)
            // Si desde el servlet te llegan null o vacíos, esto previene el error
            String finalElectric = (isElectric != null && (isElectric.equalsIgnoreCase("Yes") || isElectric.equalsIgnoreCase("on") || isElectric.equalsIgnoreCase("true"))) ? "Yes" : "No";
            String finalAccessible = (needsAccessible != null && (needsAccessible.equalsIgnoreCase("Yes") || needsAccessible.equalsIgnoreCase("on") || needsAccessible.equalsIgnoreCase("true"))) ? "Yes" : "No";

            String sqlVeh = "UPDATE Vehicles SET License_plate=?, Is_Electric=?, Needs_Accessible_Space=? WHERE Id_User=?";
            PreparedStatement stmtVeh = connection.prepareStatement(sqlVeh);
            stmtVeh.setString(1, licensePlate);
            stmtVeh.setString(2, finalElectric);
            stmtVeh.setString(3, finalAccessible);
            stmtVeh.setInt(4, Integer.parseInt(idUser));
            stmtVeh.executeUpdate();
            
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
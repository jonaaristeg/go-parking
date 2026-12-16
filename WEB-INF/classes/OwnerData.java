import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OwnerData {

    int Id_User;
    String Username;
    String Password;
    String First_name;
    String Access_Code;

    OwnerData(int Id_User, String Username, String Password, String First_name, String Access_Code) {
        this.Id_User = Id_User;
        this.Username = Username;
        this.Password = Password;
        this.First_name = First_name;
        this.Access_Code = Access_Code;
    }

    public static OwnerData getOwnerByLogin(Connection connection, String Username, String Password, String Access_Code) {
        OwnerData owner = null;
		
if (connection == null) {
    System.out.println("LA CONNECTION LLEGA NULL A OwnerData");
    return null;
}
        String sql = "SELECT Id_User, Username, Password, First_name, Access_Code ";
        sql += "FROM Users ";
        sql += "WHERE Username=? AND Password=? AND Access_Code=?";

        System.out.println("getOwnerByLogin: " + sql);

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, Username);
            stmt.setString(2, Password);
            stmt.setString(3, Access_Code);

            ResultSet result = stmt.executeQuery();

            if (result.next()) {
                owner = new OwnerData(
                        result.getInt("Id_User"),
                        result.getString("Username"),
                        result.getString("Password"),
                        result.getString("First_name"),
                        result.getString("Access_Code")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return owner;
    }
}
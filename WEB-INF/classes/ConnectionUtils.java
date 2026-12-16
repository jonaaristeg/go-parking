import java.sql.Connection;
import java.sql.DriverManager;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;

public class ConnectionUtils {

    public static Connection getConnection(ServletConfig config) throws ServletException {
        Connection connection = null;
        try {
            Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
            String url = "jdbc:odbc:goParking";
            System.out.println("Intentando conectar con: " + url);
            connection = DriverManager.getConnection(url);
            System.out.println("CONNECTION OK");
        } catch(Exception e) {
            System.out.println("ERROR EN CONNECTIONUTILS");
            e.printStackTrace();
        }
        return connection;
    }

    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
            String url = "jdbc:odbc:goParking";
            connection = DriverManager.getConnection(url);
        } catch(Exception e) {
            e.printStackTrace();
        }
        return connection;
    }

    public static Connection close(Connection connection) {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
        return connection;
    }
}

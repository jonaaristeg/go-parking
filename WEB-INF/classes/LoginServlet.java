import java.io.*;
import java.net.URLEncoder;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class LoginServlet extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    // Mantenemos doGet tal y como pediste
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        
        // Configuramos la respuesta para que el navegador sepa que es JSON
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        PrintWriter out = res.getWriter();

        // Parámetros recibidos de la URL (querystring)
        String userType    = req.getParameter("userType"); 
        String username    = req.getParameter("username");
        String password    = req.getParameter("password");
        String parkingCode = req.getParameter("parkingCode");
        String adminCode   = req.getParameter("adminCode");

        boolean loginSuccess = false;
        String redirectUrl = ""; 

        try {
            // 1. Lógica para OWNER
            if ("owner".equals(userType)) {
                OwnerData owner = OwnerData.getOwnerByLogin(connection, username, password, parkingCode);
                if (owner != null) {
                    loginSuccess = true;
                    String encodedName = URLEncoder.encode(owner.First_name, "UTF-8");
                    redirectUrl = "OwnerHome?First_Name=" + encodedName + "&Id_User=" + owner.Id_User;
                }

            // 2. Lógica para DRIVER
            } else if ("driver".equals(userType)) {
                String sql = "SELECT Id_User, First_name FROM Users WHERE Username = ? AND Password = ? AND User_Type = 'Driver'";
                PreparedStatement pstmt = connection.prepareStatement(sql);
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    loginSuccess = true;
                    String idUser = rs.getString("Id_User");
                    String encodedName = URLEncoder.encode(rs.getString("First_name"), "UTF-8");
                    redirectUrl = "ClientHome?First_Name=" + encodedName + "&Id_User=" + idUser;
                }
                rs.close();
                pstmt.close();

            // 3. Lógica para ADMINISTRATOR
            } else if ("administrator".equals(userType)) {
                String sql = "SELECT Id_User, First_name FROM Users WHERE Username = ? AND Password = ? AND Access_Code = ? AND User_Type = 'Administrator'";
                PreparedStatement pstmt = connection.prepareStatement(sql);
                pstmt.setString(1, username);
                pstmt.setString(2, password);
                pstmt.setString(3, adminCode);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    loginSuccess = true;
                    String idUser = rs.getString("Id_User");
                    String encodedName = URLEncoder.encode(rs.getString("First_name"), "UTF-8");
                    redirectUrl = "AdminHome?First_Name=" + encodedName + "&Id_User=" + idUser;
                }
                rs.close();
                pstmt.close();
            }

            // Enviar la respuesta en formato JSON
            if (loginSuccess) {
                out.print("{\"status\": \"success\", \"redirectUrl\": \"" + redirectUrl + "\"}");
            } else {
                out.print("{\"status\": \"error\", \"message\": \"Incorrect Username or Password.\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"status\": \"error\", \"message\": \"Database connection error.\"}");
        } finally {
            out.flush();
        }
    }
}
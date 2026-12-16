import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class DeleteVehicleServlet extends HttpServlet {
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        PrintWriter out = res.getWriter();
        String plate = req.getParameter("License_plate");

        try (Connection conn = ConnectionUtils.getConnection(getServletConfig())) {
            // 1. Obtener Id_vehicle a partir de la matrícula
            int idVehicle = 0;
            PreparedStatement psGet = conn.prepareStatement("SELECT Id_vehicle FROM Vehicles WHERE License_plate = ?");
            psGet.setString(1, plate);
            ResultSet rs = psGet.executeQuery();
            if (rs.next()) idVehicle = rs.getInt("Id_vehicle");
            rs.close(); psGet.close();

            if (idVehicle == 0) {
                out.print("{\"success\": false, \"error\": \"Vehicle not found\"}");
                return;
            }

            // 2. Borrar registros de Historial asociados al vehículo
            PreparedStatement psHistorial = conn.prepareStatement("DELETE FROM Historial WHERE Id_vehicle = ?");
            psHistorial.setInt(1, idVehicle);
            psHistorial.executeUpdate();
            psHistorial.close();

            // 3. Borrar reservas asociadas por Id_vehicle
            PreparedStatement psBookings = conn.prepareStatement("DELETE FROM Bookings WHERE Id_vehicle = ?");
            psBookings.setInt(1, idVehicle);
            psBookings.executeUpdate();
            psBookings.close();

            // 3. Borrar el vehículo
            PreparedStatement psVehicle = conn.prepareStatement("DELETE FROM Vehicles WHERE Id_vehicle = ?");
            psVehicle.setInt(1, idVehicle);
            int rows = psVehicle.executeUpdate();
            psVehicle.close();

            if (rows > 0) {
                out.print("{\"success\": true}");
            } else {
                out.print("{\"success\": false, \"error\": \"Could not delete vehicle\"}");
            }
        } catch (Exception e) {
            out.print("{\"success\": false, \"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
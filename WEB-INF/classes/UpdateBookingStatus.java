import java.io.*;
import java.net.URLEncoder;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class UpdateBookingStatus extends HttpServlet {

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        
        Connection connection = null;
        
        try {
            // Abrimos la conexión segura por cada petición
            connection = ConnectionUtils.getConnection(); 

            // 1. ¿Es una petición para actualizar por medio del botón?
            String action = req.getParameter("action");
            if ("update".equals(action)) {
                processUpdate(connection, req, res);
                return;
            }

            // 2. Si no es el botón, mostramos el Dashboard de HTML
            res.setContentType("text/html; charset=UTF-8");
            PrintWriter toClient = res.getWriter();

            String First_Name = req.getParameter("First_Name");
            String Id_User    = req.getParameter("Id_User");

            if (First_Name == null) First_Name = "Admin";
            String encodedFirstName = URLEncoder.encode(First_Name, "UTF-8");

            int totalActive    = countByStatus(connection, "Active");
            int totalCompleted = countByStatus(connection, "Completed");
            int totalCancelled = countByStatus(connection, "Cancelled");
            int pendingUpdate  = countPendingUpdate(connection);

            toClient.println("<!DOCTYPE html>");
            toClient.println("<html lang='en'>");
            toClient.println("<head>");
            toClient.println("<meta charset='UTF-8'>");
            toClient.println("<title>Update Booking Status</title>");
            toClient.println("<link rel='stylesheet' href='style.css'>");
            toClient.println("<style>");
            toClient.println("  .status-card { background:rgba(255,255,255,0.92); border-radius:16px; padding:20px 28px; box-shadow:0 4px 16px rgba(0,0,0,0.08); margin-bottom:20px; }");
            toClient.println("  .status-table { width:100%; border-collapse:collapse; text-align:center; }");
            toClient.println("  .status-table th { padding:12px; background:linear-gradient(135deg,#2f5d62,#6fa8a3); color:white; font-size:15px; }");
            toClient.println("  .status-table td { padding:12px; border-bottom:1px solid rgba(31,41,55,0.08); font-size:18px; font-weight:800; }");
            toClient.println("  .status-table th:first-child { border-radius:10px 0 0 0; }");
            toClient.println("  .status-table th:last-child  { border-radius:0 10px 0 0; }");
            toClient.println("  .pending-msg { text-align:center; font-size:15px; margin:10px 0 20px 0; }");
            toClient.println("  .toast { display:none; position:fixed; top:28px; right:28px; padding:16px 24px; border-radius:18px; font-weight:800; font-size:15px; box-shadow:0 14px 34px rgba(31,41,55,0.18); z-index:1100; }");
            toClient.println("  .toast-success { background:#ffffff; color:#1e8449; }");
            toClient.println("  .toast-info { background:#ffffff; color:#2f5d62; }");
            toClient.println("</style>");
            toClient.println("</head>");
            toClient.println("<body>");
            toClient.println("<div class='mobile-container'>");
            toClient.println("<div class='header'>");
            toClient.println("  <div class='header-left'>");
            toClient.println("    <img src='logo.png' alt='Logo GOParking'>");
            toClient.println("    <span class='app-name'>goParking</span>");
            toClient.println("  </div>");
            toClient.println("</div>");
            toClient.println("<h2>UPDATE BOOKING STATUS</h2>");

            toClient.println("<div class='status-card'>");
            toClient.println("  <h3 style='text-align:center; margin-top:0;'>Current Status Summary</h3>");
            toClient.println("  <table class='status-table'>");
            toClient.println("    <tr><th>Active</th><th>Completed</th><th>Cancelled</th></tr>");
            toClient.println("    <tr>");
            toClient.println("      <td id='countActive'>"    + totalActive    + "</td>");
            toClient.println("      <td id='countCompleted'>" + totalCompleted + "</td>");
            toClient.println("      <td id='countCancelled'>" + totalCancelled + "</td>");
            toClient.println("    </tr>");
            toClient.println("  </table>");
            toClient.println("</div>");

            toClient.println("<div id='pendingMsg' class='pending-msg'>");
            if (pendingUpdate > 0) {
                toClient.println("  <p style='color:red;'>There are <strong>" + pendingUpdate + "</strong> active booking(s) whose end time has already passed.</p>");
            } else {
                toClient.println("  <p style='color:green;'>All bookings are up to date.</p>");
            }
            toClient.println("</div>");

            toClient.println("<div style='text-align:center; margin-top:10px;'>");
            toClient.println("  <button class='btn-block' onclick='updateNow()'>Update Completed Bookings</button>");
            toClient.println("</div>");

            toClient.println("<div class='bottom-nav'>");
            toClient.println("  <a href='AdminHome?First_Name=" + encodedFirstName + "&Id_User=" + Id_User + "' class='btn-white'>BACK</a>");
            toClient.println("</div>");

            toClient.println("<div class='toast' id='toast'></div>");
            toClient.println("</div></body>");

            toClient.println("<script>");
            toClient.println("  function showToast(msg, type) {");
            toClient.println("    var t = document.getElementById('toast');");
            toClient.println("    t.textContent = msg;");
            toClient.println("    t.className = 'toast ' + (type === 'success' ? 'toast-success' : 'toast-info');");
            toClient.println("    t.style.display = 'block';");
            toClient.println("    setTimeout(function() { t.style.display = 'none'; }, 3000);");
            toClient.println("  }");

            toClient.println("  function updateUI(data) {");
            toClient.println("    document.getElementById('countActive').textContent    = data.active;");
            toClient.println("    document.getElementById('countCompleted').textContent = data.completed;");
            toClient.println("    document.getElementById('countCancelled').textContent = data.cancelled;");
            toClient.println("    var pm = document.getElementById('pendingMsg');");
            toClient.println("    if (data.pending > 0) {");
            toClient.println("      pm.innerHTML = \"<p style='color:red;'>There are <strong>\" + data.pending + \"</strong> active booking(s) whose end time has already passed.</p>\";");
            toClient.println("    } else {");
            toClient.println("      pm.innerHTML = \"<p style='color:green;'>All bookings are up to date.</p>\";");
            toClient.println("    }");
            toClient.println("  }");

            toClient.println("  function updateNow() {");
            toClient.println("    fetch('UpdateBookingStatus?action=update', { method: 'GET' })");
            toClient.println("      .then(response => response.json())");
            toClient.println("      .then(data => {");
            toClient.println("        if (data.success) {");
            toClient.println("          showToast('Updated ' + data.updated + ' bookings successfully!', 'success');");
            toClient.println("          updateUI(data);");
            toClient.println("        } else {");
            toClient.println("          showToast('Error updating bookings.', 'error');");
            toClient.println("        }");
            toClient.println("      })");
            toClient.println("      .catch(error => console.error('Error:', error));");
            toClient.println("  }");

            toClient.println("</script>");
            toClient.println("</html>");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("CRITICAL ERROR en doGet: " + e.getMessage());
        } finally {
            // Siempre cerramos la conexión al finalizar la página
            if (connection != null) {
                try {
                    ConnectionUtils.close(connection);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    private void processUpdate(Connection connection, HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json; charset=UTF-8");
        PrintWriter out = res.getWriter();
        boolean success = false;
        int updatedCount = 0;

        try {
            connection.setAutoCommit(false); 

            // PASO 1: Copiar a Historial
            String insertSql = "INSERT INTO Historial (Id_Booking, Id_Parking, Date_Hist, Total_hours, Id_vehicle, Rating) " +
                               "SELECT " +
                               "  Id_Booking, " +
                               "  Id_parking, " +
                               "  Now(), " +
                               "  DateDiff('h', Start_Time, End_Time), " +
                               "  Id_vehicle, " +
                               "  Rating " +
                               "FROM Bookings WHERE Status = 'Active' AND End_Time < Now()";
            
            try (PreparedStatement psInsert = connection.prepareStatement(insertSql)) {
                psInsert.executeUpdate();
            }

            // PASO 2: Actualizar el Status
            String updateSql = "UPDATE Bookings SET Status = 'Completed' WHERE Status = 'Active' AND End_Time < Now()";
            try (PreparedStatement psUpdate = connection.prepareStatement(updateSql)) {
                updatedCount = psUpdate.executeUpdate();
            }

            connection.commit(); 
            success = true;

        } catch (Exception e) {
            try {
                if (connection != null) connection.rollback(); 
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error procesando actualizacion: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) connection.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }

        int newActive = countByStatus(connection, "Active");
        int newCompleted = countByStatus(connection, "Completed");
        int newCancelled = countByStatus(connection, "Cancelled");
        int newPending = countPendingUpdate(connection);

        out.print("{\"success\": " + success + ", \"updated\": " + updatedCount + 
                  ", \"active\": " + newActive + ", \"completed\": " + newCompleted + 
                  ", \"cancelled\": " + newCancelled + ", \"pending\": " + newPending + "}");
        out.flush();
    }

    private int countByStatus(Connection connection, String status) {
        try (PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM Bookings WHERE Status = ?")) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) { 
                    return rs.getInt(1); 
                }
            }
        } catch (Exception e) { 
            System.err.println("Error al contar el Status '" + status + "': " + e.getMessage());
        }
        return 0;
    }

    private int countPendingUpdate(Connection connection) {
        try (PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM Bookings WHERE Status = 'Active' AND End_Time < Now()");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) { 
                return rs.getInt(1); 
            }
        } catch (Exception e) { 
            System.err.println("Error al contar pendientes: " + e.getMessage());
        }
        return 0;
    }
}
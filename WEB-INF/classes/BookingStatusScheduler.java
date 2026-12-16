import java.sql.*;
import java.util.concurrent.*;
import javax.servlet.*;

public class BookingStatusScheduler implements ServletContextListener {

    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(() -> {
            Connection connection = null;
            try {
                connection = ConnectionUtils.getConnection();
                
                // 1. Iniciamos la transacción manual
                connection.setAutoCommit(false); 

                // 2. Insertar en Historial 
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

                // 3. Actualizar el estado en la tabla Bookings
                String updateSql = "UPDATE Bookings SET Status = 'Completed' " +
                                   "WHERE Status = 'Active' AND End_Time < Now()";
                
                int updated = 0;
                try (PreparedStatement psUpdate = connection.prepareStatement(updateSql)) {
                    updated = psUpdate.executeUpdate();
                }

                // 4. Confirmar la transacción
                connection.commit(); 

                if (updated > 0) {
                    System.out.println("[BookingScheduler] " + updated + " booking(s) marked as Completed and added to Historial.");
                }

            } catch (Exception e) {
                // Si hay un error, revertimos los cambios
                if (connection != null) {
                    try {
                        connection.rollback();
                        System.err.println("[BookingScheduler] Error detected. Transaction rolled back.");
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
                System.err.println("[BookingScheduler] Error: " + e.getMessage());
                e.printStackTrace();
            } finally {
                // Restauramos el autocommit y cerramos la conexión
                if (connection != null) {
                    try {
                        connection.setAutoCommit(true);
                        ConnectionUtils.close(connection);
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        }, 0, 5, TimeUnit.MINUTES);

        System.out.println("[BookingScheduler] Started — runs every 5 minutes.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            System.out.println("[BookingScheduler] Stopped.");
        }
    }
}
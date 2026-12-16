import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class ParkingDetails extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");
        PrintWriter toClient = res.getWriter();

        // 1. Recuperar parámetros
        String Id_User        = req.getParameter("Id_User");
        String License_Plate  = req.getParameter("License_Plate");
        String Id_Parking     = req.getParameter("Id_Parking");
        String startDate      = req.getParameter("startDate");
        String startTime      = req.getParameter("startTime");
        String endTime        = req.getParameter("endTime");
        String Id_Space_Param    = req.getParameter("Id_Space");
        String totalPriceParam   = req.getParameter("totalPrice");

        // 2. Validación de seguridad para evitar NullPointerException
        if (startTime == null || endTime == null || startTime.length() < 2 || endTime.length() < 2) {
            toClient.println("<html><body><p style='color:red; text-align:center;'>");
            toClient.println("Error: Missing or invalid time parameters (startTime/endTime).");
            toClient.println("</p><a href='javascript:history.back()'>Go Back</a></body></html>");
            return; // Detenemos la ejecución aquí
        }

        // 3. Cálculo de horas (Línea 29 corregida)
        int startH = Integer.parseInt(startTime.substring(0, 2));
        int endH   = Integer.parseInt(endTime.substring(0, 2));
        if (endH <= startH) endH += 24;
        int totalHours = endH - startH;

        // --- HTML HEAD ---
        toClient.println("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("<style>");
        toClient.println(".header-row { display:flex; justify-content:space-between; align-items:center; }");
        toClient.println(".info-box { background:#f4f4f4; padding:15px; border-radius:10px; color:black; margin:20px 0; border:1px solid #ddd; }");
        toClient.println(".info-box-selected { background:#eaf4ff; padding:15px; border-radius:10px; color:black; margin:20px 0; border:2px solid #3498db; }");
        toClient.println(".btn-choose { display:block; text-align:center; margin:10px 0; background:#3498db; color:white; padding:10px; border-radius:8px; text-decoration:none; font-weight:bold; }");
        toClient.println("</style>");
        toClient.println("<script>");
        toClient.println("function submitConfirmBookingAjax(event) {");
        toClient.println("  event.preventDefault();");
        toClient.println("  var form = document.getElementById('confirmBookingForm');");
        toClient.println("  var btn = document.getElementById('confirmBookingBtn');");
        toClient.println("  btn.disabled = true;");
        toClient.println("  btn.textContent = 'Processing...';");
        toClient.println("  var params = new URLSearchParams(new FormData(form)).toString();");
        toClient.println("  fetch('ConfirmBookingAjax?' + params)");
        toClient.println("  .then(function(r) { return r.json(); })");
        toClient.println("  .then(function(data) {");
        toClient.println("    btn.disabled = false;");
        toClient.println("    btn.textContent = 'Confirm Booking';");
        toClient.println("    if (data.ok) {");
        toClient.println("      document.getElementById('modalParking').textContent  = document.getElementById('summaryParking').value;");
        toClient.println("      document.getElementById('modalSpace').textContent    = document.getElementById('summarySpace').value;");
        toClient.println("      document.getElementById('modalSchedule').textContent = document.getElementById('summarySchedule').value;");
        toClient.println("      document.getElementById('modalPrice').textContent    = document.getElementById('summaryPrice').value;");
        toClient.println("      document.getElementById('bookingConfirmModal').style.display = 'flex';");
        toClient.println("    } else {");
        toClient.println("      alert(data.message || 'Error confirming booking.');");
        toClient.println("    }");
        toClient.println("  })");
        toClient.println("  .catch(function() {");
        toClient.println("    btn.disabled = false;");
        toClient.println("    btn.textContent = 'Confirm Booking';");
        toClient.println("    alert('Connection error. Please try again.');");
        toClient.println("  });");
        toClient.println("}");
        toClient.println("function closeBookingConfirmModal() {");
        toClient.println("  document.getElementById('bookingConfirmModal').style.display = 'none';");
        toClient.println("  var idUser = document.querySelector('input[name=Id_User]').value;");
        toClient.println("  var firstName = document.querySelector('input[name=First_Name]') ? document.querySelector('input[name=First_Name]').value : '';");
        toClient.println("  window.location.href = 'ClientHome?Id_User=' + encodeURIComponent(idUser) + '&First_Name=' + encodeURIComponent(firstName);");
        toClient.println("}");
        toClient.println("</script>");
        toClient.println("</head><body><div class='mobile-container'>");

        try {
            // 1. Determinar tipo de plaza según vehículo
            String targetType = "Standard";
            PreparedStatement psV = connection.prepareStatement(
                "SELECT Is_Electric, Needs_Accessible_Space FROM Vehicles WHERE License_Plate = ?");
            psV.setString(1, License_Plate);
            ResultSet rsV = psV.executeQuery();
            if (rsV.next()) {
                boolean isElec = "Yes".equalsIgnoreCase(rsV.getString("Is_Electric"));
                boolean isAcc  = "Yes".equalsIgnoreCase(rsV.getString("Needs_Accessible_Space"));
                if (isElec && isAcc) targetType = "Full";
                else if (isElec)     targetType = "Electric";
                else if (isAcc)      targetType = "Accessible";
            }
            rsV.close(); psV.close();

            // 2. Determinar plaza e idSpace
            String startDT = startDate + " " + startTime + ":00";
            String endDT   = startDate + " " + endTime   + ":00";

            int idSpace = 0;
            String spaceNum = "";
            double totalPrice = 0.0;
            boolean spaceChosenManually = false;

            if (Id_Space_Param != null && !Id_Space_Param.isEmpty()) {
                // Plaza elegida manualmente
                idSpace = Integer.parseInt(Id_Space_Param);
                totalPrice = Double.parseDouble(totalPriceParam);
                spaceChosenManually = true;

                PreparedStatement psSel = connection.prepareStatement(
                    "SELECT Space_Number FROM Spaces WHERE Id_Space = ?");
                psSel.setInt(1, idSpace);
                ResultSet rsSel = psSel.executeQuery();
                if (rsSel.next()) spaceNum = rsSel.getString("Space_Number");
                rsSel.close(); psSel.close();

            } else {
                // Plaza asignada automáticamente
                String sqlSpace = "SELECT TOP 1 Id_Space, Space_Number FROM Spaces WHERE Id_parking = ? AND Space_Type = ? " +
                                  "AND Id_Space NOT IN (SELECT Id_Space FROM Bookings WHERE (Start_Time < ?) AND (End_Time > ?) AND Status <> 'Cancelled')";
                PreparedStatement psS = connection.prepareStatement(sqlSpace);
                psS.setInt(1, Integer.parseInt(Id_Parking));
                psS.setString(2, targetType);
                psS.setString(3, endDT);
                psS.setString(4, startDT);
                ResultSet rsS = psS.executeQuery();

                if (rsS.next()) {
                    idSpace   = rsS.getInt("Id_Space");
                    spaceNum  = rsS.getString("Space_Number");
                }
                rsS.close(); psS.close();
            }

            if (idSpace > 0) {
                // 3. Info del parking
                PreparedStatement psP = connection.prepareStatement("SELECT * FROM Parkings WHERE Id_parking = ?");
                psP.setInt(1, Integer.parseInt(Id_Parking));
                ResultSet rsP = psP.executeQuery();

                if (rsP.next()) {
                    double pricePerHour = rsP.getDouble("Price_Per_Hour");
                    String parkingName  = rsP.getString("Parking_name");
                    String parkingAddr  = rsP.getString("Address");
                    String contactVal   = rsP.getString("Contact_phone");
                    if (contactVal == null) contactVal = "Not available";

                    if (!spaceChosenManually) {
                        totalPrice = pricePerHour * totalHours;
                    }

                    String formattedPrice = String.format("%.2f", totalPrice).replace('.', ',');

                    // 4. Rating medio
                    double avgRating = 0.0;
                    PreparedStatement psR = connection.prepareStatement(
                        "SELECT AVG(Rating) as media FROM Bookings WHERE Id_parking = ? AND Rating IS NOT NULL");
                    psR.setInt(1, Integer.parseInt(Id_Parking));
                    ResultSet rsR = psR.executeQuery();
                    if (rsR.next()) avgRating = rsR.getDouble("media");
                    rsR.close(); psR.close();
                    String ratingDisplay = (avgRating == 0) ? "No ratings yet" : String.format("%.1f", avgRating);

                    // --- HTML OUTPUT ---
                    toClient.println("<div class='header-row'>");
                    toClient.println("<h2>" + parkingName + "</h2>");
                    toClient.println("<a href='ParkingOpinions?Id_Parking=" + Id_Parking + "' class='btn-white' style='margin:0; padding:5px 10px;'>View Opinions</a>");
                    toClient.println("</div>");

                    toClient.println("<p><b>Rating:</b> " + ratingDisplay + " / 5</p>");
                    toClient.println("<p><b>Address:</b> " + parkingAddr + "</p>");
                    toClient.println("<p><b>Contact:</b> " + contactVal + "</p>");

                    if (spaceChosenManually) {
                        toClient.println("<div class='info-box-selected'>");
                        toClient.println("<p><b>Selected Space:</b> <span style='color:#3498db; font-weight:bold;'>" + spaceNum + " (" + targetType + ")</span></p>");
                    } else {
                        toClient.println("<div class='info-box'>");
                        toClient.println("<p><b>Assigned Space:</b> <span style='color:green; font-weight:bold;'>" + spaceNum + " (" + targetType + ")</span></p>");
                    }
                    toClient.println("<p><b>Schedule:</b> " + startTime + " - " + endTime + " (" + totalHours + "h)</p>");

                    if (spaceChosenManually) {
                        double basePrice = pricePerHour * totalHours;
                        toClient.println("<p><b>Base price:</b> " + String.format("%.2f", basePrice).replace('.', ',') + " &euro;</p>");
                        toClient.println("<p><b>Space selection fee:</b> +0,50 &euro;</p>");
                    }

                    toClient.println("<p style='font-size:1.1em;'><b>Total Price (Euros): " + formattedPrice + " &euro;</b></p>");
                    toClient.println("</div>");

                    if (!spaceChosenManually) {
                        toClient.println("<a href='SpaceSelector?Id_User=" + Id_User +
                            "&License_Plate=" + License_Plate +
                            "&Id_Parking=" + Id_Parking +
                            "&startDate=" + startDate +
                            "&startTime=" + startTime +
                            "&endTime=" + endTime +
                            "&totalPrice=" + totalPrice +
                            "' class='btn-choose'>Choose your space (+0,50 &euro;)</a>");
                    }

                    toClient.println("<form id='confirmBookingForm' action='ConfirmBooking' method='GET' onsubmit='submitConfirmBookingAjax(event)'>");
                    toClient.println("<input type='hidden' name='Id_User' value='" + Id_User + "'>");
                    toClient.println("<input type='hidden' name='Id_Parking' value='" + Id_Parking + "'>");
                    toClient.println("<input type='hidden' name='Id_Space' value='" + idSpace + "'>");
                    toClient.println("<input type='hidden' name='License_Plate' value='" + License_Plate + "'>");
                    toClient.println("<input type='hidden' name='startDate' value='" + startDate + "'>");
                    toClient.println("<input type='hidden' name='startTime' value='" + startTime + "'>");
                    toClient.println("<input type='hidden' name='endTime' value='" + endTime + "'>");
                    toClient.println("<input type='hidden' name='totalPrice' value='" + totalPrice + "'>");
                    // Datos extra para el modal de confirmación
                    toClient.println("<input type='hidden' id='summaryParking' value='" + parkingName.replace("'", "&#39;") + "'>");
                    toClient.println("<input type='hidden' id='summarySpace' value='" + spaceNum.replace("'", "&#39;") + "'>");
                    toClient.println("<input type='hidden' id='summarySchedule' value='" + startTime + " - " + endTime + "'>");
                    toClient.println("<input type='hidden' id='summaryPrice' value='" + formattedPrice + "'>");

                    toClient.println("<label>Payment Method:</label><br>");
                    toClient.println("<select name='paymentMethod' style='width:100%; padding:10px; margin:10px 0;'>");
                    toClient.println("<option value='Bizum'>Bizum</option>");
                    toClient.println("<option value='PayPal'>PayPal</option>");
                    toClient.println("<option value='Credit Card'>Credit Card</option>");
                    toClient.println("<option value='Cash in the establishment'>Cash in the establishment</option>");
                    toClient.println("</select>");
                    toClient.println("<button type='submit' id='confirmBookingBtn' class='btn-white' style='background:#2ecc71; color:white; width:100%; border:none;'>Confirm Booking</button>");
                    toClient.println("</form>");

                    // Modal de confirmación con resumen
                    toClient.println("<div id='bookingConfirmModal' style='display:none; position:fixed; z-index:200; left:0; top:0; width:100%; height:100%; background:rgba(0,0,0,0.5); justify-content:center; align-items:center;'>");
                    toClient.println("<div style='background:white; border-radius:12px; padding:28px; max-width:340px; width:90%; text-align:center; color:black;'>");
                    toClient.println("<h2 style='color:#2ecc71; margin-top:0;'>&#10003; Booking Confirmed!</h2>");
                    toClient.println("<div style='background:#f4f4f4; border-radius:8px; padding:14px; text-align:left; margin:12px 0; font-size:0.95em;'>");
                    toClient.println("<p style='margin:6px 0;'><b>Parking:</b> <span id='modalParking'></span></p>");
                    toClient.println("<p style='margin:6px 0;'><b>Space:</b> <span id='modalSpace'></span></p>");
                    toClient.println("<p style='margin:6px 0;'><b>Schedule:</b> <span id='modalSchedule'></span></p>");
                    toClient.println("<p style='margin:6px 0;'><b>Total Price:</b> <span id='modalPrice'></span> &euro;</p>");
                    toClient.println("</div>");
                    toClient.println("<button type='button' onclick='closeBookingConfirmModal()' style='background:#2ecc71; color:white; border:none; border-radius:8px; padding:12px 30px; font-size:1em; cursor:pointer; font-weight:bold; margin-top:8px;'>OK</button>");
                    toClient.println("</div>");
                    toClient.println("</div>");
                }
                rsP.close(); psP.close();

            } else {
                toClient.println("<div style='background:#fee; border:1px solid #f99; padding:20px; border-radius:10px; text-align:center; margin-top:20px;'>");
                toClient.println("<h3 style='color:red;'>NO SPACES AVAILABLE</h3>");
                toClient.println("<p>Sorry, there are no " + targetType + " spaces for this schedule.</p>");
                toClient.println("</div>");
            }

            toClient.println("<br><a href='javascript:history.back()' class='btn-white' style='display:block; text-align:center;'>Go Back</a>");

        } catch (Exception e) {
            toClient.println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
            e.printStackTrace(); // Esto ayuda a ver errores de SQL en la consola del servidor
        }

        toClient.println("</div></body></html>");
    }
}
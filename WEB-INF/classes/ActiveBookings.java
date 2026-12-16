import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.Connection;
import java.util.Vector;

public class ActiveBookings extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");

        PrintWriter toClient = res.getWriter();

        String Id_User = req.getParameter("Id_User");
        String First_Name = req.getParameter("First_Name");

        if (Id_User == null) Id_User = "";
        if (First_Name == null) First_Name = "";

        Vector<ActiveBookingData> vec = ActiveBookingData.getActiveBookingsByUser(connection, Id_User);

        toClient.println("<!DOCTYPE html>");
        toClient.println("<html lang='en'>");
        toClient.println("<head>");
        toClient.println("<meta charset='UTF-8'>");
        toClient.println("<title>Active Bookings</title>");
        toClient.println("<link rel='stylesheet' href='style.css'>");
        toClient.println("</head>");
        toClient.println("<body>");

        toClient.println("<div class='mobile-container no-header'>");
		toClient.println("<div class='active-page-header'>");
		toClient.println("<div class='active-page-spacer'></div>");
		toClient.println("<h2>ACTIVE BOOKINGS</h2>");
		toClient.println("<a href='ClientHome?First_Name=" + escapeHtml(First_Name) + "&Id_User=" + escapeHtml(Id_User) + "' class='btn-white active-header-back'>BACK</a>");
		toClient.println("</div>");

        if (vec.size() == 0) {
            toClient.println("<p style='text-align:center;'>You have no active bookings.</p>");
        } else {
            for (int i = 0; i < vec.size(); i++) {
                ActiveBookingData ab = (ActiveBookingData) vec.elementAt(i);
                String formattedPrice = String.format("%.2f", ab.Total_Price).replace('.', ',');

                toClient.println("<div class='active-booking-card' id='booking-card-" + ab.Id_Booking + "'>");

                toClient.println("<div class='active-booking-top'>");
                toClient.println("<div class='active-booking-id'>Booking ID: " + ab.Id_Booking + "</div>");
                toClient.println("<div class='active-booking-price' id='price-" + ab.Id_Booking + "'>Total price: " + formattedPrice + " &euro;</div>");
                toClient.println("</div>");

                toClient.println("<div class='active-booking-grid'>");

                toClient.println("<div class='active-booking-field'>");
                toClient.println("<span>Parking</span>");
                toClient.println("<strong>" + escapeHtml(ab.Parking_Name) + "</strong>");
                toClient.println("</div>");

                toClient.println("<div class='active-booking-field'>");
                toClient.println("<span>Space</span>");
                toClient.println("<strong>" + escapeHtml(ab.Space_Number) + "</strong>");
                toClient.println("</div>");

                toClient.println("<div class='active-booking-field'>");
                toClient.println("<span>Vehicle</span>");
                toClient.println("<strong>" + escapeHtml(ab.License_Plate) + "</strong>");
                toClient.println("</div>");

                toClient.println("<div class='active-booking-field'>");
                toClient.println("<span>Payment method</span>");
                toClient.println("<strong>" + escapeHtml(ab.Payment_Method) + "</strong>");
                toClient.println("</div>");

                toClient.println("</div>");

                toClient.println("<div class='active-booking-times'>");

                toClient.println("<div>");
                toClient.println("<span>Start</span>");
                toClient.println("<strong id='start-" + ab.Id_Booking + "'>" + escapeHtml(ab.Start_Time) + "</strong>");
                toClient.println("</div>");

                toClient.println("<div>");
                toClient.println("<span>End</span>");
                toClient.println("<strong id='end-" + ab.Id_Booking + "'>" + escapeHtml(ab.End_Time) + "</strong>");
                toClient.println("</div>");

                toClient.println("</div>");

                toClient.println("<div class='active-booking-actions'>");

                toClient.println("<button type='button' class='active-update-btn' onclick=\"openUpdateModal('" + ab.Id_Booking + "')\">Update</button>");
                toClient.println("<button type='button' class='active-cancel-btn' onclick=\"cancelBooking('" + ab.Id_Booking + "')\">Cancel</button>");

                toClient.println("</div>");
                toClient.println("</div>");
            }
        }



        toClient.println("</div>");

        // MODAL UPDATE
        toClient.println("<div id='updateModal' class='modal-overlay'>");
        toClient.println("<div class='modal-box update-modal-box'>");
        toClient.println("<div id='updateModalContent'></div>");
        toClient.println("</div>");
        toClient.println("</div>");

        // MODAL CANCEL
        toClient.println("<div id='cancelModal' class='modal-overlay'>");
        toClient.println("<div class='modal-box'>");
        toClient.println("<h2>Correctly cancelled</h2>");
        toClient.println("<p class='modal-text'>The booking has been cancelled successfully.</p>");
        toClient.println("<div class='modal-actions'>");
        toClient.println("<button type='button' class='btn-confirm' onclick='closeCancelModal()'>OK</button>");
        toClient.println("</div>");
        toClient.println("</div>");
        toClient.println("</div>");

        toClient.println("<script>");

        toClient.println("var cancelledBookingId = null;");

        toClient.println("function openUpdateModal(idBooking) {");
        toClient.println("  var modal = document.getElementById('updateModal');");
        toClient.println("  var content = document.getElementById('updateModalContent');");
        toClient.println("  modal.style.display = 'flex';");
        toClient.println("  content.innerHTML = '<p style=\"text-align:center;\">Loading...</p>';");
        toClient.println("  fetch('UpdateBookingForm?ajax=true&Id_Booking=' + encodeURIComponent(idBooking) + '&Id_User=' + encodeURIComponent('" + escapeJs(Id_User) + "') + '&First_Name=' + encodeURIComponent('" + escapeJs(First_Name) + "'))");
        toClient.println("    .then(function(response) { return response.text(); })");
        toClient.println("    .then(function(html) { content.innerHTML = html; })");
        toClient.println("    .catch(function() { content.innerHTML = '<p>Error loading form.</p>'; });");
        toClient.println("}");

        toClient.println("function closeUpdateModal() {");
        toClient.println("  document.getElementById('updateModal').style.display = 'none';");
        toClient.println("}");

        toClient.println("function submitUpdateBooking(event) {");
        toClient.println("  event.preventDefault();");
        toClient.println("  var form = document.getElementById('updateBookingAjaxForm');");
        toClient.println("  var formData = new FormData(form);");

        toClient.println("  fetch('UpdateBooking', {");
        toClient.println("    method: 'POST',");
        toClient.println("    body: new URLSearchParams(formData)");
        toClient.println("  })");
        toClient.println("  .then(function(response) { return response.json(); })");
        toClient.println("  .then(function(data) {");
        toClient.println("    if (!data.ok) { alert(data.message); return; }");

        toClient.println("    document.getElementById('start-' + data.idBooking).textContent = data.startTime;");
        toClient.println("    document.getElementById('end-' + data.idBooking).textContent = data.endTime;");
        toClient.println("    document.getElementById('price-' + data.idBooking).innerHTML = 'Total price: ' + data.totalPrice;");

        toClient.println("    closeUpdateModal();");
        toClient.println("  })");
        toClient.println("  .catch(function() { alert('Error updating booking.'); });");
        toClient.println("}");

        toClient.println("function cancelBooking(idBooking) {");
        toClient.println("  cancelledBookingId = idBooking;");
        toClient.println("  var params = new URLSearchParams();");
        toClient.println("  params.append('ajax', 'true');");
        toClient.println("  params.append('Id_Booking', idBooking);");
        toClient.println("  params.append('Id_User', '" + escapeJs(Id_User) + "');");
        toClient.println("  params.append('First_Name', '" + escapeJs(First_Name) + "');");

        toClient.println("  fetch('CancelBooking', {");
        toClient.println("    method: 'POST',");
        toClient.println("    body: params");
        toClient.println("  })");
        toClient.println("  .then(function(response) { return response.json(); })");
        toClient.println("  .then(function(data) {");
        toClient.println("    if (data.ok) {");
        toClient.println("      document.getElementById('cancelModal').style.display = 'flex';");
        toClient.println("    } else { alert(data.message); }");
        toClient.println("  })");
        toClient.println("  .catch(function() { alert('Error cancelling booking.'); });");
        toClient.println("}");

        toClient.println("function closeCancelModal() {");
        toClient.println("  document.getElementById('cancelModal').style.display = 'none';");
        toClient.println("  if (cancelledBookingId != null) {");
        toClient.println("    var card = document.getElementById('booking-card-' + cancelledBookingId);");
        toClient.println("    if (card) card.remove();");
        toClient.println("  }");
        toClient.println("}");

        toClient.println("</script>");

        toClient.println("</body>");
        toClient.println("</html>");

        toClient.close();
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    private String escapeJs(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("'", "\\'")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "");
    }
}
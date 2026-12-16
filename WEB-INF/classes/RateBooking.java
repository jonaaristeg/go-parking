import java.io.*;
import java.net.URLEncoder;
import javax.servlet.*;
import javax.servlet.http.*;

public class RateBooking extends HttpServlet {

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");

        PrintWriter out = res.getWriter();

        String bookingId = req.getParameter("Id_Booking");
        String idUser = req.getParameter("Id_User");
        String firstName = req.getParameter("First_Name");

        if (bookingId == null) bookingId = "";
        if (idUser == null) idUser = "";
        if (firstName == null) firstName = "";

        if ("true".equals(req.getParameter("ajax"))) {
            printRatingForm(out, bookingId, idUser, firstName);
        } else {
            String encodedFirstName = URLEncoder.encode(firstName, "UTF-8");

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Rate Booking</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='mobile-container no-header'>");

            printRatingForm(out, bookingId, idUser, firstName);

            out.println("<div style='text-align:center;'>");
            out.println("<a href='HistoryClient?First_Name=" + encodedFirstName + "&Id_User=" + idUser + "' class='btn-white'>Back</a>");
            out.println("</div>");

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");
        }

        out.close();
    }

    private void printRatingForm(PrintWriter out, String bookingId, String idUser, String firstName) {

        out.println("<h2 style='margin-top:0;'>Rate your booking</h2>");
        out.println("<p class='rate-title'>Choose your rating</p>");

        out.println("<form id='ratingAjaxForm' onsubmit='submitRatingAjax(event)'>");

        out.println("<input type='hidden' name='ajax' value='true'>");
        out.println("<input type='hidden' name='Id_Booking' value='" + escapeHtml(bookingId) + "'>");
        out.println("<input type='hidden' name='Id_User' value='" + escapeHtml(idUser) + "'>");
        out.println("<input type='hidden' name='First_Name' value='" + escapeHtml(firstName) + "'>");

        out.println("<div class='stars'>");
        out.println("<input type='radio' id='star5' name='Rating' value='5' required>");
        out.println("<label for='star5'>&#9733;</label>");

        out.println("<input type='radio' id='star4' name='Rating' value='4'>");
        out.println("<label for='star4'>&#9733;</label>");

        out.println("<input type='radio' id='star3' name='Rating' value='3'>");
        out.println("<label for='star3'>&#9733;</label>");

        out.println("<input type='radio' id='star2' name='Rating' value='2'>");
        out.println("<label for='star2'>&#9733;</label>");

        out.println("<input type='radio' id='star1' name='Rating' value='1'>");
        out.println("<label for='star1'>&#9733;</label>");
        out.println("</div>");

        out.println("<div class='comments-box'>");
        out.println("<label for='Comments'><strong>Comments</strong></label>");
        out.println("<textarea id='Comments' name='Comments' placeholder='Write your comments here...'></textarea>");
        out.println("</div>");

        out.println("<div class='modal-actions'>");
        out.println("<button type='button' class='btn-white' onclick='closeRatingModal()'>Cancel</button>");
        out.println("<button type='submit' class='btn-confirm'>Save</button>");
        out.println("</div>");

        out.println("</form>");
    }

    private String escapeHtml(String text) {
        if (text == null) return "";

        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
}
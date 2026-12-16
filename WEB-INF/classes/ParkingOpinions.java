import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.Connection;
import java.util.Vector;

public class ParkingOpinions extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");
        PrintWriter toClient = res.getWriter();

        String Id_Parking = req.getParameter("Id_Parking");
        String Id_User    = req.getParameter("Id_User");
        String First_Name = req.getParameter("First_Name");

        Vector<ReviewData> reviews = ReviewData.getReviewsByParking(connection, Id_Parking);

        toClient.println("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>");
        toClient.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        toClient.println("<title>Opinions</title><link rel='stylesheet' href='style.css'></head><body>");
        toClient.println("<div class='mobile-container'>");

        toClient.println("<div style='margin-bottom:15px;'>");
        toClient.println("<a href='ClientHome' class='btn-white' style='display:inline-block; text-decoration:none;'>&#8592; Back to Home</a>");
        toClient.println("</div>");

        toClient.println("<h2>USER REVIEWS</h2>");

        toClient.println("<div style='background:#f4f4f4; padding:10px; border-radius:8px; margin-bottom:20px;'>");
        toClient.println("<div style='display:flex; justify-content:space-between; align-items:center;'>");
        toClient.println("<label style='color:#333; font-weight:bold;'>Order by:</label>");
        toClient.println("<select id='sortSelect' onchange='sortReviews(this.value)' style='padding:5px; border-radius:5px;'>");
        toClient.println("<option value='recent'>Most Recent</option>");
        toClient.println("<option value='best'>Highest Rated</option>");
        toClient.println("<option value='worst'>Lowest Rated</option>");
        toClient.println("</select>");
        toClient.println("</div></div>");

        toClient.println("<div id='reviewsContainer'>");

        if (reviews == null || reviews.isEmpty()) {
            toClient.println("<p style='text-align:center;'>No reviews yet for this parking.</p>");
        } else {
            for (ReviewData r : reviews) {
                String stars = "";
                for (int s = 1; s <= 5; s++) {
                    stars += (s <= r.Rating)
                        ? "<span style='color:#FFD700;'>&#9733;</span>"
                        : "<span style='color:#ccc;'>&#9734;</span>";
                }
                toClient.println("<div class='review-card' data-rating='" + r.Rating + "' data-date='" + r.End_Time + "'>");
                toClient.println("<div style='display:flex; justify-content:space-between; align-items:center;'>");
                toClient.println("<strong style='font-size:1.1em;'>" + r.Username + "</strong>");
                toClient.println("<div style='font-size:1.2em;'>" + stars + "</div>");
                toClient.println("</div>");
                toClient.println("<p style='font-size:0.85em; color:#888; margin:5px 0;'>Finished on: " + r.End_Time + "</p>");
                toClient.println("<p style='margin-top:10px; line-height:1.4; color:#444;'><i>\"" + r.Comments + "\"</i></p>");
                toClient.println("</div>");
            }
        }

        toClient.println("</div>");

        toClient.println("<style>");
        toClient.println(".review-card { background:white; padding:15px; margin-bottom:15px; border-radius:8px; color:black; box-shadow:0 2px 4px rgba(0,0,0,0.1); border:1px solid #eee; }");
        toClient.println("#reviewsContainer { transition: opacity 0.2s; }");
        toClient.println("</style>");

        toClient.println("<script>");
        toClient.println("function sortReviews(order) {");
        toClient.println("  var container = document.getElementById('reviewsContainer');");
        toClient.println("  var cards = Array.from(container.getElementsByClassName('review-card'));");
        toClient.println("  cards.sort(function(a, b) {");
        toClient.println("    if (order === 'best') {");
        toClient.println("      return parseInt(b.dataset.rating) - parseInt(a.dataset.rating);");
        toClient.println("    } else if (order === 'worst') {");
        toClient.println("      return parseInt(a.dataset.rating) - parseInt(b.dataset.rating);");
        toClient.println("    } else {");
        toClient.println("      return b.dataset.date.localeCompare(a.dataset.date);");
        toClient.println("    }");
        toClient.println("  });");
        toClient.println("  container.style.opacity = '0';");
        toClient.println("  setTimeout(function() {");
        toClient.println("    cards.forEach(function(card) { container.appendChild(card); });");
        toClient.println("    container.style.opacity = '1';");
        toClient.println("  }, 150);");
        toClient.println("}");
        toClient.println("</script>");

        toClient.println("</div></body></html>");
        toClient.close();
    }
}

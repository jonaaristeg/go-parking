import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.Connection;
import java.util.Vector;

public class OwnerHistoryAjax extends HttpServlet {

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
        String Date_Hist = req.getParameter("Date_Hist");
        String EV_Filter = req.getParameter("EV_Filter");
        String Accessible_Filter = req.getParameter("Accessible_Filter");

        ParkingData parking = ParkingData.getParkingByUserId(connection, Id_User);

        Vector<HistoryData> vec = new Vector<HistoryData>();

        if (parking != null) {
            vec = HistoryData.getHistoryByFilters(
                connection,
                String.valueOf(parking.Id_parking),
                Date_Hist,
                EV_Filter,
                Accessible_Filter
            );
        }

        if (vec.size() == 0) {
            toClient.println("<tr>");
            toClient.println("<td colspan='4' style='text-align:center;'>No history found</td>");
            toClient.println("</tr>");
        } else {
            for (int i = 0; i < vec.size(); i++) {
                HistoryData h = vec.elementAt(i);

                toClient.println("<tr>");
                toClient.println("<td>" + h.Date_Hist + "</td>");
                toClient.println("<td>" + h.Total_hours + "h</td>");
                toClient.println("<td>" + (h.License_Plate == null ? "-" : h.License_Plate) + "</td>");
                toClient.println("<td>" + h.Rating + "/5</td>");
                toClient.println("</tr>");
            }
        }

        toClient.close();
    }
}
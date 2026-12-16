import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class ResolveIssueAjax extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/plain; charset=UTF-8");

        PrintWriter out = res.getWriter();

        String idIssue = req.getParameter("idIssue");

        if (idIssue != null && !idIssue.equals("")) {
            IssueData.resolveIssue(connection, idIssue);
            out.print("OK");
        } else {
            out.print("ERROR");
        }

        out.close();
    }
}
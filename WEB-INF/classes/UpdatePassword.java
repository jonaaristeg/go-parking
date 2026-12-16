import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class UpdatePassword extends HttpServlet {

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

        String username = req.getParameter("username");

        try {
            if (username == null || username.trim().isEmpty()) {
                renderForm(toClient, null);
            } else {
                String lastPassword    = req.getParameter("lastPassword");
                String newPassword     = req.getParameter("newPassword");
                String confirmPassword = req.getParameter("confirmPassword");

                if (newPassword == null || !newPassword.equals(confirmPassword)) {
                    renderForm(toClient, "New passwords do not match.");
                    return;
                }

                if (newPassword.trim().isEmpty()) {
                    renderForm(toClient, "New password cannot be empty.");
                    return;
                }

                String sql = "UPDATE Users SET Password=? WHERE Username=? AND Password=?";
                PreparedStatement ps = connection.prepareStatement(sql);
                ps.setString(1, newPassword);
                ps.setString(2, username.trim());
                ps.setString(3, lastPassword);

                int rowsUpdated = ps.executeUpdate();
                ps.close();

                if (rowsUpdated > 0) {
                    res.sendRedirect("login.html");
                } else {
                    renderForm(toClient, "Incorrect username or current password.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            renderForm(toClient, "Server error: " + e.getMessage());
        }
    }

    private void renderForm(PrintWriter out, String errorMsg) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("  <meta charset='UTF-8'>");
        out.println("  <title>Update Password</title>");
        out.println("  <link rel='stylesheet' href='style.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='mobile-container'>");
        out.println("  <div class='header'>");
        out.println("    <div class='header-left'>");
        out.println("      <img src='logo.png' alt='Logo GOParking'>");
        out.println("      <span class='app-name'>goParking</span>");
        out.println("    </div>");
        out.println("  </div>");
        out.println("  <h2>UPDATE PASSWORD</h2>");

        if (errorMsg != null) {
            out.println("  <p style='color:red; text-align:center;'>" + escapeHtml(errorMsg) + "</p>");
        }

        out.println("  <form action='UpdatePassword' method='GET'>");

        out.println("  <div class='form-group'>");
        out.println("    <label>Username:</label>");
        out.println("    <input type='text' name='username' required>");
        out.println("  </div>");

        out.println("  <div class='form-group'>");
        out.println("    <label>Current Password:</label>");
        out.println("    <div class='input-wrapper'>");
        out.println("      <input type='password' name='lastPassword' id='lastPassword' required>");
        out.println("      <button type='button' class='toggle-eye' onclick=\"togglePassword('lastPassword', this)\">");
        out.println("        <svg id='eye-lastPassword' viewBox='0 0 24 24' xmlns='http://www.w3.org/2000/svg'>");
        out.println("          <path d='M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z'/>");
        out.println("          <circle cx='12' cy='12' r='3'/>");
        out.println("        </svg>");
        out.println("      </button>");
        out.println("    </div>");
        out.println("  </div>");

        out.println("  <div class='form-group'>");
        out.println("    <label>New Password:</label>");
        out.println("    <div class='input-wrapper'>");
        out.println("      <input type='password' name='newPassword' id='newPassword' required>");
        out.println("      <button type='button' class='toggle-eye' onclick=\"togglePassword('newPassword', this)\">");
        out.println("        <svg id='eye-newPassword' viewBox='0 0 24 24' xmlns='http://www.w3.org/2000/svg'>");
        out.println("          <path d='M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z'/>");
        out.println("          <circle cx='12' cy='12' r='3'/>");
        out.println("        </svg>");
        out.println("      </button>");
        out.println("    </div>");
        out.println("  </div>");

        out.println("  <div class='form-group'>");
        out.println("    <label>Confirm New Password:</label>");
        out.println("    <div class='input-wrapper'>");
        out.println("      <input type='password' name='confirmPassword' id='confirmPassword' required>");
        out.println("      <button type='button' class='toggle-eye' onclick=\"togglePassword('confirmPassword', this)\">");
        out.println("        <svg id='eye-confirmPassword' viewBox='0 0 24 24' xmlns='http://www.w3.org/2000/svg'>");
        out.println("          <path d='M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z'/>");
        out.println("          <circle cx='12' cy='12' r='3'/>");
        out.println("        </svg>");
        out.println("      </button>");
        out.println("    </div>");
        out.println("  </div>");

        out.println("  <button type='submit' class='btn-white'>Submit</button>");
        out.println("  </form>");

        out.println("  <div class='bottom-nav'>");
        out.println("    <a href='login.html' class='btn-white'>BACK</a>");
        out.println("  </div>");

        out.println("</div>");

        out.println("<script>");
        out.println("  var eyeOpen = \"<path d='M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z'/><circle cx='12' cy='12' r='3'/>\";");
        out.println("  var eyeClosed = \"<path d='M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94'/><path d='M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19'/><line x1='1' y1='1' x2='23' y2='23'/>\";");
        out.println("  function togglePassword(fieldId, btn) {");
        out.println("    var input = document.getElementById(fieldId);");
        out.println("    var svg = document.getElementById('eye-' + fieldId);");
        out.println("    if (input.type === 'password') {");
        out.println("      input.type = 'text';");
        out.println("      svg.innerHTML = eyeClosed;");
        out.println("    } else {");
        out.println("      input.type = 'password';");
        out.println("      svg.innerHTML = eyeOpen;");
        out.println("    }");
        out.println("  }");
        out.println("</script>");

        out.println("</body></html>");
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;");
    }
}
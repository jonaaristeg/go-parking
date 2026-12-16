import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class InsertSignUp extends HttpServlet {

    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        
        // 1. Validar el usuario asincronamente si recibimos la variable 'action'
        String action = req.getParameter("action");
        if("checkUser".equals(action)) {
             checkUsernameAvailability(req, res);
             return; // Terminamos aqui si solo es validacion de usuario
        }

        String username = req.getParameter("username");

        // SI NO HAY USUARIO -> Dibujamos el formulario dinamico
        if (username == null) {
            res.setContentType("text/html; charset=UTF-8");
            PrintWriter out = res.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Sign Up</title>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("<style>");
            out.println("  .error-msg { color: #e74c3c; font-size: 0.9em; margin-top: 5px; display: block; }");
            out.println("  .success-msg { color: #2ecc71; font-size: 0.9em; margin-top: 5px; display: block; }");
            out.println("  .toast-success { background:#ffffff; color:#1e8449; display:none; padding:15px; border-radius:10px; font-weight:bold; margin-bottom:15px; text-align:center;}");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='mobile-container'>");
            out.println("  <div class='header'><img src='logo.png' alt='Logo GOParking'></div>");
            out.println("  <h2>SIGN UP</h2>");
            
            // --- OJO AQUI: ONSUBMIT PREVENT DEFAULT Y CAMBIO ID---
            out.println("  <form id='signUpForm' onsubmit='event.preventDefault(); submitSignUp();'>");
            
            out.println("    <div class='form-group'><label>Name:</label> <input type='text' name='name' required></div>");
            out.println("    <div class='form-group'><label>Surname:</label> <input type='text' name='surname' required></div>");
            
            // --- CAMPO USERNAME CON VALIDACION EN VIVO ---
            out.println("    <div class='form-group'>");
            out.println("       <label>Username:</label> ");
            out.println("       <input type='text' id='usernameInput' name='username' required onkeyup='checkUsernameLive()'>");
            out.println("       <span id='usernameStatus'></span>");
            out.println("    </div>");
            
            out.println("    <div class='form-group'><label>Password:</label> <input type='password' name='password' required></div>");
            out.println("    <div class='form-group'><label>DNI:</label> <input type='text' name='dni' required></div>");
            out.println("    <div class='form-group'><label>Phone number:</label> <input type='tel' name='phone'></div>");
            out.println("    <div class='form-group'><label>Email:</label> <input type='email' name='email' required></div>");
            
            // --- SELECTOR DINAMICO DE VEHICULOS ---
            out.println("    <div class='form-group'>");
            out.println("      <label>Number of Vehicles (Max 3):</label>");
            out.println("      <input type='number' id='numVehicles' name='vehicles' value='1' min='1' max='3' onchange='mostrarCoches()'>");
            out.println("    </div>");
            
            // --- VEHICULO 1 (Siempre visible) ---
            out.println("    <div id='coche1'>");
            out.println("      <hr><h3>Vehicle 1</h3>");
            out.println("      <div class='form-group'><label>License plate:</label> <input type='text' name='licensePlate_1' required></div>");
            out.println("      <div class='form-group'><label>Electric:</label> <select name='electric_1'><option value='yes'>Yes</option><option value='no'>No</option></select></div>");
            out.println("      <div class='form-group'><label>Accessible:</label> <select name='accessible_1'><option value='yes'>Yes</option><option value='no'>No</option></select></div>");
            out.println("    </div>");

            // --- VEHICULO 2 (Oculto por defecto) ---
            out.println("    <div id='coche2' style='display: none;'>");
            out.println("      <hr><h3>Vehicle 2</h3>");
            out.println("      <div class='form-group'><label>License plate:</label> <input type='text' name='licensePlate_2'></div>");
            out.println("      <div class='form-group'><label>Electric:</label> <select name='electric_2'><option value='yes'>Yes</option><option value='no'>No</option></select></div>");
            out.println("      <div class='form-group'><label>Accessible:</label> <select name='accessible_2'><option value='yes'>Yes</option><option value='no'>No</option></select></div>");
            out.println("    </div>");

            // --- VEHICULO 3 (Oculto por defecto) ---
            out.println("    <div id='coche3' style='display: none;'>");
            out.println("      <hr><h3>Vehicle 3</h3>");
            out.println("      <div class='form-group'><label>License plate:</label> <input type='text' name='licensePlate_3'></div>");
            out.println("      <div class='form-group'><label>Electric:</label> <select name='electric_3'><option value='yes'>Yes</option><option value='no'>No</option></select></div>");
            out.println("      <div class='form-group'><label>Accessible:</label> <select name='accessible_3'><option value='yes'>Yes</option><option value='no'>No</option></select></div>");
            out.println("    </div>");
            
            out.println("    <div class='privacy-policy'><input type='checkbox' name='privacy' required><p>I accept the Privacy Policy.</p></div>");
            
            // --- CONTENEDOR DE EXITO / ERROR ---
            out.println("    <div id='toastSuccess' class='toast-success'></div>");
            out.println("    <div id='errorMessage' class='error-msg' style='text-align: center; margin-bottom:15px; font-weight:bold;'></div>");

            out.println("    <button type='submit' class='btn-white'>Submit</button>");
            out.println("  </form>");
            
            out.println("  <div class='bottom-nav'><a href='index.html' class='btn-white'>Home</a></div>");
            out.println("</div>");

            // --- EL SCRIPT DE JAVASCRIPT ---
            out.println("<script>");
            out.println("  function mostrarCoches() {");
            out.println("    let numero = document.getElementById('numVehicles').value;");
            out.println("    document.getElementById('coche2').style.display = (numero >= 2) ? 'block' : 'none';");
            out.println("    document.getElementById('coche3').style.display = (numero >= 3) ? 'block' : 'none';");
            out.println("  }");
            
            // Funcion AJAX para Validar el Username
            out.println("  let isUsernameValid = false;");
            out.println("  async function checkUsernameLive() {");
            out.println("      const username = document.getElementById('usernameInput').value;");
            out.println("      const statusSpan = document.getElementById('usernameStatus');");
            out.println("      if (username.length < 3) {");
            out.println("          statusSpan.innerHTML = 'Minimo 3 caracteres';");
            out.println("          statusSpan.className = 'error-msg';");
            out.println("          isUsernameValid = false;");
            out.println("          return;");
            out.println("      }");
            out.println("      try {");
            out.println("          const response = await fetch('InsertSignUp?action=checkUser&username=' + encodeURIComponent(username));");
            out.println("          const data = await response.json();");
            out.println("          if (data.available) {");
            out.println("              statusSpan.innerHTML = '[OK] Disponible';");
            out.println("              statusSpan.className = 'success-msg';");
            out.println("              isUsernameValid = true;");
            out.println("          } else {");
            out.println("              statusSpan.innerHTML = '[X] Usuario en uso';");
            out.println("              statusSpan.className = 'error-msg';");
            out.println("              isUsernameValid = false;");
            out.println("          }");
            out.println("      } catch (error) {");
            out.println("          console.error(error);");
            out.println("      }");
            out.println("  }");

            // Funcion AJAX para Enviar el Formulario
            out.println("  async function submitSignUp() {");
            out.println("      const errorDiv = document.getElementById('errorMessage');");
            out.println("      const toastSuccess = document.getElementById('toastSuccess');");
            out.println("      errorDiv.innerHTML = '';");
            out.println("      if (!isUsernameValid) {");
            out.println("          errorDiv.innerHTML = 'Please choose a valid username before submitting.';");
            out.println("          return;");
            out.println("      }");
            out.println("      const form = document.getElementById('signUpForm');");
            out.println("      const formData = new URLSearchParams(new FormData(form));");
            out.println("      try {");
            out.println("          const response = await fetch('InsertSignUp?' + formData.toString(), { method: 'GET' });");
            out.println("          const data = await response.json();");
            out.println("          if (data.status === 'success') {");
            out.println("              toastSuccess.innerHTML = data.message + '<br><a href=\"login.html\">Go to Log In</a>';");
            out.println("              toastSuccess.style.display = 'block';");
            out.println("              form.reset(); // Limpia el formulario");
            out.println("              document.getElementById('usernameStatus').innerHTML = '';");
            out.println("          } else {");
            out.println("              errorDiv.innerHTML = data.message;");
            out.println("          }");
            out.println("      } catch (error) {");
            out.println("          errorDiv.innerHTML = 'Server connection error.';");
            out.println("      }");
            out.println("  }");
            out.println("</script>");

            out.println("</body>");
            out.println("</html>");
        
        } else {
            // SI HAY USUARIO -> Procesamos los datos y RESPONDEMOS CON JSON
            res.setContentType("application/json");
            PrintWriter out = res.getWriter();
            
            String name = req.getParameter("name");
            String surname = req.getParameter("surname");
            String password = req.getParameter("password");
            String dni = req.getParameter("dni");
            String phone = req.getParameter("phone");
            String email = req.getParameter("email");

            try {
                // 1. INSERTAR AL USUARIO
                String sqlUser = "INSERT INTO Users (First_name, Last_name, Username, Password, DNI, Phone_Number, Email, User_Type) VALUES (?, ?, ?, ?, ?, ?, ?, 'Driver')";
                PreparedStatement stmtUser = connection.prepareStatement(sqlUser);
                stmtUser.setString(1, name);
                stmtUser.setString(2, surname); 
                stmtUser.setString(3, username);
                stmtUser.setString(4, password);
                stmtUser.setString(5, dni);
                stmtUser.setString(6, phone);
                stmtUser.setString(7, email);
                stmtUser.executeUpdate();
                
                // 2. BUSCAR EL ID QUE SE LE HA ASIGNADO
                String sqlGetId = "SELECT Id_User FROM Users WHERE Username = ?";
                PreparedStatement stmtGetId = connection.prepareStatement(sqlGetId);
                stmtGetId.setString(1, username);
                
                ResultSet rs = stmtGetId.executeQuery();
                int newUserId = 0;
                if (rs.next()) {
                    newUserId = rs.getInt("Id_User"); 
                }

                // 3. INSERTAR LOS VEHICULOS
                if (newUserId > 0) {
                    String sqlVehicle = "INSERT INTO Vehicles (Id_user, License_Plate, Is_Electric, Needs_Accessible_Space) VALUES (?, ?, ?, ?)";
                    PreparedStatement stmtVehicle = connection.prepareStatement(sqlVehicle);
                    
                    String plate1 = req.getParameter("licensePlate_1");
                    if (plate1 != null && !plate1.trim().isEmpty()) {
                        stmtVehicle.setInt(1, newUserId);
                        stmtVehicle.setString(2, plate1);
                        stmtVehicle.setString(3, req.getParameter("electric_1")); 
                        stmtVehicle.setString(4, req.getParameter("accessible_1"));
                        stmtVehicle.executeUpdate();
                    }

                    String plate2 = req.getParameter("licensePlate_2");
                    if (plate2 != null && !plate2.trim().isEmpty()) {
                        stmtVehicle.setInt(1, newUserId);
                        stmtVehicle.setString(2, plate2);
                        stmtVehicle.setString(3, req.getParameter("electric_2")); 
                        stmtVehicle.setString(4, req.getParameter("accessible_2"));
                        stmtVehicle.executeUpdate();
                    }
                    
                    String plate3 = req.getParameter("licensePlate_3");
                    if (plate3 != null && !plate3.trim().isEmpty()) {
                        stmtVehicle.setInt(1, newUserId);
                        stmtVehicle.setString(2, plate3);
                        stmtVehicle.setString(3, req.getParameter("electric_3")); 
                        stmtVehicle.setString(4, req.getParameter("accessible_3"));
                        stmtVehicle.executeUpdate();
                    }
                }
                
                // ÉXITO: Devolver JSON
                out.print("{\"status\": \"success\", \"message\": \"Welcome, " + escapeHtml(name) + "! Account created successfully.\"}");
                
            } catch (Exception e) {
                e.printStackTrace();
                // ERROR: Devolver JSON
                out.print("{\"status\": \"error\", \"message\": \"Database Error: " + escapeHtml(e.getMessage()) + "\"}");
            } finally {
                out.flush();
            }
        }
    }

    // Nuevo método para verificar asincronamente si el username existe
    private void checkUsernameAvailability(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String username = req.getParameter("username");
        res.setContentType("application/json");
        PrintWriter out = res.getWriter();
        boolean isAvailable = true;

        try {
            String sql = "SELECT 1 FROM Users WHERE Username = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                isAvailable = false; // Ya existe
            }
        } catch (SQLException e) {
            e.printStackTrace();
            isAvailable = false; // En caso de error, no permitimos registro por seguridad
        }
        
        out.print("{\"available\": " + isAvailable + "}");
        out.flush();
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        String result = text;
        result = result.replace("&", "&amp;");
        result = result.replace("<", "&lt;");
        result = result.replace(">", "&gt;");
        result = result.replace("\"", "&quot;");
        result = result.replace("'", "&#39;");
        return result;
    }
}
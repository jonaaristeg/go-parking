import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.*;

public class ClientProfile extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("text/html; charset=UTF-8");
        req.setCharacterEncoding("UTF-8");
        PrintWriter toClient = res.getWriter();

        String idUser = req.getParameter("Id_User");
        ClientData client = ClientData.getClientByUserId(connection, idUser);

        toClient.println("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        toClient.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        toClient.println("<link rel='stylesheet' href='style.css'>");

        toClient.println("<style>");

        toClient.println(".modal { display:none; position:fixed; z-index:100; left:0; top:0; width:100%; height:100%; background:rgba(0,0,0,0.5); }");
        toClient.println(".modal-content { background:white; margin:15% auto; padding:20px; border-radius:10px; width:80%; max-width:400px; color:black; }");
        toClient.println(".ajax-feedback {");
        toClient.println("  display:none; padding:10px 14px; border-radius:8px;");
        toClient.println("  margin-top:10px; font-size:0.9em; font-weight:bold; text-align:center;");
        toClient.println("}");
        toClient.println(".ajax-feedback.success { background:#d4edda; color:#155724; border:1px solid #c3e6cb; }");
        toClient.println(".ajax-feedback.error   { background:#f8d7da; color:#721c24; border:1px solid #f5c6cb; }");
        toClient.println(".vehicle-card { border:1px solid #ccc; padding:10px; margin-bottom:10px; border-radius:5px; }");
        toClient.println(".btn-spinner { display:inline-block; width:14px; height:14px; border:2px solid rgba(255,255,255,0.5); border-top-color:white; border-radius:50%; animation:spin 0.7s linear infinite; vertical-align:middle; margin-right:6px; }");
        toClient.println("@keyframes spin { to { transform:rotate(360deg); } }");
        toClient.println(".delete-modal-overlay { display:none; position:fixed; z-index:200; left:0; top:0; width:100%; height:100%; background:rgba(0,0,0,0.5); justify-content:center; align-items:center; }");
        toClient.println("</style>");

        toClient.println("<script>");
        toClient.println("function enableEdit() {");
        toClient.println("  var inputs = document.getElementsByClassName('editable');");
        toClient.println("  for(var i=0;i<inputs.length;i++){ inputs[i].readOnly=false; inputs[i].disabled=false; }");
        toClient.println("  document.getElementById('saveBtn').style.display='block';");
        toClient.println("}");

        toClient.println("function saveProfile(e) {");
        toClient.println("  e.preventDefault();");
        toClient.println("  var form = document.getElementById('profileForm');");
        toClient.println("  var btn  = document.getElementById('saveBtn');");
        toClient.println("  btn.disabled = true;");
        toClient.println("  btn.innerHTML = '<span class=\"btn-spinner\"></span>Saving...';");
        toClient.println("  var params = new URLSearchParams(new FormData(form)).toString();");
        toClient.println("  fetch('ClientProfileUpdate?' + params, {");
        toClient.println("    headers: { 'X-Requested-With': 'XMLHttpRequest' }");
        toClient.println("  })");
        toClient.println("  .then(function(r) { return r.json(); })");
        toClient.println("  .then(function(data) {");
        toClient.println("    btn.disabled = false;");
        toClient.println("    btn.innerHTML = 'Save Changes';");
        toClient.println("    var fb = document.getElementById('profileFeedback');");
        toClient.println("    if (data.success) {");
        toClient.println("      fb.textContent = 'Changes saved successfully!';");
        toClient.println("      fb.className = 'ajax-feedback success';");
        toClient.println("      fb.style.display = 'block';");
        toClient.println("      var inputs = document.getElementsByClassName('editable');");
        toClient.println("      for(var i=0;i<inputs.length;i++){ inputs[i].readOnly=true; inputs[i].disabled=true; }");
        toClient.println("      btn.style.display = 'none';");
        toClient.println("      setTimeout(function(){ fb.style.display='none'; }, 3000);");
        toClient.println("    } else {");
        toClient.println("      fb.textContent = data.error || 'Error saving. Please try again.';");
        toClient.println("      fb.className = 'ajax-feedback error';");
        toClient.println("      fb.style.display = 'block';");
        toClient.println("    }");
        toClient.println("  })");
        toClient.println("  .catch(function(err) {");
        toClient.println("    btn.disabled = false;");
        toClient.println("    btn.innerHTML = 'Save Changes';");
        toClient.println("    var fb = document.getElementById('profileFeedback');");
        toClient.println("    fb.textContent = 'Connection error. Please try again.';");
        toClient.println("    fb.className = 'ajax-feedback error';");
        toClient.println("    fb.style.display = 'block';");
        toClient.println("    console.error(err);");
        toClient.println("  });");
        toClient.println("}");
        toClient.println("function showAddVehicle() { document.getElementById('vehicleModal').style.display='block'; }");
        toClient.println("function hideAddVehicle() {");
        toClient.println("  document.getElementById('vehicleModal').style.display='none';");

        toClient.println("  document.getElementById('addVehicleForm').reset();");
        toClient.println("  setFeedback('', '');");
        toClient.println("}");
        toClient.println("function setFeedback(msg, type) {");
        toClient.println("  var el = document.getElementById('modalFeedback');");
        toClient.println("  el.textContent = msg;");
        toClient.println("  el.className = 'ajax-feedback ' + type;");
        toClient.println("  el.style.display = msg ? 'block' : 'none';");
        toClient.println("}");
        toClient.println("function submitAddVehicle(e) {");
        toClient.println("  e.preventDefault();");
        toClient.println("");
        toClient.println("  var plate = document.getElementById('newPlateInput').value.trim();");
        toClient.println("  if (!plate) { setFeedback('Please enter a license plate.', 'error'); return; }");
        toClient.println("");
        toClient.println("  var isElectric   = document.getElementById('newElectricChk').checked  ? 'Yes' : 'No';");
        toClient.println("  var isAccessible = document.getElementById('newAccessibleChk').checked ? 'Yes' : 'No';");
        toClient.println("  var idUser       = '" + idUser + "';");
        toClient.println("");

        toClient.println("  var btn = document.getElementById('submitVehicleBtn');");
        toClient.println("  btn.disabled = true;");
        toClient.println("  btn.innerHTML = '<span class=\"btn-spinner\"></span>Registering...';");
        toClient.println("");
        toClient.println("  var url = 'AddVehicleServlet'");
        toClient.println("    + '?Id_User='        + encodeURIComponent(idUser)");
        toClient.println("    + '&newPlate='       + encodeURIComponent(plate)");
        toClient.println("    + (document.getElementById('newElectricChk').checked  ? '&newElectric=Yes'    : '')");
        toClient.println("    + (document.getElementById('newAccessibleChk').checked ? '&newAccessible=Yes' : '');");
        toClient.println("");
        toClient.println("  fetch(url, {");
        toClient.println("    headers: { 'X-Requested-With': 'XMLHttpRequest' }");
        toClient.println("  })");
        toClient.println("  .then(function(r) { return r.json(); })");
        toClient.println("  .then(function(data) {");
        toClient.println("    btn.disabled = false;");
        toClient.println("    btn.innerHTML = 'Register Vehicle';");
        toClient.println("");
        toClient.println("    if (data.success) {");

        toClient.println("      var count = document.querySelectorAll('.vehicle-card').length + 1;");
        toClient.println("      var card = document.createElement('div');");
        toClient.println("      card.className = 'vehicle-card';");
        toClient.println("      card.style.cssText = 'display:flex; align-items:center; justify-content:space-between;';");
        toClient.println("      var escapedPlate = data.plate.replace(/'/g, \"\\\\'\");");
        toClient.println("      card.innerHTML =");
        toClient.println("        '<div>Plate: <input type=\"text\" value=\"' + data.plate + '\" readonly style=\"background:#f0f0f0;\"><br>'");
        toClient.println("        + '<label><input type=\"checkbox\" ' + (data.isElectric==='Yes'?'checked':'') + ' disabled> Electric</label> '");
        toClient.println("        + '<label><input type=\"checkbox\" ' + (data.isAccessible==='Yes'?'checked':'') + ' disabled> Accessible</label></div>'");
        toClient.println("        + '<button type=\"button\" onclick=\"deleteVehicle(\\'' + escapedPlate + '\\', this.closest(\\'.vehicle-card\\'  ))\" style=\"background:#e74c3c; color:white; border:none; border-radius:6px; padding:8px 14px; cursor:pointer; font-weight:bold; flex-shrink:0;\">&#128465; Delete</button>';");
        toClient.println("      document.getElementById('vehicleList').appendChild(card);");
        toClient.println("");

        toClient.println("      var cnt = document.getElementById('vehicle_count_input');");
        toClient.println("      cnt.value = parseInt(cnt.value) + 1;");
        toClient.println("");
        toClient.println("      setFeedback('Vehicle registered successfully!', 'success');");

        toClient.println("      setTimeout(function(){ hideAddVehicle(); }, 1500);");
        toClient.println("    } else {");
        toClient.println("      setFeedback(data.error || 'Unknown error. Please try again.', 'error');");
        toClient.println("    }");
        toClient.println("  })");
        toClient.println("  .catch(function(err) {");
        toClient.println("    btn.disabled = false;");
        toClient.println("    btn.innerHTML = 'Register Vehicle';");
        toClient.println("    setFeedback('Connection error. Please try again.', 'error');");
        toClient.println("    console.error(err);");
        toClient.println("  });");
        toClient.println("}");

        toClient.println("var pendingDeletePlate = null;");
        toClient.println("var pendingDeleteCard = null;");
        toClient.println("function deleteVehicle(plate, cardElement) {");
        toClient.println("  pendingDeletePlate = plate;");
        toClient.println("  pendingDeleteCard = cardElement;");
        toClient.println("  document.getElementById('deleteConfirmPlate').textContent = plate;");
        toClient.println("  document.getElementById('deleteConfirmModal').style.display = 'flex';");
        toClient.println("}");
        toClient.println("function cancelDelete() {");
        toClient.println("  document.getElementById('deleteConfirmModal').style.display = 'none';");
        toClient.println("  pendingDeletePlate = null;");
        toClient.println("  pendingDeleteCard = null;");
        toClient.println("}");
        toClient.println("function confirmDelete() {");
        toClient.println("  document.getElementById('deleteConfirmModal').style.display = 'none';");
        toClient.println("  fetch('DeleteVehicleServlet?License_plate=' + encodeURIComponent(pendingDeletePlate), {");
        toClient.println("    headers: { 'X-Requested-With': 'XMLHttpRequest' }");
        toClient.println("  })");
        toClient.println("  .then(function(r) { return r.json(); })");
        toClient.println("  .then(function(data) {");
        toClient.println("    if (data.success) {");
        toClient.println("      pendingDeleteCard.remove();");
        toClient.println("      var cnt = document.getElementById('vehicle_count_input');");
        toClient.println("      cnt.value = Math.max(0, parseInt(cnt.value) - 1);");
        toClient.println("    } else {");
        toClient.println("      alert(data.error || 'Error deleting vehicle.');");
        toClient.println("    }");
        toClient.println("    pendingDeletePlate = null;");
        toClient.println("    pendingDeleteCard = null;");
        toClient.println("  })");
        toClient.println("  .catch(function() { alert('Connection error. Please try again.'); });");
        toClient.println("}");

        toClient.println("</script></head><body>");

        toClient.println("<div class='mobile-container'>");

        if (client != null) {
            toClient.println("<h2>User Profile</h2>");
            toClient.println("<form id='profileForm' action='ClientProfileUpdate' method='GET' onsubmit='return saveProfile(event)'>");
            toClient.println("<input type='hidden' name='Id_User' value='" + idUser + "'>");

            toClient.println("Name: <input type='text' name='First_Name' value='" + client.First_name + "' class='editable' readonly><br><br>");
            toClient.println("Surname: <input type='text' name='Surname' value='" + client.Surname + "' class='editable' readonly><br><br>");
            toClient.println("DNI: <input type='text' name='DNI' value='" + client.DNI + "' class='editable' readonly><br><br>");
            toClient.println("Phone: <input type='text' name='Phone_Number' value='" + client.Phone_Number + "' class='editable' readonly><br><br>");
            toClient.println("Email: <input type='text' name='Email' value='" + client.Email + "' class='editable' readonly><br><br>");

            toClient.println("<h3>Your Vehicles</h3>");
            toClient.println("<div id='vehicleList'>");
            try {
                PreparedStatement psV = connection.prepareStatement(
                    "SELECT * FROM Vehicles WHERE Id_User = ?");
                psV.setInt(1, Integer.parseInt(idUser));
                ResultSet rsV = psV.executeQuery();
                int count = 0;
                while (rsV.next()) {
                    count++;
                    String plate  = rsV.getString("License_plate");
                    String isElec = rsV.getString("Is_Electric");
                    String isAcc  = rsV.getString("Needs_Accessible_Space");

                    toClient.println("<div class='vehicle-card' style='display:flex; align-items:center; justify-content:space-between;'>");
                    toClient.println("<div>");
                    toClient.println("Plate: <input type='text' name='License_Plate_" + count + "' value='" + plate + "' readonly style='background:#f0f0f0;'><br>");
                    toClient.println("<label><input type='checkbox' name='Is_Electric_" + count + "' " + (isElec.equals("Yes") ? "checked" : "") + " class='editable' disabled> Electric</label> ");
                    toClient.println("<label><input type='checkbox' name='Needs_Accessible_Space_" + count + "' " + (isAcc.equals("Yes") ? "checked" : "") + " class='editable' disabled> Accessible</label>");
                    toClient.println("</div>");
                    toClient.println("<button type='button' onclick=\"deleteVehicle('" + plate.replace("'", "\\'") + "', this.closest('.vehicle-card'))\" style='background:#e74c3c; color:white; border:none; border-radius:6px; padding:8px 14px; cursor:pointer; font-weight:bold; flex-shrink:0;'>&#128465; Delete</button>");
                    toClient.println("</div>");
                }

                toClient.println("<input type='hidden' id='vehicle_count_input' name='vehicle_count' value='" + count + "'>");
            } catch (Exception e) {
                e.printStackTrace();
            }
            toClient.println("</div>");

            toClient.println("<div id='profileFeedback' class='ajax-feedback'></div>");
            toClient.println("<div style='display:flex; flex-direction:column; gap:10px;'>");
            toClient.println("<button type='button' onclick='enableEdit()' class='btn-white'>Edit Info</button>");
            toClient.println("<button type='button' onclick='showAddVehicle()' class='btn-white' style='background:#3498db; color:white;'>+ Add New Vehicle</button>");
            toClient.println("<button type='submit' id='saveBtn' class='btn-white' style='display:none; background:#2ecc71; color:white;'>Save Changes</button>");
            toClient.println("</div>");
            toClient.println("</form>");

            toClient.println("<br><a href='ClientHome?Id_User=" + idUser + "' class='btn-white'>Back</a>");
        }
        toClient.println("<div id='vehicleModal' class='modal'>");
        toClient.println("<div class='modal-content'>");
        toClient.println("<h3>Add New Vehicle</h3>");

        toClient.println("<form id='addVehicleForm' onsubmit='submitAddVehicle(event)'>");
        toClient.println("Plate: <input type='text' id='newPlateInput' name='newPlate' required placeholder='1234ABC' style='width:90%; padding:8px;'><br><br>");
        toClient.println("<label><input type='checkbox' id='newElectricChk'   name='newElectric'   value='Yes'> Is Electric?</label><br><br>");
        toClient.println("<label><input type='checkbox' id='newAccessibleChk' name='newAccessible' value='Yes'> Needs Accessible Space?</label><br><br>");
        toClient.println("<div id='modalFeedback' class='ajax-feedback'></div><br>");

        toClient.println("<button type='submit' id='submitVehicleBtn' class='btn-white' style='background:#2ecc71; color:white; width:100%;'>Register Vehicle</button>");
        toClient.println("<button type='button' onclick='hideAddVehicle()' class='btn-white' style='width:100%; margin-top:5px;'>Cancel</button>");
        toClient.println("</form>");
        toClient.println("</div></div>");

        toClient.println("<div id='deleteConfirmModal' class='delete-modal-overlay'>");
        toClient.println("<div style='background:white; border-radius:12px; padding:28px; max-width:320px; width:90%; text-align:center; color:black;'>");
        toClient.println("<h3 style='margin-top:0;'>Delete Vehicle</h3>");
        toClient.println("<p>Are you sure you want to delete vehicle <strong id='deleteConfirmPlate'></strong>?<br><small style='color:#e74c3c;'>This will also delete all its bookings.</small></p>");
        toClient.println("<div style='display:flex; gap:10px; justify-content:center; margin-top:16px;'>");
        toClient.println("<button type='button' onclick='confirmDelete()' style='background:#e74c3c; color:white; border:none; border-radius:8px; padding:10px 24px; font-size:1em; cursor:pointer; font-weight:bold;'>Delete</button>");
        toClient.println("<button type='button' onclick='cancelDelete()' style='background:#ccc; color:black; border:none; border-radius:8px; padding:10px 24px; font-size:1em; cursor:pointer;'>Cancel</button>");
        toClient.println("</div>");
        toClient.println("</div>");
        toClient.println("</div>");

        toClient.println("</div></body></html>");
    }
}
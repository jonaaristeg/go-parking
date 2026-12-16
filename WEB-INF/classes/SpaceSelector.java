import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class SpaceSelector extends HttpServlet {
    Connection connection;

    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        connection = ConnectionUtils.getConnection(config);
    }

    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("text/html; charset=UTF-8");
        PrintWriter out = res.getWriter();

        String Id_User       = req.getParameter("Id_User");
        String License_Plate = req.getParameter("License_Plate");
        String Id_Parking    = req.getParameter("Id_Parking");
        String startDate     = req.getParameter("startDate");
        String startTime     = req.getParameter("startTime");
        String endTime       = req.getParameter("endTime");
        String totalPrice    = req.getParameter("totalPrice");

        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("<style>");
        out.println("  .floor-tab { padding:6px 14px; border-radius:5px; border:1px solid #ddd; background:#f4f4f4; cursor:pointer; font-size:0.85em; display:inline-block; margin:3px; }");
        out.println("  .floor-tab.active { background:#2c3e50; color:white; border-color:#2c3e50; }");
        out.println("  .floor-content { display:none; }");
        out.println("  .floor-content.active { display:block; }");
        out.println("  .legend { display:flex; gap:14px; margin:10px 0 6px 0; font-size:0.83em; align-items:center; flex-wrap:wrap; }");
        out.println("  .legend-dot { width:14px; height:14px; border-radius:3px; display:inline-block; margin-right:4px; vertical-align:middle; }");
        out.println("  canvas { border-radius:12px; box-shadow:0 4px 16px rgba(0,0,0,0.10); display:block; margin:0 auto; max-width:100%; cursor:pointer; background:#f0f4f5; }");
        out.println("  .confirm-overlay { display:none; position:fixed; top:0; left:0; width:100%; height:100%; background:rgba(0,0,0,0.6); z-index:2000; justify-content:center; align-items:center; }");
        out.println("  .confirm-overlay.active { display:flex; }");
        out.println("  .confirm-box { background:white; border-radius:16px; padding:28px 24px; max-width:340px; width:90%; text-align:center; box-shadow:0 10px 30px rgba(0,0,0,0.2); }");
        out.println("  .confirm-box h3 { margin:0 0 10px 0; font-size:1.2em; color:#2c3e50; }");
        out.println("  .confirm-box p { color:#666; font-size:0.95em; margin:0 0 10px 0; }");
        out.println("  .confirm-price { font-size:1.5em; font-weight:bold; color:#2f5d62; margin:10px 0 20px 0; }");
        out.println("  .confirm-btns { display:flex; gap:12px; justify-content:center; }");
        out.println("  .btn-confirm-yes { padding:10px 24px; border:none; border-radius:8px; font-size:1em; font-weight:bold; cursor:pointer; background:#2ecc71; color:white; }");
        out.println("  .btn-confirm-yes:hover { background:#27ae60; }");
        out.println("  .btn-confirm-no { padding:10px 24px; border:none; border-radius:8px; font-size:1em; font-weight:bold; cursor:pointer; background:#e74c3c; color:white; }");
        out.println("  .btn-confirm-no:hover { background:#c0392b; }");
        out.println("  .canvas-hint { text-align:center; color:#888; font-size:0.82em; margin:4px 0 12px 0; }");
        out.println("  .type-badge { display:inline-block; background:rgba(47,93,98,0.12); color:#2f5d62; border-radius:999px; padding:4px 14px; font-size:0.85em; font-weight:700; margin-bottom:8px; }");
        out.println("</style>");
        out.println("</head><body><div class='mobile-container'>");
        out.println("<div class='header'>");
        out.println("  <div class='header-left'>");
        out.println("    <img src='logo.png' alt='Logo GOParking'>");
        out.println("    <span class='app-name'>goParking</span>");
        out.println("  </div>");
        out.println("</div>");
        out.println("<h2>SELECT YOUR SPACE</h2>");

        out.println("<div class='legend'>");
        out.println("  <span><span class='legend-dot' style='background:#2ecc71'></span>Available for you</span>");
        out.println("  <span><span class='legend-dot' style='background:#e74c3c'></span>Occupied</span>");
        out.println("  <span><span class='legend-dot' style='background:#3498db'></span>Selected</span>");
        out.println("  <span><span class='legend-dot' style='background:#bdc3c7'></span>Other type</span>");
        out.println("  <span><span class='legend-dot' style='background:#f1c40f'></span>Exit</span>");
        out.println("</div>");
        out.println("<p style='color:#666; font-size:0.85em; margin:4px 0;'>Selecting a space adds a 0,50 &euro; fee</p>");

        StringBuilder spacesJson = new StringBuilder("{");

        try {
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

            out.println("<p class='canvas-hint'>Your vehicle requires: <span class='type-badge'>" + targetType + "</span></p>");
            out.println("<p class='canvas-hint'>Click on a green space to select it</p>");

            String startDT = startDate + " " + startTime + ":00";
            String endDT   = startDate + " " + endTime   + ":00";

            PreparedStatement psFloor = connection.prepareStatement(
                "SELECT MIN(Floor) as minF, MAX(Floor) as maxF FROM Spaces WHERE Id_parking = ?");
            psFloor.setInt(1, Integer.parseInt(Id_Parking));
            ResultSet rsFloor = psFloor.executeQuery();
            int minFloor = 1, maxFloor = 1;
            if (rsFloor.next()) {
                minFloor = rsFloor.getInt("minF");
                maxFloor = rsFloor.getInt("maxF");
            }
            rsFloor.close(); psFloor.close();

            out.println("<div style='margin:10px 0;'>");
            for (int f = minFloor; f <= maxFloor; f++) {
                String activeClass = (f == minFloor) ? "active" : "";
                out.println("<span class='floor-tab " + activeClass + "' onclick='showFloor(" + f + ", this)'>Floor " + f + "</span>");
            }
            out.println("</div>");

            boolean firstFloor = true;
            for (int f = minFloor; f <= maxFloor; f++) {
                String activeClass = (f == minFloor) ? "active" : "";
                out.println("<div class='floor-content " + activeClass + "' id='floor-" + f + "'>");
                out.println("  <canvas id='canvas-" + f + "'></canvas>");
                out.println("</div>");

                if (!firstFloor) spacesJson.append(",");
                firstFloor = false;
                spacesJson.append("\"").append(f).append("\":[");

                PreparedStatement psSpaces = connection.prepareStatement(
                    "SELECT Id_Space, Space_Number, Space_Type FROM Spaces WHERE Id_parking = ? AND Floor = ? ORDER BY Id_Space");
                psSpaces.setInt(1, Integer.parseInt(Id_Parking));
                psSpaces.setInt(2, f);
                ResultSet rsSpaces = psSpaces.executeQuery();

                boolean firstSpace = true;
                while (rsSpaces.next()) {
                    int idSpace      = rsSpaces.getInt("Id_Space");
                    String spaceNum  = rsSpaces.getString("Space_Number");
                    String spaceType = rsSpaces.getString("Space_Type");
                    String shortNum  = spaceNum.replaceAll("P\\d+-", "");
                    boolean isTarget = spaceType.equals(targetType);

                    boolean occupied = false;
                    if (isTarget) {
                        PreparedStatement psOcc = connection.prepareStatement(
                            "SELECT COUNT(*) FROM Bookings WHERE Id_Space = ? AND Start_Time < ? AND End_Time > ? AND Status <> 'Cancelled'");
                        psOcc.setInt(1, idSpace);
                        psOcc.setString(2, endDT);
                        psOcc.setString(3, startDT);
                        ResultSet rsOcc = psOcc.executeQuery();
                        if (rsOcc.next()) occupied = rsOcc.getInt(1) > 0;
                        rsOcc.close(); psOcc.close();
                    }

                    if (!firstSpace) spacesJson.append(",");
                    firstSpace = false;
                    spacesJson.append("{")
                        .append("\"id\":").append(idSpace).append(",")
                        .append("\"num\":\"").append(shortNum).append("\",")
                        .append("\"target\":").append(isTarget).append(",")
                        .append("\"occupied\":").append(occupied)
                        .append("}");
                }
                rsSpaces.close(); psSpaces.close();
                spacesJson.append("]");
            }
            spacesJson.append("}");

            out.println("<script>");
            out.println("  var MIN_FLOOR = " + minFloor + ";");
            out.println("  var MAX_FLOOR = " + maxFloor + ";");
            out.println("</script>");

        } catch (Exception e) {
            out.println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
            spacesJson.append("}");
        }

        out.println("<br><a href='javascript:history.back()' class='btn-white' style='display:block; text-align:center;'>Go Back</a>");

        out.println("<div class='confirm-overlay' id='confirmOverlay'>");
        out.println("  <div class='confirm-box'>");
        out.println("    <h3>Confirm your space</h3>");
        out.println("    <p id='confirmSpaceName'>Space: -</p>");
        out.println("    <div class='confirm-price' id='confirmPrice'>0,00 &euro;</div>");
        out.println("    <div class='confirm-btns'>");
        out.println("      <button class='btn-confirm-no' onclick='closeConfirm()'>Cancel</button>");
        out.println("      <button class='btn-confirm-yes' onclick='goToBooking()'>Confirm</button>");
        out.println("    </div>");
        out.println("  </div>");
        out.println("</div>");

        out.println("</div>"); // mobile-container

        out.println("<script>");
        out.println("  var spacesData = " + spacesJson.toString() + ";");
        out.println("  var totalPrice = " + totalPrice + ";");
        out.println("  var bookingBase = 'ParkingDetails?Id_User=" + Id_User +
                    "&License_Plate=" + License_Plate +
                    "&Id_Parking=" + Id_Parking +
                    "&startDate=" + startDate +
                    "&startTime=" + startTime +
                    "&endTime=" + endTime + "';");
        out.println("  var selectedUrl = '';");
        out.println("  var selectedSpaceId = null;");

        // Constantes canvas — CORNER_AISLE es el pasillo en las esquinas
        out.println("  var CW=44, CH=30, GAP=4, AISLE=30, MARGIN=14, CORNER=36, EXIT_W=50, EXIT_H=22;");
        out.println("  var AVAIL='#2ecc71', OCC='#e74c3c', SEL='#3498db', OTHER='#bdc3c7', EXIT_C='#f1c40f', ROAD='#dde3e5';");

        out.println("  function drawFloor(floor) {");
        out.println("    var canvas = document.getElementById('canvas-' + floor);");
        out.println("    if (!canvas) return;");
        out.println("    var spaces = spacesData[String(floor)] || [];");
        out.println("    var n = spaces.length;");
        out.println("    if (n === 0) {");
        out.println("      canvas.width=300; canvas.height=80;");
        out.println("      var ctx=canvas.getContext('2d');");
        out.println("      ctx.fillStyle='#aaa'; ctx.font='14px Arial'; ctx.textAlign='center';");
        out.println("      ctx.fillText('No spaces available', 150, 45); return;");
        out.println("    }");

        // Layout: CORNER (pasillo esquina izq) + plazas en columnas + CORNER (pasillo esquina der)
        out.println("    var cols = Math.ceil(n / 4);");
        // Ancho total: corner izq + columnas de plazas + corner der
        out.println("    var canvasW = CORNER + MARGIN + cols*(CW+GAP) + MARGIN + CORNER;");
        // Alto: margin + 2 filas arriba + pasillo central + 2 filas abajo + margin + exit
        out.println("    var canvasH = MARGIN + CH*2 + GAP + AISLE + CH*2 + GAP + MARGIN + EXIT_H + 8;");
        out.println("    canvas.width  = Math.max(canvasW, 400);");
        out.println("    canvas.height = canvasH;");
        out.println("    var ctx = canvas.getContext('2d');");
        out.println("    ctx.clearRect(0, 0, canvas.width, canvas.height);");

        // Fondo general
        out.println("    ctx.fillStyle = '#f0f4f5';");
        out.println("    ctx.fillRect(0, 0, canvas.width, canvas.height);");

        // Borde exterior
        out.println("    ctx.strokeStyle='#b0bec5'; ctx.lineWidth=2;");
        out.println("    ctx.strokeRect(2, 2, canvas.width-4, canvas.height-4);");

        // ---- PASILLO ESQUINA IZQUIERDA ----
        out.println("    ctx.fillStyle = ROAD;");
        out.println("    ctx.fillRect(2, 2, CORNER, canvas.height-4);");
        // Flecha hacia abajo en esquina izq
        out.println("    ctx.fillStyle='#90a4ae'; ctx.font='18px Arial'; ctx.textAlign='center';");
        out.println("    ctx.fillText('\\u2193', CORNER/2, canvas.height/2);");

        // ---- PASILLO ESQUINA DERECHA ----
        out.println("    ctx.fillStyle = ROAD;");
        out.println("    ctx.fillRect(canvas.width-2-CORNER, 2, CORNER, canvas.height-4);");
        // Flecha hacia arriba en esquina der
        out.println("    ctx.fillStyle='#90a4ae'; ctx.font='18px Arial'; ctx.textAlign='center';");
        out.println("    ctx.fillText('\\u2191', canvas.width-2-CORNER/2, canvas.height/2);");

        // Offset X de las plazas (empiezan después del pasillo izq)
        out.println("    var offsetX = CORNER + MARGIN;");

        // Posiciones Y de las 4 filas
        out.println("    var row0Y = MARGIN;");
        out.println("    var row1Y = MARGIN + CH + GAP;");
        out.println("    var row2Y = MARGIN + CH*2 + GAP + AISLE;");
        out.println("    var row3Y = MARGIN + CH*3 + GAP*2 + AISLE;");
        out.println("    var rowYs = [row0Y, row1Y, row2Y, row3Y];");

        // Pasillo central punteado
        out.println("    var aisleY = MARGIN + CH*2 + GAP + AISLE/2;");
        out.println("    ctx.strokeStyle='#cfd8dc'; ctx.lineWidth=1;");
        out.println("    ctx.setLineDash([5,4]);");
        out.println("    ctx.beginPath();");
        out.println("    ctx.moveTo(CORNER, aisleY);");
        out.println("    ctx.lineTo(canvas.width-CORNER, aisleY);");
        out.println("    ctx.stroke(); ctx.setLineDash([]);");
        // Flecha dirección pasillo central
        out.println("    ctx.fillStyle='#b0bec5'; ctx.font='14px Arial'; ctx.textAlign='center';");
        out.println("    ctx.fillText('\\u2192', canvas.width/2, aisleY+5);");

        // ---- EXIT IZQUIERDA (abajo izq) ----
        out.println("    var exitY = canvas.height - MARGIN - EXIT_H;");
        out.println("    ctx.fillStyle = EXIT_C;");
        out.println("    ctx.beginPath();");
        out.println("    ctx.roundRect(CORNER + MARGIN, exitY, EXIT_W, EXIT_H, 5);");
        out.println("    ctx.fill();");
        out.println("    ctx.fillStyle='#333'; ctx.font='bold 10px Arial'; ctx.textAlign='center';");
        out.println("    ctx.fillText('EXIT', CORNER + MARGIN + EXIT_W/2, exitY + 15);");

        // ---- EXIT DERECHA (abajo der) ----
        out.println("    var exitRX = canvas.width - CORNER - MARGIN - EXIT_W;");
        out.println("    ctx.fillStyle = EXIT_C;");
        out.println("    ctx.beginPath();");
        out.println("    ctx.roundRect(exitRX, exitY, EXIT_W, EXIT_H, 5);");
        out.println("    ctx.fill();");
        out.println("    ctx.fillStyle='#333'; ctx.font='bold 10px Arial'; ctx.textAlign='center';");
        out.println("    ctx.fillText('EXIT', exitRX + EXIT_W/2, exitY + 15);");

        // ---- DIBUJAR PLAZAS ----
        out.println("    canvas._spaceRects = [];");
        out.println("    for (var i=0; i<n; i++) {");
        out.println("      var sp = spaces[i];");
        out.println("      var col = Math.floor(i/4);");
        out.println("      var row = i%4;");
        out.println("      var x = offsetX + col*(CW+GAP);");
        out.println("      var y = rowYs[row];");

        out.println("      var color;");
        out.println("      if (!sp.target)                  color = OTHER;");
        out.println("      else if (selectedSpaceId===sp.id) color = SEL;");
        out.println("      else if (sp.occupied)             color = OCC;");
        out.println("      else                              color = AVAIL;");

        out.println("      ctx.fillStyle=color;");
        out.println("      ctx.beginPath(); ctx.roundRect(x,y,CW,CH,4); ctx.fill();");
        out.println("      ctx.strokeStyle='rgba(0,0,0,0.10)'; ctx.lineWidth=1;");
        out.println("      ctx.beginPath(); ctx.roundRect(x,y,CW,CH,4); ctx.stroke();");
        out.println("      ctx.fillStyle = sp.target ? '#fff' : '#888';");
        out.println("      ctx.font='bold 9px Arial'; ctx.textAlign='center';");
        out.println("      ctx.fillText(sp.num, x+CW/2, y+CH/2+3);");

        out.println("      if (sp.target) {");
        out.println("        canvas._spaceRects.push({id:sp.id,num:sp.num,occupied:sp.occupied,x:x,y:y,w:CW,h:CH});");
        out.println("      }");
        out.println("    }");
        out.println("  }");

        // Click
        out.println("  function handleCanvasClick(floor, e) {");
        out.println("    var canvas = document.getElementById('canvas-' + floor);");
        out.println("    var rect = canvas.getBoundingClientRect();");
        out.println("    var scaleX = canvas.width / rect.width;");
        out.println("    var scaleY = canvas.height / rect.height;");
        out.println("    var mx = (e.clientX - rect.left) * scaleX;");
        out.println("    var my = (e.clientY - rect.top) * scaleY;");
        out.println("    var rects = canvas._spaceRects || [];");
        out.println("    for (var i=0; i<rects.length; i++) {");
        out.println("      var r = rects[i];");
        out.println("      if (mx>=r.x && mx<=r.x+r.w && my>=r.y && my<=r.y+r.h) {");
        out.println("        if (r.occupied) return;");
        out.println("        selectedSpaceId = r.id;");
        out.println("        drawFloor(floor);");
        out.println("        openConfirm(r.id, r.num);");
        out.println("        return;");
        out.println("      }");
        out.println("    }");
        out.println("  }");

        // Inicializar
        out.println("  for (var f=MIN_FLOOR; f<=MAX_FLOOR; f++) {");
        out.println("    (function(floor) {");
        out.println("      var c = document.getElementById('canvas-' + floor);");
        out.println("      if (c) {");
        out.println("        drawFloor(floor);");
        out.println("        c.addEventListener('click', function(e) { handleCanvasClick(floor, e); });");
        out.println("      }");
        out.println("    })(f);");
        out.println("  }");

        // Cambio planta
        out.println("  function showFloor(f, tab) {");
        out.println("    document.querySelectorAll('.floor-content').forEach(d => d.classList.remove('active'));");
        out.println("    document.querySelectorAll('.floor-tab').forEach(t => t.classList.remove('active'));");
        out.println("    document.getElementById('floor-' + f).classList.add('active');");
        out.println("    tab.classList.add('active');");
        out.println("    selectedSpaceId = null;");
        out.println("    drawFloor(f);");
        out.println("  }");

        // Modal
        out.println("  function openConfirm(idSpace, spaceName) {");
        out.println("    var newPrice = totalPrice + 0.50;");
        out.println("    document.getElementById('confirmSpaceName').textContent = 'Space: ' + spaceName;");
        out.println("    document.getElementById('confirmPrice').innerHTML = newPrice.toFixed(2).replace('.', ',') + ' &euro;';");
        out.println("    selectedUrl = bookingBase + '&Id_Space=' + idSpace + '&totalPrice=' + newPrice;");
        out.println("    document.getElementById('confirmOverlay').classList.add('active');");
        out.println("  }");
        out.println("  function closeConfirm() {");
        out.println("    selectedSpaceId = null;");
        out.println("    document.getElementById('confirmOverlay').classList.remove('active');");
        out.println("    for (var f=MIN_FLOOR; f<=MAX_FLOOR; f++) {");
        out.println("      var el = document.getElementById('floor-'+f);");
        out.println("      if (el && el.classList.contains('active')) drawFloor(f);");
        out.println("    }");
        out.println("  }");
        out.println("  function goToBooking() { window.location.href = selectedUrl; }");

        out.println("</script>");
        out.println("</body></html>");
    }
}
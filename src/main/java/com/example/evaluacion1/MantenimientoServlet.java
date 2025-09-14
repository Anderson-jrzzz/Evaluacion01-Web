package com.example.evaluacion1;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/mantenimiento")
public class MantenimientoServlet extends HttpServlet {
    private static final String URL = "jdbc:mysql://localhost:3306/taller";
    private static final String USER = "root";
    private static final String PASS = "";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("listar".equals(action)) {
            listar(request, response);
        } else if ("nuevo".equals(action)) {
            formularioNuevo(request, response);
        } else if ("editar".equals(action)) {
            editar(request, response);
        } else if ("eliminar".equals(action)) {
            eliminar(request, response);
        } else {
            response.sendRedirect("index.html");
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        PrintWriter out = response.getWriter();
        response.setContentType("text/html;charset=UTF-8");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);
            Statement stmt = conn.createStatement();
            String sql = """
                SELECT m.man_id, v.placa, v.marca, v.modelo, m.fecha, m.tipo, m.costo, m.detalle
                FROM mantenimiento m
                INNER JOIN vehiculo v ON m.veh_id = v.veh_id
                """;
            ResultSet rs = stmt.executeQuery(sql);

            out.println("<html><body><h2> Lista de Mantenimientos </h2>");
            out.println("<table border='1'>");
            out.println("<tr><th>ID</th><th>Vehículo</th><th>Fecha</th><th>Tipo</th><th>Costo</th><th>Detalle</th><th>Acciones</th></tr>");

            while (rs.next()) {
                int man_id = rs.getInt("man_id");
                out.println("<tr>");
                out.println("<td>"+man_id+"</td>");
                out.println("<td>"+rs.getString("placa")+" - "+rs.getString("marca")+" "+rs.getString("modelo")+"</td>");
                out.println("<td>"+rs.getDate("fecha")+"</td>");
                out.println("<td>"+rs.getString("tipo")+"</td>");
                out.println("<td>"+rs.getBigDecimal("costo")+"</td>");
                out.println("<td>"+rs.getString("detalle")+"</td>");
                out.println("<td><a href='mantenimiento?action=editar&id="+man_id+"'>Editar</a> | " +
                        "<a href='mantenimiento?action=eliminar&id="+man_id+"'>Eliminar</a></td>");
                out.println("</tr>");
            }

            out.println("</table>");
            out.println("<br><a href='mantenimiento?action=nuevo'>Registrar nuevo Mantenimiento</a>");
            out.println("<br><br><a href='index.html'>Volver al Inicio</a>");
            out.println("</body></html>");

        } catch (Exception e) {
            out.println("<p>Error al listar mantenimientos: " + e.getMessage() + "</p>");
        }
    }

    private void formularioNuevo(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        PrintWriter out = response.getWriter();
        response.setContentType("text/html;charset=UTF-8");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT veh_id, placa FROM vehiculo");

            out.println("<html><body><h2>Registrar Mantenimiento</h2>");
            out.println("<form action='mantenimiento' method='post'>");
            out.println("<input type='hidden' name='accion' value='insertar'>");

            out.println("Vehículo: <select name='veh_id'>");
            while (rs.next()) {
                out.println("<option value='"+rs.getInt("veh_id")+"'>"+rs.getString("placa")+"</option>");
            }
            out.println("</select><br>");

            out.println("<br>Fecha: <input type='date' name='fecha'><br><br>");
            out.println("Tipo: <input type='text' name='tipo'><br><br>");
            out.println("Costo: <input type='number' step='0.01' name='costo'><br><br>");
            out.println("Detalle: <textarea name='detalle'></textarea><br><br>");
            out.println("<input type='submit' value='Registrar'>");
            out.println("<br><br><a href='index.html'>Volver al Inicio</a>");
            out.println("</form></body></html>");

        } catch (Exception e) {
            out.println("<p>Error al cargar formulario: " + e.getMessage() + "</p>");
        }
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String id = request.getParameter("id");
        PrintWriter out = response.getWriter();
        response.setContentType("text/html;charset=UTF-8");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);

            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM mantenimiento WHERE man_id=?");
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                out.println("<html><body><h2>Editar Mantenimiento</h2>");
                out.println("<form action='mantenimiento' method='post'>");
                out.println("<input type='hidden' name='accion' value='actualizar'>");
                out.println("<input type='hidden' name='id' value='" + rs.getInt("man_id") + "'>");

                // Vehículo no editable para simplicidad
                out.println("Vehículo ID: <input type='text' name='veh_id' value='" + rs.getInt("veh_id") + "' readonly><br><br>");
                out.println("Fecha: <input type='date' name='fecha' value='" + rs.getDate("fecha") + "'><br><br>");
                out.println("Tipo: <input type='text' name='tipo' value='" + rs.getString("tipo") + "'><br><br>");
                out.println("Costo: <input type='number' step='0.01' name='costo' value='" + rs.getBigDecimal("costo") + "'><br><br>");
                out.println("Detalle: <textarea name='detalle'>" + rs.getString("detalle") + "</textarea><br><br>");
                out.println("<input type='submit' value='Actualizar'>");
                out.println("</form>");
                out.println("<br><a href='mantenimiento?action=listar'>Volver a la Lista</a>");
                out.println("</body></html>");
            }

        } catch (Exception e) {
            out.println("<p>Error al editar mantenimiento: " + e.getMessage() + "</p>");
        }
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String id = request.getParameter("id");
        PrintWriter out = response.getWriter();
        response.setContentType("text/html;charset=UTF-8");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM mantenimiento WHERE man_id=?");
            stmt.setString(1, id);
            int resultado = stmt.executeUpdate();

            out.println("<html><body>");
            if (resultado > 0) {
                out.println("<p>Mantenimiento eliminado correctamente.</p>");
            } else {
                out.println("<p>Error al eliminar el mantenimiento.</p>");
            }
            out.println("<a href='mantenimiento?action=listar'>Volver a la Lista</a>");
            out.println("</body></html>");

        } catch (Exception e) {
            out.println("<p>Error al eliminar mantenimiento: " + e.getMessage() + "</p>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String action = request.getParameter("accion");
        String id = request.getParameter("id");
        String veh_id = request.getParameter("veh_id");
        String fecha = request.getParameter("fecha");
        String tipo = request.getParameter("tipo");
        String costo = request.getParameter("costo");
        String detalle = request.getParameter("detalle");

        PrintWriter out = response.getWriter();
        response.setContentType("text/html;charset=UTF-8");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);

            if ("actualizar".equals(action)) {
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE mantenimiento SET fecha=?, tipo=?, costo=?, detalle=? WHERE man_id=?");
                stmt.setDate(1, Date.valueOf(fecha));
                stmt.setString(2, tipo);
                stmt.setBigDecimal(3, new java.math.BigDecimal(costo));
                stmt.setString(4, detalle);
                stmt.setInt(5, Integer.parseInt(id));
                stmt.executeUpdate();
                out.println("<p>Mantenimiento actualizado correctamente.</p>");
            } else if ("insertar".equals(action)) {
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO mantenimiento (veh_id, fecha, tipo, costo, detalle) VALUES (?, ?, ?, ?, ?)");
                stmt.setInt(1, Integer.parseInt(veh_id));
                stmt.setDate(2, Date.valueOf(fecha));
                stmt.setString(3, tipo);
                stmt.setBigDecimal(4, new java.math.BigDecimal(costo));
                stmt.setString(5, detalle);
                stmt.executeUpdate();
                out.println("<p>Mantenimiento agregado correctamente.</p>");
            }

            out.println("<a href='mantenimiento?action=listar'>Ver lista</a>");

        } catch (Exception e) {
            out.println("<p>Error al procesar mantenimiento: " + e.getMessage() + "</p>");
        }
    }
}

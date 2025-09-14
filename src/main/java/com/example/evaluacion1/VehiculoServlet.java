package com.example.evaluacion1;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/vehiculo")
public class VehiculoServlet extends HttpServlet {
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
            ResultSet rs = stmt.executeQuery("SELECT * FROM vehiculo");

            out.println("<html><body><h2> Lista de Vehículos </h2>");
            out.println("<table border='1'>");
            out.println("<tr><th>ID</th><th>Placa</th><th>Marca</th><th>Modelo</th><th>Año</th><th>Acciones</th></tr>");

            while (rs.next()) {
                int id = rs.getInt("veh_id");
                out.println("<tr>");
                out.println("<td>" + id + "</td>");
                out.println("<td>" + rs.getString("placa") + "</td>");
                out.println("<td>" + rs.getString("marca") + "</td>");
                out.println("<td>" + rs.getString("modelo") + "</td>");
                out.println("<td>" + rs.getInt("anio") + "</td>");
                out.println("<td><a href='vehiculo?action=editar&id=" + id + "'>Editar</a> | " +
                        "<a href='vehiculo?action=eliminar&id=" + id + "'>Eliminar</a></td>");
                out.println("</tr>");
            }

            out.println("</table>");
            out.println("<br><a href='vehiculo?action=nuevo'>Registrar nuevo Vehículo</a>");
            out.println("<br><br><a href='index.html'>Volver al Inicio</a>");
            out.println("</body></html>");

        } catch (Exception e) {
            out.println("<p>Error al listar vehículos: " + e.getMessage() + "</p>");
        }
    }

    private void formularioNuevo(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        PrintWriter out = response.getWriter();
        response.setContentType("text/html;charset=UTF-8");

        out.println("<html><body><h2>Registrar Vehículo</h2>");
        out.println("<form action='vehiculo' method='post'>");
        out.println("<input type='hidden' name='accion' value='insertar'>");
        out.println("Placa: <input type='text' name='placa'><br><br>");
        out.println("Marca: <input type='text' name='marca'><br><br>");
        out.println("Modelo: <input type='text' name='modelo'><br><br>");
        out.println("Año: <input type='number' name='anio'><br><br>");
        out.println("<input type='submit' value='Registrar'>");
        out.println("</form>");
        out.println("<br><a href='index.html'>Volver al Inicio</a>");
        out.println("</body></html>");
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String id = request.getParameter("id");
        PrintWriter out = response.getWriter();
        response.setContentType("text/html;charset=UTF-8");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);

            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM vehiculo WHERE veh_id=?");
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                out.println("<html><body><h2>Editar Vehículo</h2>");
                out.println("<form action='vehiculo' method='post'>");
                out.println("<input type='hidden' name='accion' value='actualizar'>");
                out.println("<input type='hidden' name='id' value='" + rs.getInt("veh_id") + "'>");
                out.println("Placa: <input type='text' name='placa' value='" + rs.getString("placa") + "'><br><br>");
                out.println("Marca: <input type='text' name='marca' value='" + rs.getString("marca") + "'><br><br>");
                out.println("Modelo: <input type='text' name='modelo' value='" + rs.getString("modelo") + "'><br><br>");
                out.println("Año: <input type='number' name='anio' value='" + rs.getInt("anio") + "'><br><br>");
                out.println("<input type='submit' value='Actualizar'>");
                out.println("</form>");
                out.println("<br><a href='vehiculo?action=listar'>Volver a la Lista</a>");
                out.println("</body></html>");
            }

        } catch (Exception e) {
            out.println("<p>Error al editar vehículo: " + e.getMessage() + "</p>");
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
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM vehiculo WHERE veh_id=?");
            stmt.setString(1, id);
            int resultado = stmt.executeUpdate();

            out.println("<html><body>");
            if (resultado > 0) {
                out.println("<p>Vehículo eliminado correctamente.</p>");
            } else {
                out.println("<p>Error al eliminar el vehículo.</p>");
            }
            out.println("<a href='vehiculo?action=listar'>Volver a la Lista</a>");
            out.println("</body></html>");

        } catch (Exception e) {
            out.println("<p>Error al eliminar vehículo: " + e.getMessage() + "</p>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String action = request.getParameter("accion");
        String id = request.getParameter("id");
        String placa = request.getParameter("placa");
        String marca = request.getParameter("marca");
        String modelo = request.getParameter("modelo");
        String anio = request.getParameter("anio");

        PrintWriter out = response.getWriter();
        response.setContentType("text/html;charset=UTF-8");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);

            if ("actualizar".equals(action)) {
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE vehiculo SET placa=?, marca=?, modelo=?, anio=? WHERE veh_id=?");
                stmt.setString(1, placa);
                stmt.setString(2, marca);
                stmt.setString(3, modelo);
                stmt.setInt(4, Integer.parseInt(anio));
                stmt.setInt(5, Integer.parseInt(id));
                stmt.executeUpdate();
                out.println("<p>Vehículo actualizado correctamente.</p>");
            } else if ("insertar".equals(action)) {
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO vehiculo (placa, marca, modelo, anio) VALUES (?, ?, ?, ?)");
                stmt.setString(1, placa);
                stmt.setString(2, marca);
                stmt.setString(3, modelo);
                stmt.setInt(4, Integer.parseInt(anio));
                stmt.executeUpdate();
                out.println("<p>Vehículo agregado correctamente.</p>");
            }

            out.println("<a href='vehiculo?action=listar'>Ver lista</a>");

        } catch (Exception e) {
            out.println("<p>Error al procesar vehículo: " + e.getMessage() + "</p>");
        }
    }
}

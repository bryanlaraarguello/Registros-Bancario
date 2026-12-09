/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;
import Conexion.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author bryan
 */
public class ClienteDAO {
     // REGISTRAR CLIENTE
    public boolean insertar(Cliente cliente) throws SQLException {

        String sql = """
            INSERT INTO clientes
            (identificacion, nombre, telefono, correo)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection con =
                    ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getIdentificacion());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());

            return ps.executeUpdate() == 1;
        }
    }

    // LISTAR CLIENTES
    public List<Cliente> listar() throws SQLException {

        List<Cliente> lista = new ArrayList<>();

        String sql = """
            SELECT id_cliente, identificacion,
                   nombre, telefono, correo
            FROM clientes
            ORDER BY id_cliente
        """;

        try (Connection con =
                    ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cliente cliente = new Cliente(
                    rs.getInt("id_cliente"),
                    rs.getString("identificacion"),
                    rs.getString("nombre"),
                    rs.getString("telefono"),
                    rs.getString("correo")
                );

                lista.add(cliente);
            }
        }

        return lista;
    }

    // BUSCAR CLIENTE POR ID
    public Cliente buscarPorId(int idCliente)
            throws SQLException {

        String sql = """
            SELECT id_cliente, identificacion,
                   nombre, telefono, correo
            FROM clientes
            WHERE id_cliente = ?
        """;

        try (Connection con =
                    ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("identificacion"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                    );
                }
            }
        }

        return null;
    }

    // ACTUALIZAR CLIENTE
    public boolean actualizar(Cliente cliente)
            throws SQLException {

        String sql = """
            UPDATE clientes
            SET identificacion = ?,
                nombre = ?,
                telefono = ?,
                correo = ?
            WHERE id_cliente = ?
        """;

        try (Connection con =
                    ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getIdentificacion());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.setInt(5, cliente.getIdCliente());

            return ps.executeUpdate() == 1;
        }
    }

    // ELIMINAR CLIENTE
    public boolean eliminar(int idCliente)
            throws SQLException {

        String sql = """
            DELETE FROM clientes
            WHERE id_cliente = ?
        """;

        try (Connection con =
                    ConexionBD.getInstancia().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            return ps.executeUpdate() == 1;
        }
    }
}

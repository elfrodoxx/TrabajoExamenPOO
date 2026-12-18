package cl.duoc.maquinaria.dao;

import cl.duoc.maquinaria.conexion.ConexionBD;
import cl.duoc.maquinaria.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteMysqlDAO implements ClienteDAO {
    @Override public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT id_cliente, nombre, telefono, correo FROM cliente ORDER BY nombre";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) clientes.add(new Cliente(rs.getInt("id_cliente"),
                    rs.getString("nombre"), rs.getString("telefono"), rs.getString("correo")));
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron cargar los clientes. Revisa el esquema de TecnoFix.", e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (nombre, telefono, correo) VALUES (?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("MySQL no devolvió el identificador del cliente.");
                }
                cliente.setId(claves.getInt(1));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo agregar el cliente.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre = ?, telefono = ?, correo = ? WHERE id_cliente = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setInt(4, cliente.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el cliente que deseas actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el cliente.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String contar = "SELECT COUNT(*) FROM reparacion WHERE id_cliente = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement contarPs = cn.prepareStatement(contar)) {
            contarPs.setInt(1, id);
            try (ResultSet resultado = contarPs.executeQuery()) {
                resultado.next();
                if (resultado.getInt(1) > 0) {
                    throw new PersistenciaException(
                            "No se puede eliminar el cliente porque tiene reparaciones asociadas.");
                }
            }

            try (PreparedStatement eliminarPs =
                         cn.prepareStatement("DELETE FROM cliente WHERE id_cliente = ?")) {
                eliminarPs.setInt(1, id);
                if (eliminarPs.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el cliente que deseas eliminar.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el cliente.", e);
        }
    }
}

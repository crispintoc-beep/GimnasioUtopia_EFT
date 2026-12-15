package cl.utopia.dao;

import cl.utopia.conexion.ConexionBD;
import cl.utopia.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioDAO implements InterSocioDAO{
    @Override
    public void insertar(Socio socio) throws PersistenciaException {
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getTelefono());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el socio en la base de datos.", e);
        }
    }

    @Override
    public List<Socio> listarTodos() throws PersistenciaException {
        List<Socio> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM socio ORDER BY nombre_completo";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Socio s = new Socio(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );
                lista.add(s);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los socios.", e);
        }
        return lista;
    }

    @Override
    public Socio buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono FROM socio WHERE rut = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Socio(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el socio con RUT " + rut + ".", e);
        }
        return null;
    }

    @Override
    public boolean actualizar(Socio socio) throws PersistenciaException {
        String sql = "UPDATE socio SET nombre_completo = ?, telefono = ? WHERE rut = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, socio.getNombreCompleto());
            ps.setString(2, socio.getTelefono());
            ps.setString(3, socio.getRut());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar los datos del socio.", e);
        }
    }

    @Override
    public boolean eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM socio WHERE rut = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("No se puede eliminar el socio (puede tener inscripciones asociadas).", e);
        }
    }
}

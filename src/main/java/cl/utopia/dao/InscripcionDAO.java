package cl.utopia.dao;

import cl.utopia.conexion.ConexionBD;
import cl.utopia.model.ClasePersonalizada;
import cl.utopia.model.Inscripcion;
import cl.utopia.model.PlanMensual;
import cl.utopia.model.Socio;
import cl.utopia.model.TallerGrupal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class InscripcionDAO implements InterInscripcionDAO{
    @Override
    public void insertar(Inscripcion ins) throws PersistenciaException {
        String sql = "INSERT INTO inscripcion (" +
                "codigo, id_tipo, rut_socio, fecha_inicio, duracion_meses, horario, estado, " +
                "dias_semana, acceso_piscina, sesiones_semana, nivel, disciplina, duracion_clase_min" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ins.getCodigo());
            ps.setInt(2, ins.getIdTipo());
            ps.setString(3, ins.getSocio().getRut());
            ps.setString(4, ins.getFechaInicio());
            ps.setInt(5, ins.getDuracionMeses());
            ps.setString(6, ins.getHorario());
            ps.setString(7, ins.getEstado());

            asignarCamposEspecificos(ps, ins, 8);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la inscripción " + ins.getCodigo() + ".", e);
        }
    }

    @Override
    public List<Inscripcion> listarTodas() throws PersistenciaException {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = "SELECT i.*, s.nombre_completo, s.telefono " +
                "FROM inscripcion i " +
                "INNER JOIN socio s ON i.rut_socio = s.rut " +
                "ORDER BY i.codigo";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearInscripcion(rs));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las inscripciones.", e);
        }
        return lista;
    }

    @Override
    public Inscripcion buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT i.*, s.nombre_completo, s.telefono " +
                "FROM inscripcion i " +
                "INNER JOIN socio s ON i.rut_socio = s.rut " +
                "WHERE i.codigo = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearInscripcion(rs);
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la inscripción " + codigo + ".", e);
        }
        return null;
    }

    @Override
    public boolean actualizar(Inscripcion ins) throws PersistenciaException {
        String sql = "UPDATE inscripcion SET " +
                "id_tipo = ?, rut_socio = ?, fecha_inicio = ?, duracion_meses = ?, horario = ?, estado = ?, " +
                "dias_semana = ?, acceso_piscina = ?, sesiones_semana = ?, nivel = ?, disciplina = ?, duracion_clase_min = ? " +
                "WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ins.getIdTipo());
            ps.setString(2, ins.getSocio().getRut());
            ps.setString(3, ins.getFechaInicio());
            ps.setInt(4, ins.getDuracionMeses());
            ps.setString(5, ins.getHorario());
            ps.setString(6, ins.getEstado());

            asignarCamposEspecificos(ps, ins, 7);
            ps.setString(13, ins.getCodigo());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la inscripción " + ins.getCodigo() + ".", e);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM inscripcion WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la inscripción " + codigo + ".", e);
        }
    }

    private void asignarCamposEspecificos(PreparedStatement ps, Inscripcion ins, int inicioIdx) throws SQLException {
        if (ins instanceof PlanMensual) {
            PlanMensual pm = (PlanMensual) ins;
            ps.setInt(inicioIdx, pm.getDiasSemana());
            ps.setBoolean(inicioIdx + 1, pm.isAccesoPiscina());
            ps.setNull(inicioIdx + 2, Types.INTEGER);
            ps.setNull(inicioIdx + 3, Types.VARCHAR);
            ps.setNull(inicioIdx + 4, Types.VARCHAR);
            ps.setNull(inicioIdx + 5, Types.INTEGER);

        } else if (ins instanceof ClasePersonalizada) {
            ClasePersonalizada cp = (ClasePersonalizada) ins;
            ps.setNull(inicioIdx, Types.INTEGER);
            ps.setNull(inicioIdx + 1, Types.BOOLEAN);
            ps.setInt(inicioIdx + 2, cp.getSesionesSemana());
            ps.setString(inicioIdx + 3, cp.getNivel());
            ps.setNull(inicioIdx + 4, Types.VARCHAR);
            ps.setNull(inicioIdx + 5, Types.INTEGER);

        } else if (ins instanceof TallerGrupal) {
            TallerGrupal tg = (TallerGrupal) ins;
            ps.setNull(inicioIdx, Types.INTEGER);
            ps.setNull(inicioIdx + 1, Types.BOOLEAN);
            ps.setNull(inicioIdx + 2, Types.INTEGER);
            ps.setNull(inicioIdx + 3, Types.VARCHAR);
            ps.setString(inicioIdx + 4, tg.getDisciplina());
            ps.setInt(inicioIdx + 5, tg.getDuracionClaseMin());
        }
    }

    private Inscripcion mapearInscripcion(ResultSet rs) throws SQLException {
        Socio socio = new Socio(
                rs.getString("rut_socio"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        int idTipo = rs.getInt("id_tipo");
        String fechaInicio = rs.getString("fecha_inicio");
        int duracionMeses = rs.getInt("duracion_meses");
        String horario = rs.getString("horario");
        String estado = rs.getString("estado");

        if (idTipo == 1) {
            return new PlanMensual(
                    codigo, socio, fechaInicio, duracionMeses, horario, estado,
                    rs.getInt("dias_semana"),
                    rs.getBoolean("acceso_piscina")
            );
        } else if (idTipo == 2) {
            return new ClasePersonalizada(
                    codigo, socio, fechaInicio, duracionMeses, horario, estado,
                    rs.getInt("sesiones_semana"),
                    rs.getString("nivel")
            );
        } else {
            return new TallerGrupal(
                    codigo, socio, fechaInicio, duracionMeses, horario, estado,
                    rs.getString("disciplina"),
                    rs.getInt("duracion_clase_min")
            );
        }
    }
}
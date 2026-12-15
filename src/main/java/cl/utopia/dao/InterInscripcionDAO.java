package cl.utopia.dao;

import cl.utopia.model.Inscripcion;

import java.util.List;

public interface InterInscripcionDAO {
    void insertar(Inscripcion ins) throws PersistenciaException;

    List<Inscripcion> listarTodas() throws PersistenciaException;

    Inscripcion buscarPorCodigo(String codigo) throws PersistenciaException;

    boolean actualizar(Inscripcion ins) throws PersistenciaException;

    boolean eliminar(String codigo) throws PersistenciaException;
}

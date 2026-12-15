package cl.utopia.dao;

import cl.utopia.model.Socio;

import java.util.List;

public interface InterSocioDAO {
    void insertar(Socio socio) throws PersistenciaException;

    List<Socio> listarTodos() throws PersistenciaException;

    Socio buscarPorRut(String rut) throws PersistenciaException;

    boolean actualizar(Socio socio) throws PersistenciaException;

    boolean eliminar(String rut) throws PersistenciaException;
}


package cl.duoc.maquinaria.dao;

import cl.duoc.maquinaria.model.Equipo;

import java.util.List;

public interface EquipoDAO {

    List<Equipo> obtenerTodos() throws PersistenciaException;

    void insertar(Equipo equipo) throws PersistenciaException;

    void actualizar(Equipo equipo) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}

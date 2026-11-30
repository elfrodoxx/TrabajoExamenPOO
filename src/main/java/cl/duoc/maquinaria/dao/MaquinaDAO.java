package cl.duoc.maquinaria.dao;

import cl.duoc.maquinaria.model.Maquina;

import java.util.List;

public interface MaquinaDAO {


    List<Maquina> obtenerTodos() throws PersistenciaException;


    void insertar(Maquina maquina) throws PersistenciaException;


    void actualizar(Maquina maquina) throws PersistenciaException;


    void eliminar(int id) throws PersistenciaException;
}

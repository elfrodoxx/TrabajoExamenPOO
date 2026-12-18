package cl.duoc.maquinaria.repository;

import cl.duoc.maquinaria.dao.EquipoDAO;
import cl.duoc.maquinaria.dao.PersistenciaException;
import cl.duoc.maquinaria.model.Equipo;

import java.util.List;

public class EquipoRepository {
    private final EquipoDAO dao;

    public EquipoRepository(EquipoDAO dao) {
        if (dao == null) {
            throw new IllegalArgumentException("Debe proporcionar una implementación de EquipoDAO.");
        }
        this.dao = dao;
    }

    public List<Equipo> obtenerTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void insertar(Equipo equipo) throws PersistenciaException {
        dao.insertar(equipo);
    }

    public void actualizar(Equipo equipo) throws PersistenciaException {
        dao.actualizar(equipo);
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
    }
}

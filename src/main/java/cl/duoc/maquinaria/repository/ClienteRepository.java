package cl.duoc.maquinaria.repository;

import cl.duoc.maquinaria.dao.ClienteDAO;
import cl.duoc.maquinaria.dao.PersistenciaException;
import cl.duoc.maquinaria.model.Cliente;

import java.util.List;

public class ClienteRepository {
    private final ClienteDAO dao;

    public ClienteRepository(ClienteDAO dao) {
        if (dao == null) {
            throw new IllegalArgumentException("Debe proporcionar una implementación de ClienteDAO.");
        }
        this.dao = dao;
    }

    public List<Cliente> obtenerTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void insertar(Cliente cliente) throws PersistenciaException {
        dao.insertar(cliente);
    }

    public void actualizar(Cliente cliente) throws PersistenciaException {
        dao.actualizar(cliente);
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
    }
}

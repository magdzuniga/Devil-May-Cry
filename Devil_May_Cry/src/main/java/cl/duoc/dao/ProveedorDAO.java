package cl.duoc.dao;

import cl.duoc.modelo.Proveedor;
import java.util.List;
import java.util.Optional;

public interface ProveedorDAO {
    void insertar(Proveedor proveedor);
    List<Proveedor> listarTodos();
    Optional<Proveedor> buscarPorCodigo(String codigo);
}
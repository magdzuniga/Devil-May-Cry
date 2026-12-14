package cl.duoc.dao;

import cl.duoc.modelo.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoDAO {
    void insertar(Producto producto);
    void actualizar(Producto producto);
    void eliminar(String codigo);
    List<Producto> listarTodos();
    Optional<Producto> buscarPorCodigo(String codigo);
    int contarProductosPorProveedor(String codigoProveedor);

}
package cl.duoc.repositorio;

import cl.duoc.modelo.Producto;
import cl.duoc.modelo.Proveedor;
import java.util.List;

public interface TiendaRepository {
    void registrarProducto(Producto producto);
    void actualizarProducto(Producto producto);
    void eliminarProducto(String codigo);
    List<Producto> obtenerTodosLosProductos();
    List<Producto> buscarProductos(String filtro);

    void registrarProveedor(Proveedor proveedor);
    List<Proveedor> obtenerTodosLosProveedores();

}
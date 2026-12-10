package cl.duoc.repositorio;

import cl.duoc.excepcion.RegistroException;
import cl.duoc.modelo.Producto;
import cl.duoc.modelo.Proveedor;
import java.util.List;

public interface TiendaRepository {

    // --- OPERACIONES DE PROVEEDORES ---
    List<Proveedor> listarProveedores() throws RegistroException;

    Proveedor buscarProveedorPorCodigo(String codigo) throws RegistroException;

    void registrarProveedor(Proveedor proveedor) throws RegistroException;

    // --- OPERACIONES DE PRODUCTOS ---
    List<Producto> listarProductos() throws RegistroException;

    List<Producto> buscarProductos(String criterio) throws RegistroException;

    void registrarProducto(Producto producto) throws RegistroException;

    void actualizarProducto(Producto producto) throws RegistroException;

    void eliminarProducto(String codigo) throws RegistroException;
}
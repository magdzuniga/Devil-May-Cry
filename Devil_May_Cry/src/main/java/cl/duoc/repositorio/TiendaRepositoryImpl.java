package cl.duoc.repositorio;

import cl.duoc.dao.ProductoDAO;
import cl.duoc.dao.ProductoDAOImpl;
import cl.duoc.dao.ProveedorDAO;
import cl.duoc.dao.ProveedorDAOImpl;
import cl.duoc.excepcion.RegistroException;
import cl.duoc.modelo.Producto;
import cl.duoc.modelo.Proveedor;

import java.util.List;
import java.util.Optional;

// 'implements TiendaRepository': obliga a programar todos los métodos definidos en la interfaz TiendaRepository.
public class TiendaRepositoryImpl implements TiendaRepository {

    // Constante con la regla de negocio R2: máximo 5 productos por proveedor.
    private static final int MAX_PRODUCTOS_POR_PROVEEDOR = 5;

    // El repositorio conecta ambos DAO para que el Controlador no tenga que hablar directo con la BD.
    private final ProductoDAO productoDAO = new ProductoDAOImpl();
    private final ProveedorDAO proveedorDAO = new ProveedorDAOImpl();

    @Override
    public void registrarProducto(Producto producto) {
        // 1. Obtenemos el código del proveedor asignado al producto nuevo.
        String codigoProveedor = producto.getProveedor().getCodigo();

        // 2. Consultamos en MySQL cuántos productos tiene registrados actualmente ese proveedor (incluidos vendidos).
        int cantidadActual = productoDAO.contarProductosPorProveedor(codigoProveedor);

        // 3. Regla R2: si ya tiene 5 o más, bloqueamos el registro lanzando RegistroException.
        if (cantidadActual >= MAX_PRODUCTOS_POR_PROVEEDOR) {
            throw new RegistroException(
                    "El proveedor " + producto.getProveedor().getNombreEmpresa() +
                            " (" + codigoProveedor + ") ya alcanzó el límite máximo de " +
                            MAX_PRODUCTOS_POR_PROVEEDOR + " productos registrados."
            );
        }

        // 4. Si tiene menos de 5, le damos pase libre al DAO para hacer el INSERT en MySQL.
        productoDAO.insertar(producto);
    }

    @Override
    public void actualizarProducto(Producto producto) {
        // Buscamos cómo estaba guardado este producto antes de editarlo.
        Optional<Producto> productoAnterior = productoDAO.buscarPorCodigo(producto.getCodigo());

        if (productoAnterior.isPresent()) {
            String codProveedorAnterior = productoAnterior.get().getProveedor().getCodigo();
            String codProveedorNuevo = producto.getProveedor().getCodigo();

            // Si al editar el usuario le cambió el proveedor al producto, verificamos que el nuevo proveedor
            // tampoco supere el límite de 5 productos (Regla R2).
            if (!codProveedorAnterior.equals(codProveedorNuevo)) {
                int cantidadNuevoProveedor = productoDAO.contarProductosPorProveedor(codProveedorNuevo);
                if (cantidadNuevoProveedor >= MAX_PRODUCTOS_POR_PROVEEDOR) {
                    throw new RegistroException(
                            "No se puede cambiar el proveedor: " + producto.getProveedor().getNombreEmpresa() +
                                    " (" + codProveedorNuevo + ") ya alcanzó el máximo de " +
                                    MAX_PRODUCTOS_POR_PROVEEDOR + " productos."
                    );
                }
            }
        }

        // Si todo cumple las reglas, actualiza el registro en MySQL.
        productoDAO.actualizar(producto);
    }

    @Override
    public void eliminarProducto(String codigo) {
        productoDAO.eliminar(codigo);
    }

    @Override
    public List<Producto> obtenerTodosLosProductos() {
        return productoDAO.listarTodos();
    }

    @Override
    public List<Producto> buscarProductos(String filtro) {
        // Si el buscador está vacío, devuelve todos los productos sin filtrar.
        if (filtro == null || filtro.trim().isEmpty()) {
            return obtenerTodosLosProductos();
        }

        // Funcionalidad 3: filtra en tiempo real por código de producto o datos del proveedor (código, nombre o país).
        String textoBuscado = filtro.trim().toLowerCase();
        return obtenerTodosLosProductos().stream()
                .filter(p -> p.getCodigo().toLowerCase().contains(textoBuscado)
                        || p.getProveedor().getCodigo().toLowerCase().contains(textoBuscado)
                        || p.getProveedor().getNombreEmpresa().toLowerCase().contains(textoBuscado)
                        || p.getProveedor().getPaisOrigen().toLowerCase().contains(textoBuscado))
                .toList();
    }

    @Override
    public void registrarProveedor(Proveedor proveedor) {
        proveedorDAO.insertar(proveedor);
    }

    @Override
    public List<Proveedor> obtenerTodosLosProveedores() {
        return proveedorDAO.listarTodos();
    }
}
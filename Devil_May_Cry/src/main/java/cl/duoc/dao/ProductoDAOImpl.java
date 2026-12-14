package cl.duoc.dao;

import cl.duoc.conexion.ConexionBD;
import cl.duoc.excepcion.RegistroException;
import cl.duoc.modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductoDAOImpl implements ProductoDAO {

    @Override
    public void insertar(Producto producto) {
        String sqlInsertar =
            "INSERT INTO producto ( codigo, tipo, nombre, editorial_fabricante, precio_base, estado, codigo_proveedor, cantidad_tomos, idioma, altura_cm, edicion_limitada)"
                    + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqlInsertar)) {


            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getTipo().toUpperCase()); // Guarda "MANGA" o "FIGURA" para saber qué es al leerlo después.
            ps.setString(3, producto.getNombre());
            ps.setString(4, producto.getEditorialOFabricante());
            ps.setDouble(5, producto.getPrecioBase());
            ps.setString(6, producto.getEstado().name()); // Guarda el nombre exacto del enum (ej. "SOLICITADO").
            ps.setString(7, producto.getProveedor().getCodigo()); // Guarda solo la Foreign Key (ej. "PRV-001").


            if (producto instanceof Manga manga) {
                ps.setInt(8, manga.getCantidadTomos());
                ps.setString(9, manga.getIdioma());
                ps.setNull(10, Types.INTEGER); // Un manga no tiene altura , se deja Null
                ps.setNull(11, Types.BOOLEAN); // Un manga no tiene edición limitada , se deja Null
            } else if (producto instanceof Figura figura) {
                ps.setNull(8, Types.INTEGER);  // Una figura no tiene tomos, se deja Null
                ps.setNull(9, Types.VARCHAR);  // Una figura no tiene idioma, se deja Null
                ps.setInt(10, figura.getAlturaCm());
                ps.setBoolean(11, figura.isEdicionLimitada());
            }
            ps.executeUpdate();

            // se activa esto para evitar que el codigo del producto sea modificado posteriormente.
            producto.marcarComoRegistrado();

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RegistroException("El código de producto " + producto.getCodigo() + " ya existe.", e);
        } catch (SQLException e) {
            throw new RegistroException("Error al registrar producto en BD: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Producto producto) {
        // Actualiza todos los campos editables filtrando por 'WHERE codigo = ?'.
        String sqlActualizar = " UPDATE producto SET nombre = ?, editorial_fabricante = ?, precio_base = ?, estado = ?,codigo_proveedor = ?, cantidad_tomos = ?, idioma = ?, altura_cm = ?, edicion_limitada = ? "
                + " WHERE codigo = ? ";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqlActualizar)) {

            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getEditorialOFabricante());
            ps.setDouble(3, producto.getPrecioBase());
            ps.setString(4, producto.getEstado().name());
            ps.setString(5, producto.getProveedor().getCodigo());

            if (producto instanceof Manga manga) {
                ps.setInt(6, manga.getCantidadTomos());
                ps.setString(7, manga.getIdioma());
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.BOOLEAN);
            } else if (producto instanceof Figura figura) {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setInt(8, figura.getAlturaCm());
                ps.setBoolean(9, figura.isEdicionLimitada());
            }

            ps.setString(10, producto.getCodigo());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RegistroException("Error al actualizar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sqleliminar = "DELETE FROM producto WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqleliminar)) {

            ps.setString(1, codigo);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RegistroException("Error al eliminar el producto: " + e.getMessage(), e);
        }
    }

    // -----------------------------------------------------------------------------------------------------------------
    // USO DEL "INNER JOIN" Para cruzar la tabla producto con proveedor , asi se trae en una sola consulta datos de ambos

    @Override
    public List<Producto> listarTodos() {
        List<Producto> lista = new ArrayList<>();
        String sql = """
            SELECT p.*, pr.nombre_empresa, pr.pais_origen, pr.numero_telefono
            FROM producto p
            INNER JOIN proveedor pr ON p.codigo_proveedor = pr.codigo
            ORDER BY p.codigo
            """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        } catch (SQLException e) {
            throw new RegistroException("Error al listar productos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Optional<Producto> buscarPorCodigo(String codigo) {
        String sql = """
            SELECT p.*, pr.nombre_empresa, pr.pais_origen, pr.numero_telefono
            FROM producto p
            INNER JOIN proveedor pr ON p.codigo_proveedor = pr.codigo
            WHERE p.codigo = ?
            """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProducto(rs));
                }
            }
        } catch (SQLException e) {
            throw new RegistroException("Error al buscar el producto: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    //CIERRE DEL USO DE "INNER JOIN"
    //-----------------------------------------------------------------------------------------------------------

    @Override
    public int contarProductosPorProveedor(String codigoProveedor) {
        // 'SELECT COUNT(*)': le pide a MySQL que devuelva un único número con el total de filas que coinciden.
        // Sirve para que TiendaRepositoryImpl bloquee al proveedor si ya tiene 5 productos
        String sqlContar = "SELECT COUNT(*) FROM producto "
                + " WHERE codigo_proveedor = ? ";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqlContar)) {

            ps.setString(1, codigoProveedor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // 'rs.getInt(1)' lee la primera (y única) columna devuelta por el COUNT(*).
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RegistroException("Error al contar productos del proveedor: " + e.getMessage(), e);
        }
        return 0;
    }

    //--------------------------------------------------------------------------------------------------------------
    // Creacion de Metodo mapearProducto


    // Reconstruye un objeto Manga o Figura completo a partir de una fila combinada (Producto + Proveedor) de MySQL.
    private Producto mapearProducto(ResultSet rs) throws SQLException {
        // 1. Primero armamos el objeto Proveedor usando las columnas traídas por el INNER JOIN.
        Proveedor proveedor = new Proveedor(
                rs.getString("codigo_proveedor"),
                rs.getString("nombre_empresa"),
                rs.getString("pais_origen"),
                rs.getString("numero_telefono")
        );

        // 2. Extraemos los datos comunes del producto.
        String tipo = rs.getString("tipo");
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String editorialFab = rs.getString("editorial_fabricante");
        double precioBase = rs.getDouble("precio_base");
        // Convierte el texto guardado en MySQL (ej. "EN_TIENDA") de vuelta al enum EstadoProducto.
        EstadoProducto estado = EstadoProducto.desdeTexto(rs.getString("estado"));

        // 3. Según la columna 'tipo', instanciamos la clase hija que corresponde.
        Producto producto;
        if ("MANGA".equalsIgnoreCase(tipo)) {
            producto = new Manga(
                    codigo, nombre, editorialFab, precioBase, proveedor,
                    rs.getInt("cantidad_tomos"),
                    rs.getString("idioma")
            );
        } else {
            producto = new Figura(
                    codigo, nombre, editorialFab, precioBase, proveedor,
                    rs.getInt("altura_cm"),
                    rs.getBoolean("edicion_limitada")
            );
        }

        // 4. Como el constructor crea el producto por defecto en SOLICITADO, aquí le restauramos
        // el estado real que tenía guardado en la base de datos.
        producto.setEstado(estado);

        // 5. Lo marcamos como ya registrado para que su código quede bloqueado contra ediciones.
        producto.marcarComoRegistrado();

        return producto;
    }
}
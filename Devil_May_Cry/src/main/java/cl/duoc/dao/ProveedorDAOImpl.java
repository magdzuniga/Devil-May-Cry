package cl.duoc.dao;

import cl.duoc.conexion.ConexionBD;
import cl.duoc.excepcion.RegistroException;
import cl.duoc.modelo.Proveedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProveedorDAOImpl implements ProveedorDAO {

    @Override
    public void insertar(Proveedor proveedor) {
        String sqlInsertar = "INSERT INTO proveedor (codigo, nombre_empresa, pais_origen, numero_telefono)"
                            + "VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqlInsertar)) {

            ps.setString(1, proveedor.getCodigo());
            ps.setString(2, proveedor.getNombreEmpresa());
            ps.setString(3, proveedor.getPaisOrigen());
            ps.setString(4, proveedor.getNumeroTelefono());

            // Ejecuta el INSERT en MySQL (se usa executeUpdate para INSERT, UPDATE y DELETE).
            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {
            // si alguien ingresa una Primary Key repetida, se lanza un mensaje de error
            throw new RegistroException("Ya existe un proveedor registrado con el código " + proveedor.getCodigo() + ".", e);
        } catch (SQLException e) {
            // Cualquier otro tipo de error, se informa con este mensaje
            throw new RegistroException("Error al guardar el proveedor en la base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Proveedor> listarTodos() {
        List<Proveedor> lista = new ArrayList<>();
        String sqlListar = "SELECT codigo, nombre_empresa, pais_origen, numero_telefono"
                         + " FROM proveedor ORDER BY codigo ";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqlListar);
             ResultSet rs = ps.executeQuery()) { // executeQuery exclusivo para cuando se usa el SELECT.

            // 'rs.next()' avanza fila por fila; devuelve false cuando ya no quedan más registros que leer.
            while (rs.next()) {
                lista.add(mapearProveedor(rs)); //Se usa el metodo privado auxiliar, es una buena forma de ahorrar codigo
            }
        } catch (SQLException e) {
            throw new RegistroException("Error al listar proveedores: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Optional<Proveedor> buscarPorCodigo(String codigo) {
        String sqlBuscarCodigo = "SELECT codigo, nombre_empresa, pais_origen, numero_telefono " +
                                 " FROM proveedor WHERE codigo = ? ";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sqlBuscarCodigo)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProveedor(rs));
                }
            }
        } catch (SQLException e) {
            throw new RegistroException("Error al buscar proveedor: " + e.getMessage(), e);
        }
        // En caso de no encontrar nada, se devuelve vacio por seguridad
        return Optional.empty();
    }

    // Metodo auxiliar privado toma una fila de MySQL (ResultSet) y construye un objeto Proveedor, se podria decir que es un "traductor".
    private Proveedor mapearProveedor(ResultSet rs) throws SQLException {
        return new Proveedor(
                rs.getString("codigo"),
                rs.getString("nombre_empresa"),
                rs.getString("pais_origen"),
                rs.getString("numero_telefono")
        );
    }
}
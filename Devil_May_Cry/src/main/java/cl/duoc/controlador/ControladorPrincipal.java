package cl.duoc.controlador;

import cl.duoc.excepcion.RegistroException;
import cl.duoc.modelo.EstadoProducto;
import cl.duoc.modelo.Producto;
import cl.duoc.repositorio.TiendaRepository;
import cl.duoc.repositorio.TiendaRepositoryImpl;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ControladorPrincipal {

    // TextField
    @FXML
    private TextField txtBuscar;

    // Label
    @FXML
    private Label lblResultado;

    // TableView
    @FXML
    private TableView<Producto> TablaDatos;

    // TableColumn
    @FXML
    private TableColumn<Producto, String> colCodigo;
    @FXML
    private TableColumn<Producto, String> colNombre;
    @FXML
    private TableColumn<Producto, String> colTipo;
    @FXML
    private TableColumn<Producto, String> colDetalle;
    @FXML
    private TableColumn<Producto, String> colProveedor;
    @FXML
    private TableColumn<Producto, String> colEstado;
    @FXML
    private TableColumn<Producto, String> colPrecioFinal;

    // Button
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnAvanzarEstado;

    // Conexión con la capa de persistencia mediante la interfaz Repository
    private final TiendaRepository repositorio = new TiendaRepositoryImpl();

    // Metodo initialize
    @FXML
    private void initialize() {
        configurarTabla();
        configurarColoresPorEstado();
        consultarProductos();

        // Buscador en tiempo real por código de producto o datos del proveedor
        if (txtBuscar != null) {
            txtBuscar.textProperty().addListener((obs, anterior, textoNuevo) -> {
                List<Producto> filtrados = repositorio.buscarProductos(textoNuevo);
                TablaDatos.setItems(FXCollections.observableArrayList(filtrados));
                lblResultado.setText("Mostrando " + filtrados.size() + " producto(s).");
            });
        }

        // Habilita o deshabilita botones según si hay fila seleccionada
        TablaDatos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, p) -> {
            boolean sinSeleccion = (p == null);
            if (btnEditar != null) btnEditar.setDisable(sinSeleccion);
            if (btnEliminar != null) btnEliminar.setDisable(sinSeleccion);
            if (btnAvanzarEstado != null) {
                btnAvanzarEstado.setDisable(sinSeleccion || p.getEstado() == EstadoProducto.VENDIDO);
            }
        });
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(datos ->
                new ReadOnlyStringWrapper(datos.getValue().getCodigo()));

        colNombre.setCellValueFactory(datos ->
                new ReadOnlyStringWrapper(datos.getValue().getNombre()));

        colTipo.setCellValueFactory(datos ->
                new ReadOnlyStringWrapper(datos.getValue().getTipo()));

        colDetalle.setCellValueFactory(datos ->
                new ReadOnlyStringWrapper(datos.getValue().generarEtiqueta()));

        colProveedor.setCellValueFactory(datos ->
                new ReadOnlyStringWrapper(datos.getValue().getProveedor().toString()));

        colEstado.setCellValueFactory(datos ->
                new ReadOnlyStringWrapper(datos.getValue().getEstado().toString()));

        colPrecioFinal.setCellValueFactory(datos ->
                new ReadOnlyStringWrapper(String.format("$%,.0f", datos.getValue().calcularPrecioFinal())));
    }

    // Regla I2: cambia el color de la fila según el estado del producto
    private void configurarColoresPorEstado() {
        TablaDatos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Producto p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) {
                    setStyle("");
                } else {
                    String colorFondo = switch (p.getEstado()) {
                        case SOLICITADO -> "#FFF8DC";   // Amarillo suave
                        case EN_TRANSITO -> "#E0F2FE"; // Celeste suave
                        case EN_TIENDA -> "#DCFCE7";   // Verde pastel
                        case VENDIDO -> "#F3F4F6";     // Gris tenue
                    };

                    if (isSelected()) {
                        // Mantiene el color pastel de su estado, fuerza texto negro/oscuro y marca un borde rojo
                        setStyle("-fx-background-color: " + colorFondo + ";" +
                                "-fx-text-background-color: #111827;" +
                                "-fx-font-weight: bold;" +
                                "-fx-border-color: #DC2626;" +
                                "-fx-border-width: 1.5;");
                    } else {
                        setStyle("-fx-background-color: " + colorFondo + ";" +
                                "-fx-text-background-color: #18181B;");
                    }
                }
            }

            // Vuelve a pintar la fila al instante cuando haces clic o cambias la selección
            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                updateItem(getItem(), isEmpty());
            }
        });
    }

    // SELECT de la base de datos para llenar la tabla
    @FXML
    private void consultarProductos() {
        try {
            String filtro = (txtBuscar != null) ? txtBuscar.getText() : "";
            List<Producto> lista = repositorio.buscarProductos(filtro);
            TablaDatos.setItems(FXCollections.observableArrayList(lista));
            TablaDatos.refresh();
            lblResultado.setText("Consulta exitosa: " + lista.size() + " productos cargados.");
        } catch (RegistroException error) {
            lblResultado.setText("Error al consultar la BD: " + error.getMessage());
        }
    }

    // Botón Nuevo -> abre el formulario secundario vacío
    @FXML
    private void abrirRegistroProducto() {
        abrirFormulario(null);
    }

    // Botón Editar -> abre el formulario secundario con el producto seleccionado
    @FXML
    private void abrirEdicionProducto() {
        Producto elegido = TablaDatos.getSelectionModel().getSelectedItem();
        if (elegido == null) {
            lblResultado.setText("Selecciona un producto en la tabla para editarlo.");
            return;
        }
        abrirFormulario(elegido);
    }

    // DELETE (Botón Eliminar con confirmación previa)
    @FXML
    private void eliminarProducto() {
        Producto seleccionado = TablaDatos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblResultado.setText("Selecciona un producto de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el producto " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Se borrará \"" + seleccionado.getNombre() + "\" de la base de datos.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminarProducto(seleccionado.getCodigo());
                consultarProductos();
                lblResultado.setText("Producto " + seleccionado.getCodigo() + " eliminado correctamente.");
            } catch (RegistroException error) {
                lblResultado.setText("Error al eliminar: " + error.getMessage());
            }
        }
    }

    // Botón Avanzar Estado: Solicitado -> En tránsito -> En tienda -> Vendido
    @FXML
    private void avanzarEstadoProducto() {
        Producto elegido = TablaDatos.getSelectionModel().getSelectedItem();
        if (elegido == null) {
            lblResultado.setText("Selecciona un producto de la tabla primero.");
            return;
        }

        EstadoProducto siguiente = switch (elegido.getEstado()) {
            case SOLICITADO -> EstadoProducto.EN_TRANSITO;
            case EN_TRANSITO -> EstadoProducto.EN_TIENDA;
            case EN_TIENDA -> EstadoProducto.VENDIDO;
            case VENDIDO -> null;
        };

        if (siguiente == null) {
            lblResultado.setText("El producto ya está en estado Vendido.");
            return;
        }

        try {
            elegido.setEstado(siguiente);
            repositorio.actualizarProducto(elegido);
            TablaDatos.refresh(); // Actualiza el color de la fila de inmediato
            lblResultado.setText("Estado actualizado a: " + siguiente.getDescripcion());
        } catch (RegistroException error) {
            lblResultado.setText(error.getMessage());
        }
    }

    // Método puente que abre la ventana secundaria y espera a que se cierre
    private void abrirFormulario(Producto productoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/vista_formulario.fxml"));
            Parent root = loader.load();

            ControladorFormulario ctrlFormulario = loader.getController();
            ctrlFormulario.cargarParaEdicion(productoAEditar);

            Stage ventanaModal = new Stage();
            ventanaModal.setTitle(productoAEditar == null ? "Registrar Producto" : "Editar Producto");
            ventanaModal.initModality(Modality.APPLICATION_MODAL);
            ventanaModal.setScene(new Scene(root));
            ventanaModal.showAndWait();

            // Al cerrarse la ventana secundaria, recarga la tabla principal
            consultarProductos();

        } catch (IOException ex) {
            lblResultado.setText("No se pudo abrir vista_formulario.fxml: " + ex.getMessage());
        }
    }
}
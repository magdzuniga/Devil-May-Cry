package cl.duoc.controlador;

import cl.duoc.excepcion.RegistroException;
import cl.duoc.modelo.EstadoProducto;
import cl.duoc.modelo.Figura;
import cl.duoc.modelo.Manga;
import cl.duoc.modelo.Producto;
import cl.duoc.modelo.Proveedor;
import cl.duoc.repositorio.TiendaRepository;
import cl.duoc.repositorio.TiendaRepositoryImpl;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class ControladorFormulario {

    // TextField
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtEditorialFabricante;
    @FXML
    private TextField txtPrecioBase;
    @FXML
    private TextField txtCantidadTomos;
    @FXML
    private TextField txtAlturaCm;

    // TextField (Nuevo Proveedor rápido)
    @FXML
    private TextField txtPrvCodigo;
    @FXML
    private TextField txtPrvNombre;
    @FXML
    private TextField txtPrvTelefono;

    // ComboBox
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private ComboBox<EstadoProducto> cmbEstado;
    @FXML
    private ComboBox<Proveedor> cmbProveedor;
    @FXML
    private ComboBox<String> cmbIdioma;
    @FXML
    private ComboBox<String> cmbEdicionLimitada;
    @FXML
    private ComboBox<String> cmbPrvPais;

    // Label
    @FXML
    private Label lblMensajeFormulario;

    // Pane (Contenedor opcional para ocultar/mostrar el sub-formulario de proveedor)
    @FXML
    private Pane panelNuevoProveedor;

    // Conexión con la capa de persistencia mediante la interfaz Repository
    private final TiendaRepository repositorio = new TiendaRepositoryImpl();

    // Guarda el producto si estamos editando (si es null, estamos registrando uno nuevo)
    private Producto productoSeleccionado = null;

    // Metodo initialize
    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll("Manga", "Figura");
        cmbEstado.getItems().addAll(EstadoProducto.values());
        // Sin tilde en ingles/japones para coincidir exactamente con Manga.java
        cmbIdioma.getItems().addAll("español", "ingles", "japones");
        cmbEdicionLimitada.getItems().addAll("sí", "no");
        cmbPrvPais.getItems().addAll("Japón", "Estados Unidos", "España", "Chile");

        cargarProveedores();
        cambiarTipo();

        // Todo producto nuevo parte en Solicitado
        cmbEstado.setValue(EstadoProducto.SOLICITADO);
        cmbEstado.setDisable(true);
        lblMensajeFormulario.setText("Completa los datos del producto.");

        if (panelNuevoProveedor != null) {
            panelNuevoProveedor.setVisible(false);
            panelNuevoProveedor.setManaged(false);
        }
    }

    // Metodo cambiarTipo -> habilita SOLO los campos del tipo elegido
    @FXML
    private void cambiarTipo() {
        String tipo = cmbTipo.getValue();

        boolean esManga = "Manga".equals(tipo);
        boolean esFigura = "Figura".equals(tipo);

        txtCantidadTomos.setDisable(!esManga);
        cmbIdioma.setDisable(!esManga);

        txtAlturaCm.setDisable(!esFigura);
        cmbEdicionLimitada.setDisable(!esFigura);

        if (!esManga) {
            txtCantidadTomos.clear();
            cmbIdioma.setValue(null);
        }
        if (!esFigura) {
            txtAlturaCm.clear();
            cmbEdicionLimitada.setValue(null);
        }
    }

    private void cargarProveedores() {
        try {
            cmbProveedor.setItems(FXCollections.observableArrayList(repositorio.obtenerTodosLosProveedores()));
        } catch (RegistroException error) {
            lblMensajeFormulario.setText("Error al cargar proveedores: " + error.getMessage());
        }
    }

    // Lo llama ControladorPrincipal cuando se presiona "Editar"
    public void cargarParaEdicion(Producto p) {
        if (p == null) return;

        this.productoSeleccionado = p;
        txtCodigo.setText(p.getCodigo());
        txtNombre.setText(p.getNombre());
        txtEditorialFabricante.setText(p.getEditorialOFabricante());
        txtPrecioBase.setText(String.valueOf((int) p.getPrecioBase()));
        cmbEstado.setValue(p.getEstado());

        // Regla 1: al editar, el código y el tipo aparecen deshabilitados
        txtCodigo.setDisable(true);
        cmbTipo.setDisable(true);
        cmbEstado.setDisable(false);

        // Seleccionar proveedor en el ComboBox
        cmbProveedor.getItems().stream()
                .filter(prv -> prv.getCodigo().equals(p.getProveedor().getCodigo()))
                .findFirst()
                .ifPresent(cmbProveedor::setValue);

        if (p instanceof Manga manga) {
            cmbTipo.setValue("Manga");
            cambiarTipo();
            txtCantidadTomos.setText(String.valueOf(manga.getCantidadTomos()));
            cmbIdioma.setValue(manga.getIdioma());
        } else if (p instanceof Figura figura) {
            cmbTipo.setValue("Figura");
            cambiarTipo();
            txtAlturaCm.setText(String.valueOf(figura.getAlturaCm()));
            cmbEdicionLimitada.setValue(figura.isEdicionLimitada() ? "sí" : "no");
        }
    }

    // INSERT o UPDATE (Botón Guardar Producto)
    @FXML
    private void guardarProducto() {
        try {
            // CAPTURA: recuperar los campos del formulario
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            String editorialFab = txtEditorialFabricante.getText().trim();
            double precioBase = Double.parseDouble(txtPrecioBase.getText().trim());
            Proveedor proveedor = cmbProveedor.getValue();
            String tipo = cmbTipo.getValue();

            if (!"Manga".equals(tipo) && !"Figura".equals(tipo)) {
                lblMensajeFormulario.setText("Selecciona Manga o Figura.");
                return;
            }

            // MODELO: construir Manga o Figura (aquí se validan rangos y formatos)
            Producto producto;
            if ("Manga".equals(tipo)) {
                int tomos = Integer.parseInt(txtCantidadTomos.getText().trim());
                String idioma = cmbIdioma.getValue();
                producto = new Manga(codigo, nombre, editorialFab, precioBase, proveedor, tomos, idioma);
            } else {
                int altura = Integer.parseInt(txtAlturaCm.getText().trim());
                String limitada = cmbEdicionLimitada.getValue();
                producto = new Figura(codigo, nombre, editorialFab, precioBase, proveedor, altura, limitada);
            }

            // ENVIO AL REPOSITORY: valida máximo 5 productos por proveedor y guarda en BD
            if (productoSeleccionado == null) {
                producto.setEstado(EstadoProducto.SOLICITADO);
                repositorio.registrarProducto(producto);
            } else {
                producto.setEstado(cmbEstado.getValue());
                producto.marcarComoRegistrado();
                repositorio.actualizarProducto(producto);
            }

            cerrarVentana();

        } catch (NumberFormatException error) {
            lblMensajeFormulario.setText("Precio base, tomos o altura: ingresa un número entero válido.");
        } catch (RegistroException error) {
            lblMensajeFormulario.setText(error.getMessage());
        }
    }

    // Muestra u oculta los campos para crear un proveedor nuevo en el momento
    @FXML
    private void mostrarPanelProveedor() {
        if (panelNuevoProveedor != null) {
            boolean estadoActual = panelNuevoProveedor.isVisible();
            panelNuevoProveedor.setVisible(!estadoActual);
            panelNuevoProveedor.setManaged(!estadoActual);
        }
    }

    // INSERT de Proveedor rápido desde el formulario
    @FXML
    private void registrarProveedorRapido() {
        try {
            String cod = txtPrvCodigo.getText().trim();
            String emp = txtPrvNombre.getText().trim();
            String pais = cmbPrvPais.getValue();
            String tel = txtPrvTelefono.getText().trim();

            Proveedor nuevo = new Proveedor(cod, emp, pais, tel);
            repositorio.registrarProveedor(nuevo);

            cargarProveedores();
            cmbProveedor.getItems().stream()
                    .filter(p -> p.getCodigo().equals(nuevo.getCodigo()))
                    .findFirst()
                    .ifPresent(cmbProveedor::setValue);

            txtPrvCodigo.clear();
            txtPrvNombre.clear();
            txtPrvTelefono.clear();
            mostrarPanelProveedor();
            lblMensajeFormulario.setText("Proveedor " + nuevo.getNombreEmpresa() + " registrado y seleccionado.");

        } catch (RegistroException error) {
            lblMensajeFormulario.setText(error.getMessage());
        }
    }

    // Botón Cancelar
    @FXML
    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}
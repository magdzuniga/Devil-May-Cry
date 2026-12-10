package cl.duoc.aplicacion;

import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class AplicacionPrincipal extends Application {

    private static final String RUTA_FXML = "/vista/vista_principal.fxml";
    private static final String TITULO_VENTANA = "Devil May Cry - Tienda de Mangas y Figuras";

    @Override
    public void start(Stage stage) {
        try {
            // 1. Localizar el archivo FXML en src/main/resources/vista/vista_principal.fxml
            URL recursoFxml = getClass().getResource(RUTA_FXML);
            if (recursoFxml == null) {
                throw new IOException("No se encontró el archivo FXML en el classpath: " + RUTA_FXML);
            }

            // 2. Cargar la jerarquía visual definida en el FXML
            FXMLLoader loader = new FXMLLoader(recursoFxml);
            Parent root = loader.load();

            // 3. Crear la escena y configurarla en el Stage principal
            Scene scene = new Scene(root, 1024, 680);
            stage.setTitle(TITULO_VENTANA);
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.centerOnScreen();

            // 4. Mostrar la ventana principal
            stage.show();

        } catch (IOException e) {
            mostrarErrorFatal("Error al iniciar la aplicación",
                    "No se pudo cargar la interfaz gráfica (" + RUTA_FXML + ").\nDetalle: " + e.getMessage());
            Platform.exit();
        }
    }

    private void mostrarErrorFatal(String titulo, String mensaje) {
        System.err.println(titulo + ": " + mensaje);
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText("Fallo crítico al cargar la vista principal");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

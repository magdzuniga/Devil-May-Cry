package duoc.aplicacion;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class AplicacionPrincipal extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/vista/vista_principal.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Tienda Devil May Cry");
        stage.setScene(scene);
        stage.sizeToScene(); // Ajusta la ventana exactamente al contenido del FXML
        stage.centerOnScreen(); // Centra la ventana en tu monitor
        stage.show();
    }
}

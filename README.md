# Tienda de Mangas y Figuras "Devil May Cry" — Sistema de Gestión de Productos

Aplicación de escritorio desarrollada con **Java 21** y **JavaFX**, encargada de registrar los productos de la tienda (mangas y figuras coleccionables), asociarlos a sus proveedores, hacer seguimiento de su estado y calcular su precio final de venta. Los datos se guardan en una base de datos.

---

## 1. Arquitectura y tecnologías

| Componente | Detalle |
|---|---|
| **Lenguaje** | Java 21 (LTS) |
| **JDK** | JDK 21 |
| **Gestor de dependencias** | Maven |
| **Interfaz gráfica** | JavaFX con vistas FXML|
| **Base de datos** | MySQL |
| **Arquitectura** | MVC + patrón DAO + patrón Repository |
| **Control de versiones** | Git y GitHub |

Flujo de las capas (el controlador nunca accede directamente a la base de datos):

```mermaid
flowchart LR
    V[Vista FXML] --> C[Controlador]
    C --> R[Repository]
    R --> D[DAO]
    D --> B[(Base de datos)]
```

---

## 2. Estructura del proyecto
 


## 3. Equipo

- **Benjamín Jara**
- **Magdalena Zúñiga**


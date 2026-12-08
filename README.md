# Tienda de Mangas y Figuras "Devil May Cry" — Sistema de Gestión de Productos

Aplicación de escritorio desarrollada con **Java 21** y **JavaFX**, encargada de registrar los productos de la tienda (mangas y figuras coleccionables), asociarlos a sus proveedores, hacer seguimiento de su estado y calcular su precio final de venta. Los datos se guardan en una base de datos.


---

## 1. Arquitectura y tecnologías

| Componente | Detalle |
|---|---|
| **Lenguaje** | Java 21 |
| **JDK** | JDK 21 |
| **Gestor de dependencias** | Maven |
| **Interfaz gráfica** | JavaFX con vista FXML  |
| **Base de datos** | MySQL|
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

## 2. Estructura del proyecto (Sujeto a cambios)

```
src/main/java/MVC
├── aplicacion      AplicacionPrincipal, Launcher
├── conexion        ConexionBD
├── controlador     ControladorPrincipal
├── dao             ProductoDAO, ProveedorDAO (interfaces) y sus implementaciones JDBC
├── excepcion       RegistroException y excepciones de validación
├── modelo          Producto (abstracta), Manga, Figura, Proveedor,
│                   Etiquetable (interfaz), EstadoProducto (enum)
└── repositorio     TiendaRepository (interfaz) y su implementación

src/main/resources
├── vista           vista_principal.fxml
```

---

## 3. Modelo de dominio

**`Producto`** es una clase abstracta con los datos comunes: código, nombre, editorial o fabricante, precio base (entre $1.000 y $300.000), estado y proveedor. Cada tipo calcula su precio final con su propia regla (polimorfismo).

| Tipo | Datos propios |
|---|---|
| **Manga** | Cantidad de tomos (1 a 150) · Idioma (español, inglés o japonés) |
| **Figura** | Altura (5 a 60 cm) · Edición limitada (sí o no) |

**`Etiquetable`** es una interfaz con el método `generarEtiqueta()`, implementada por `Manga` (muestra tomos e idioma) y `Figura` (muestra altura y si es edición limitada).

**`Proveedor`** tiene código (formato `PRV-000`), nombre de la empresa, país de origen (Japón, Estados Unidos, España o Chile) y teléfono de 9 dígitos. Un proveedor puede abastecer varios productos, y cada producto pertenece a un único proveedor.

---

## 4. Cálculo del precio final de venta

- **Manga:** `precio base × cantidad de tomos` (el precio base es el valor de cada tomo). Si el idioma es inglés o japonés, se suma un 20 % de ese subtotal.
- **Figura:** `precio base + $300 × altura en cm`. Si es edición limitada, se suma un 20 % de ese subtotal.

---

## 5. Reglas de negocio

1. **Código del producto:** `MG-` + 4 dígitos para mangas (ej. `MG-0001`) y `FG-` + 4 dígitos para figuras (ej. `FG-0001`). El prefijo identifica el tipo, no se repite y no puede modificarse una vez registrado. Al editar, el código y el tipo aparecen deshabilitados.
2. **Estados, en orden:** `Solicitado` → `En tránsito` → `En tienda` → `Vendido`. Todo producto se registra en `Solicitado`.
3. **Límite por proveedor (R2):** un proveedor puede tener como máximo **5 productos**, sin importar su tipo ni su estado (incluidos los vendidos). Al intentar registrar uno más, se rechaza con un mensaje que explica el motivo.
4. **Estado visible en la tabla (I2):** cada fila de la tabla principal tiene un estilo distinto según el estado del producto, y cambia de inmediato cuando el estado se modifica.
5. **Validaciones:** no se aceptan campos obligatorios vacíos, valores fuera de rango, opciones fuera de las listas cerradas ni códigos con formato incorrecto. Cada error se informa con un mensaje que indica qué campo corregir.

---

## 6. Funcionalidades (Sujeto a modificaciones)

- [ ] **1** – Registrar un producto desde un formulario en una vista secundaria, eligiendo un proveedor existente o registrándolo en el momento.
- [ ] **2** – Mostrar en la vista principal una tabla con código, tipo, proveedor, estado y precio final.
- [ ] **3** – Buscar en tiempo real por código o por datos del proveedor.
- [ ] **4** – Editar el producto seleccionado (el formulario se abre con sus datos cargados).
- [ ] **5** – Eliminar el producto seleccionado, con confirmación previa.
- [ ] **6** – En el formulario, habilitar solo los datos propios del tipo elegido.
- [ ] **7** – Persistencia en base de datos: los datos se mantienen al cerrar y volver a abrir la aplicación.

---

## 7. Datos de ejemplo (ficticios)

Todos los datos de la aplicación son inventados y no incluyen datos personales reales.

**Proveedores**

| Código | Nombre | País | Teléfono |
|---|---|---|---|
| PRV-001 | Tempest | Japón | 912345678 |
| PRV-002 | El Androide | Chile | 987654321 |
| PRV-003 | Dimite Pedro Sanchez | España | 951781874 |
| PRV-004 | Asociación George Kirk | Estados Unidos | 670981206 |

**Productos**

| Código | Nombre | Tipo | Detalle | Precio base | Precio final |
|---|---|---|---|---|---|
| MG-0001 | Atelier Of Witch Hat | Manga | 16 tomos, español | $11.000 | $176.000 |
| MG-0002 | Mushoku Tensei Jobless Reincarnation | Manga | 26 tomos, inglés | $12.000 | $374.400 |
| FG-0001 | Roxy Migurdia 1/7| Figura | 25 cm, edición limitada | $45.000 | $63.000 |
| FG-0002 | Dante Son of Sparda 1/3 | Figura | 45 cm, edición limitada | $72.000 | $102.600 |


---

## 8. Requisitos previos y ejecución

**Requisitos**

- JDK 21
- Maven 
- MySQL (Mediante Xampp)

**Pasos**

1. Clonar el repositorio:
   ```bash
   git clone <URL-del-repositorio>
   cd <carpeta-del-proyecto>
   ```
2. Crear la base de datos ejecutando el script SQL incluido en el proyecto.
3. Configurar la URL, el usuario y la contraseña de la base de datos en la clase `ConexionBD`.
4. Compilar y ejecutar:
   ```bash
   mvn clean javafx:run
   ```

---

## 9. Equipo

- **Benjamín Jara**
- **Magdalena Zúñiga**


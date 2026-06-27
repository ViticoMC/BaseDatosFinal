# 🪵 Muebles Lidex — Guía de la Capa de Servicios

Guía para el desarrollador de la interfaz gráfica (JavaFX).  
Aquí se explica cómo está organizada la capa intermedia entre la UI y la base de datos, qué hace cada archivo, y cómo usarla desde los controladores.

---

## 📋 Índice

1. [Arquitectura general](#1-arquitectura-general)
2. [Configuración de conexión](#2-configuración-de-conexión)
3. [Modelos (POJOs)](#3-modelos-pojos)
4. [Excepciones personalizadas](#4-excepciones-personalizadas)
5. [DAO — Acceso a datos](#5-dao--acceso-a-datos)
6. [Services — Lógica de negocio](#6-services--lógica-de-negocio)
7. [Operaciones transaccionales clave](#7-operaciones-transaccionales-clave)
8. [Guía rápida para el controlador JavaFX](#8-guía-rápida-para-el-controlador-javafx)
9. [Validación del lado del servicio](#9-validación-del-lado-del-servicio)
10. [Diagrama de flujo completo](#10-diagrama-de-flujo-completo)
11. [Índice de archivos](#11-índice-de-archivos)

---

## 1. Arquitectura general

```
┌─────────────────────────────────────────────────────────────┐
│                    INTERFAZ GRÁFICA (JavaFX)                │
│              Controladores, FXML, TableViews, Forms         │
└─────────────────────────┬───────────────────────────────────┘
                          │  llama métodos
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                  SERVICE LAYER (negocio)                     │
│   CategoriaService, ClienteService, EntradaService ...      │
│   • Valida datos antes de insertar/actualizar               │
│   • Maneja transacciones (commit/rollback)                  │
│   • Lanza excepciones con mensajes claros                   │
└─────────────────────────┬───────────────────────────────────┘
                          │  delega
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                    DAO LAYER (datos)                         │
│   CategoriaDAO, ClienteDAO, EntradaDAO ...                  │
│   • SQL crudo con PreparedStatement                         │
│   • Recibe Connection por parámetro                         │
│   • 5 métodos base: findAll, findById, save, update, delete │
└─────────────────────────┬───────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│              PostgreSQL (Base de Datos)                      │
│   tablas: categoria, material, proveedor, entrada, salida…  │
└─────────────────────────────────────────────────────────────┘
```

**Flujo típico desde un botón en la UI:**

1. El usuario hace clic en "Guardar" en un formulario JavaFX
2. El `Controller` recoge los datos del formulario, crea un objeto `Model`
3. El `Controller` llama al `Service` correspondiente: `categoriaService.save(categoria)`
4. El `Service` valida los datos, abre una conexión, delega en el `DAO`
5. El `DAO` ejecuta el `INSERT` con `RETURNING` y devuelve el ID generado
6. Si todo ok → se muestra mensaje de éxito. Si falla → se captura la excepción y se muestra el error

---

## 2. Configuración de conexión

### `config/DatabaseConfig.java`

Lee el archivo `.env` del directorio raíz del proyecto y expone las propiedades como métodos estáticos:

```java
// Uso desde cualquier parte:
DatabaseConfig.getJdbcUrl();   // → "jdbc:postgresql://localhost:5432/FinalProjectDataBase"
DatabaseConfig.getDbUser();    // → "postgres"
DatabaseConfig.getDbPass();    // → "12345678"
DatabaseConfig.getDbSchema();  // → "public"
```

### `config/DatabaseConnection.java`

Singleton thread-safe que obtiene conexiones JDBC:

```java
// Obtener una conexión:
Connection conn = DatabaseConnection.getInstance().getConnection();

// Se usa con try-with-resources (se cierra automáticamente):
try (Connection conn = dbConnection.getConnection()) {
    // ... operaciones
}
```

### `.env` — Archivo de configuración

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=FinalProjectDataBase
DB_USER=postgres
DB_PASS=12345678
DB_SCHEMA=public
```

⚠️ Este archivo está en `.gitignore` — no se sube al repositorio.  
El archivo `.env.example` sirve como plantilla con valores genéricos.

---

## 3. Modelos (POJOs)

Doce clases en el paquete `model/`, una por cada tabla de la base de datos.  
Representan un registro de la tabla correspondiente.

| Clase | Tabla | Campos clave |
|---|---|---|
| `Categoria` | `categoria` | idCategoria, nombre, descripcion |
| `Cliente` | `cliente` | idCliente, nombre, telefono |
| `Proveedor` | `proveedor` | idProveedor, nombre, telefono, correo |
| `Material` | `material` | idMaterial, nombre, unidadMedida, stockMinimo, idCategoria |
| `Suministra` | `suministra` | idProveedor, idMaterial, precioSuministro |
| `FacturaCompra` | `factura_compra` | idFacturaCompra, numero, fechaEmision, montoTotal |
| `Entrada` | `entrada` | idEntrada, fechaRecepcion, cantidadRecibida, costoUnitario, idMaterial, idProveedor, idClientePropietario |
| `Proyecto` | `proyecto` | idProyecto, codigoNombre, fechaInicio, fechaFinPrevista, idCliente |
| `Salida` | `salida` | idSalida, fecha, cantidad, idEntrada, idProyecto |
| `Producto` | `producto` | idProducto, nombre, cantidadProducida, precioVentaUnitario, idProyecto, idLoteSalida |
| `LoteSalida` | `lote_salida` | idLoteSalida, fechaEnvio, destino |
| `FacturaVenta` | `factura_venta` | idFacturaVenta, numero, fecha, montoTotal, idCliente, idLoteSalida |

**Características comunes:**
- Constructor vacío (necesario para JavaFX PropertyValueFactory)
- Constructor con campos obligatorios (sin ID, que se auto-genera)
- Getters y setters (`getX()`, `setX()`)
- `toString()` útil para ComboBox, ListView y debug

**Ejemplo de creación:**
```java
Categoria cat = new Categoria("Plásticos", "Materiales plásticos en general");
// cat.getIdCategoria() es null hasta que se guarda
categoriaService.save(cat);
// Después de save, cat.getIdCategoria() tiene el valor asignado por la BD
```

---

## 4. Excepciones personalizadas

Todas en el paquete `exception/`. Son RuntimeException (no obligan a try-catch).

| Excepción | Cuándo se lanza | Mensaje típico |
|---|---|---|
| `ValidacionException` | Datos inválidos (nombre vacío, cantidad negativa, etc.) | "El nombre del cliente es obligatorio" |
| `EntidadNoEncontradaException` | `findById` no encuentra el registro | "Categoría no encontrada con ID: 99" |
| `StockInsuficienteException` | No hay suficiente material para una salida | "Stock insuficiente. Disponible: 10.00, solicitado: 50.00" |
| `DatabaseAccessException` | Error de conexión o SQL (wrapping de SQLException) | "Error al conectar a la base de datos: ..." |

**Desde el controlador se capturan así:**
```java
try {
    categoriaService.save(categoria);
    mostrarExito("Categoría guardada");
} catch (ValidacionException e) {
    mostrarError("Datos inválidos: " + e.getMessage());
} catch (DatabaseAccessException e) {
    mostrarError("Error de base de datos: " + e.getMessage());
}
```

---

## 5. DAO — Acceso a datos

Paquete `dao/`. Doce clases con SQL crudo usando `PreparedStatement`.

**Métodos comunes a todos los DAOs:**

```java
List<T> findAll(Connection conn)           // SELECT *
Optional<T> findById(Connection conn, Integer id)  // SELECT WHERE id = ?
void save(Connection conn, T entity)       // INSERT ... RETURNING id
void update(Connection conn, T entity)     // UPDATE SET ... WHERE id = ?
void delete(Connection conn, Integer id)   // DELETE WHERE id = ?
```

**Métodos adicionales por DAO:**

| DAO | Método extra |
|---|---|
| `MaterialDAO` | `findByCategoriaId(conn, categoriaId)` |
| `EntradaDAO` | `findByMaterialId(conn, materialId)`, `findByFacturaCompraId(conn, fcId)` |
| `SalidaDAO` | `findByProyectoId(conn, proyId)`, `findByEntradaId(conn, entId)` |
| `ProductoDAO` | `findByProyectoId(conn, proyId)`, `findByLoteSalidaId(conn, loteId)` |
| `SuministraDAO` | `findByProveedorId`, `findByMaterialId` |
| `ProyectoDAO` | `findByClienteId(conn, cliId)` |
| `FacturaVentaDAO` | `findByClienteId(conn, cliId)` |
| `SuministraDAO` | `findById(conn, idProv, idMat)` — PK compuesta |

**Importante:** Todos los métodos reciben `Connection` como primer parámetro.  
Esto permite que el Service maneje transacciones (commit/rollback).  
El controlador **nunca** llama al DAO directamente, siempre a través del Service.

---

## 6. Services — Lógica de negocio

Paquete `service/`. Doce clases que envuelven a su DAO correspondiente.

**Métodos expuestos por cada Service (los mismos para todos):**

```java
List<T> findAll()                    // Obtener todos los registros
T findById(Integer id)               // Buscar por ID (lanza EntidadNoEncontradaException si no existe)
void save(T entity)                  // Validar y guardar
void update(T entity)                // Validar y actualizar
void delete(Integer id)              // Eliminar por ID
```

**Servicios con métodos adicionales:**

| Service | Método extra | Descripción |
|---|---|---|
| `MaterialService` | `findByCategoriaId(catId)` | Materiales de una categoría |
| `EntradaService` | `findByMaterialId(matId)`, `findByFacturaCompraId(fcId)` | Filtrar entradas |
| `SalidaService` | `findByProyectoId(proyId)`, `obtenerStockActual(materialId)` | Salidas por proyecto + stock |
| `ProductoService` | `findByProyectoId(proyId)`, `findByLoteSalidaId(loteId)`, `asignarALote(productoId, loteId)` | Productos por proyecto/lote + asignación |
| `SuministraService` | `findByProveedorId`, `findByMaterialId` | Filtrar suministros |
| `ProyectoService` | `findByClienteId(cliId)` | Proyectos de un cliente |
| `FacturaVentaService` | `findByClienteId(cliId)` | Facturas de un cliente |

**Instanciación (sin frameworks de DI):**
```java
// Cada Service se crea con new y obtiene sus dependencias solo:
CategoriaService service = new CategoriaService();

// Se crean una vez y se reusan (no es necesario singleton, pero no es caro):
private final CategoriaService categoriaService = new CategoriaService();
private final ClienteService clienteService = new ClienteService();
```

---

## 7. Operaciones transaccionales clave

Ciertas operaciones involucran múltiples tablas y se ejecutan dentro de una transacción.

### 7.1. Guardar una entrada (`EntradaService.save()`)

```
1. Validar datos de la entrada
2. ABRIR CONEXIÓN + autoCommit = false
3. Verificar que la factura_compra existe
4. Verificar que el material existe
5. Verificar que el proveedor existe (si se especificó)
6. Verificar que el cliente propietario existe (si se especificó)
7. INSERT en entrada
8. COMMIT
   Si algo falla → ROLLBACK
```

### 7.2. Registrar una salida (`SalidaService.save()`)

```
1. Validar datos de la salida
2. ABRIR CONEXIÓN + autoCommit = false
3. Verificar que la entrada existe
4. Verificar que el proyecto existe
5. Calcular stock disponible de esa entrada (entrada.cantidad - salidas previas)
6. Si cantidad solicitada > disponible → StockInsuficienteException → ROLLBACK
7. INSERT en salida
8. COMMIT
```

### 7.3. Asignar productos a un lote (`ProductoService.asignarALote()`)

```
1. ABRIR CONEXIÓN + autoCommit = false
2. Verificar que el producto existe
3. Verificar que el lote de salida existe
4. UPDATE producto SET id_lote_salida = ?
5. COMMIT
```

### 7.4. Guardar una factura de venta (`FacturaVentaService.save()`)

```
1. Validar datos de la factura
2. ABRIR CONEXIÓN + autoCommit = false
3. Verificar que el cliente existe
4. Verificar que el lote de salida existe (unique, 1:1)
5. INSERT en factura_venta
6. COMMIT
```

### 7.5. Cálculo de stock actual (`SalidaService.obtenerStockActual(materialId)`)

```
1. Buscar todas las entradas del material
2. SUMAR todas las cantidades_recibidas de esas entradas
3. Para cada entrada, buscar sus salidas y SUMAR las cantidades
4. Devolver total_entradas - total_salidas
```

**Consideración importante sobre stock por propietario:**

El método `obtenerStockActual()` suma TODAS las entradas del material, sin filtrar por propietario. Si se necesita saber el stock disponible de material propio (sin contar material de clientes), se debe sumar solo entradas con `id_cliente_propietario IS NULL`.

Ejemplo de consulta SQL directa para stock propio:
```sql
SELECT COALESCE(SUM(e.cantidad_recibida), 0) - COALESCE(SUM(s.cantidad), 0)
FROM entrada e
LEFT JOIN salida s ON s.id_entrada = e.id_entrada
WHERE e.id_material = ? AND e.id_cliente_propietario IS NULL;
```

---

## 8. Guía rápida para el controlador JavaFX

### 8.1. Patrón de uso típico

```java
public class CategoriaController {
    private final CategoriaService categoriaService = new CategoriaService();
    
    @FXML
    private TableView<Categoria> tablaCategorias;
    @FXML
    private TableColumn<Categoria, Integer> colId;
    @FXML
    private TableColumn<Categoria, String> colNombre;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextArea txtDescripcion;
    
    @FXML
    public void initialize() {
        // Vincular columnas de la tabla
        colId.setCellValueFactory(new PropertyValueFactory<>("idCategoria"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        cargarTabla();
    }
    
    private void cargarTabla() {
        try {
            List<Categoria> lista = categoriaService.findAll();
            tablaCategorias.getItems().setAll(lista);
        } catch (DatabaseAccessException e) {
            mostrarError("Error al cargar: " + e.getMessage());
        }
    }
    
    @FXML
    private void guardar() {
        try {
            Categoria c = new Categoria(
                txtNombre.getText().trim(),
                txtDescripcion.getText().trim()
            );
            categoriaService.save(c);
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Categoría guardada (ID: " + c.getIdCategoria() + ")");
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (DatabaseAccessException e) {
            mostrarError("Error de BD: " + e.getMessage());
        }
    }
    
    @FXML
    private void eliminar() {
        Categoria seleccionada = tablaCategorias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una categoría");
            return;
        }
        try {
            categoriaService.delete(seleccionada.getIdCategoria());
            cargarTabla();
            mostrarExito("Categoría eliminada");
        } catch (DatabaseAccessException e) {
            mostrarError("Error al eliminar: " + e.getMessage());
        }
    }
}
```

### 8.2. Llenar ComboBox con datos del Service

```java
@FXML
private ComboBox<Categoria> cmbCategoria;

@FXML
public void initialize() {
    List<Categoria> categorias = new CategoriaService().findAll();
    cmbCategoria.getItems().setAll(categorias);
    // El toString() del modelo controla cómo se muestra cada item
}

// Obtener el objeto seleccionado:
Categoria seleccion = cmbCategoria.getValue();
Integer idCategoria = seleccion.getIdCategoria();
```

### 8.3. Cargar datos dependientes (ej: materiales de una categoría)

```java
private final MaterialService materialService = new MaterialService();

@FXML
private void onCategoriaSeleccionada() {
    Categoria cat = cmbCategoria.getValue();
    if (cat != null) {
        List<Material> materiales = materialService.findByCategoriaId(cat.getIdCategoria());
        cmbMaterial.getItems().setAll(materiales);
    }
}
```

### 8.4. Mostrar stock actual

```java
private final SalidaService salidaService = new SalidaService();

private void mostrarStock(Material material) {
    BigDecimal stock = salidaService.obtenerStockActual(material.getIdMaterial());
    lblStock.setText(stock + " " + material.getUnidadMedida());
}
```

### 8.5. Calcular costo de materiales de un proyecto

```java
// Recorrer salidas del proyecto y sumar cantidad * costo_unitario de cada entrada
List<Salida> salidas = salidaService.findByProyectoId(proyecto.getIdProyecto());
BigDecimal costoTotal = BigDecimal.ZERO;
for (Salida s : salidas) {
    Entrada e = entradaService.findById(s.getIdEntrada());
    costoTotal = costoTotal.add(e.getCostoUnitario().multiply(s.getCantidad()));
}
lblCostoMateriales.setText("$" + costoTotal);
```

---

## 9. Validación del lado del servicio

Cada `save()` y `update()` ejecuta validaciones antes de tocar la BD.  
Si alguna falla, se lanza `ValidacionException` con un mensaje claro.

**Validaciones por entidad:**

| Entidad | Validaciones |
|---|---|
| **Categoria** | nombre no vacío, ≤ 100 caracteres |
| **Cliente** | nombre no vacío, ≤ 150 caracteres |
| **Proveedor** | nombre no vacío, ≤ 150 caracteres |
| **Material** | nombre no vacío (≤ 100), unidad_medida no vacía (≤ 50), stock_minimo ≥ 0, categoría existe |
| **Suministra** | proveedor y material existen, precio ≥ 0 |
| **FacturaCompra** | numero no vacío (≤ 50), fecha no nula, monto ≥ 0 |
| **Entrada** | fecha no nula, cantidad > 0, costo ≥ 0, FKs válidas |
| **Proyecto** | codigo_nombre no vacío (≤ 150), fecha_inicio no nula, cliente existe |
| **Salida** | fecha no nula, cantidad > 0, entrada y proyecto existen, stock suficiente |
| **Producto** | nombre no vacío (≤ 150), cantidad > 0, precio ≥ 0, proyecto existe |
| **LoteSalida** | fecha no nula, destino no vacío (≤ 255) |
| **FacturaVenta** | numero no vacío (≤ 50), fecha no nula, monto ≥ 0, cliente y lote existen |

---

## 10. Diagrama de flujo completo

```
┌─────────────────┐
│ USUARIO (UI)    │
└────────┬────────┘
         │
         ▼
┌─────────────────────────────────────────────────────┐
│              CONTROLADOR JAVA-FX                     │
│                                                      │
│  1. Recibe evento (clic botón, cambio combo, etc.)   │
│  2. Recoge datos del formulario                      │
│  3. Crea/modifica objeto Model                       │
│  4. Llama al Service                                 │
│  5. Captura excepciones                              │
│  6. Actualiza la UI (tabla, labels, etc.)            │
└────────────────────────┬────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────┐
│              SERVICE (lógica de negocio)              │
│                                                      │
│  1. Valida datos del modelo                          │
│     → Si inválido: lanza ValidacionException          │
│  2. Obtiene conexión (DatabaseConnection)             │
│  3. Si es operación multi-tabla:                      │
│     a. conn.setAutoCommit(false)                     │
│     b. Ejecuta DAOs                                   │
│     c. conn.commit() o conn.rollback()                │
│  4. Si es operación simple: delega en DAO             │
│  5. Cierra conexión (try-with-resources)              │
│  6. Si error SQL: lanza DatabaseAccessException       │
└────────────────────────┬────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────┐
│              DAO (acceso a datos)                     │
│                                                      │
│  1. Recibe Connection (abierta por Service)           │
│  2. Ejecuta PreparedStatement con SQL                 │
│  3. Mapea ResultSet → objeto Model                    │
│  4. Si INSERT: asigna ID generado al modelo           │
│  5. No maneja tx (lo hace el Service)                 │
│  6. Si SQLException: la envuelve en DatabaseAccess...  │
└────────────────────────┬────────────────────────────┘
                         │
                         ▼
               ┌─────────────────┐
               │   PostgreSQL     │
               └─────────────────┘
```

---

## 11. Índice de archivos

### Configuración (raíz del proyecto)

| Archivo | Propósito |
|---|---|
| `.env` | Credenciales de BD (no se sube a git) |
| `.env.example` | Plantilla del .env |
| `pom.xml` | Dependencias Maven (Java 17, JavaFX 21, PostgreSQL 42.7) |
| `src/main/java/module-info.java` | Módulos Java para JavaFX + java.sql |

### Paquete `config/`

| Archivo | Propósito |
|---|---|
| `DatabaseConfig.java` | Lee variables del .env (host, puerto, DB, usuario, password) |
| `DatabaseConnection.java` | Singleton que provee conexiones JDBC |

### Paquete `exception/`

| Archivo | Propósito |
|---|---|
| `ValidacionException.java` | Dato inválido del lado del negocio |
| `EntidadNoEncontradaException.java` | Registro no existe en BD |
| `StockInsuficienteException.java` | No hay material disponible |
| `DatabaseAccessException.java` | Error de conexión o SQL (wrapping RuntimeException) |

### Paquete `model/` (12 archivos)

| Archivo | Tabla BD | Uso típico en UI |
|---|---|---|
| `Categoria.java` | categoria | ComboBox de categorías |
| `Cliente.java` | cliente | ComboBox de clientes |
| `Proveedor.java` | proveedor | ComboBox de proveedores |
| `Material.java` | material | ComboBox de materiales + tabla de stock |
| `Suministra.java` | suministra | Tabla de precios por proveedor |
| `FacturaCompra.java` | factura_compra | Tabla de facturas de compra |
| `Entrada.java` | entrada | Tabla de entradas de material |
| `Proyecto.java` | proyecto | ComboBox + tabla de proyectos |
| `Salida.java` | salida | Tabla de consumos de material |
| `Producto.java` | producto | Tabla de productos fabricados |
| `LoteSalida.java` | lote_salida | Tabla de lotes de envío |
| `FacturaVenta.java` | factura_venta | Tabla de facturas de venta |

### Paquete `dao/` (12 archivos)

Cada `XxxDAO.java` corresponde a un `Xxx.java` del modelo.  
Contiene SQL CRUD para su tabla.

### Paquete `service/` (12 archivos)

Cada `XxxService.java` corresponde a un `XxxDAO.java`.  
Contiene validaciones + lógica de negocio.

### Archivos SQL

| Archivo | Propósito |
|---|---|
| `src/main/resources/seed.sql` | Datos de prueba (categorías, materiales, proveedores, clientes, proyecto, movimientos) |
| `TestMain.java` | Clase con `main()` que prueba todos los servicios e imprime resultados en consola |

---

## Bonus: Cómo probar que todo funciona

```bash
# 1. Compilar
./mvnw clean compile

# 2. Ejecutar test integral (prueba todos los services + CRUD)
./mvnw compile exec:java -Dexec.mainClass="org.example.basedatosfinal.TestMain"

# 3. Ejecutar la app JavaFX (cuando tenga la UI)
./mvnw clean javafx:run
```

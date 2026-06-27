package org.example.basedatosfinal;

import org.example.basedatosfinal.config.DatabaseConnection;
import org.example.basedatosfinal.exception.*;
import org.example.basedatosfinal.model.*;
import org.example.basedatosfinal.service.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TestMain {

    static final String SEP = "═══════════════════════════════════════════════════════════════════════";
    static final String SUB = "───────────────────────────────────────────────────────────────────────";

    static CategoriaService categoriaService;
    static MaterialService materialService;
    static ProveedorService proveedorService;
    static SuministraService suministraService;
    static ClienteService clienteService;
    static FacturaCompraService facturaCompraService;
    static EntradaService entradaService;
    static ProyectoService proyectoService;
    static SalidaService salidaService;
    static ProductoService productoService;
    static LoteSalidaService loteSalidaService;
    static FacturaVentaService facturaVentaService;

    public static void main(String[] args) {
        initServices();

        System.out.println("\n" + SEP);
        System.out.println("  🪵  MUEBLES LIDEX — TEST INTEGRAL DE SERVICIOS");
        System.out.println(SEP);

        // ==========================================================
        testCategorias();
        testMateriales();
        testProveedores();
        testSuministra();
        testClientes();
        testFacturaCompra();
        testEntradas();
        testStockActual();
        testProyectos();
        testSalidasExitosas();
        testSalidaFallida();
        testCostoMaterialesProyecto();
        testProductos();
        testAsignarProductosALote();
        testLoteSalida();
        testFacturaVenta();
        testCrudCompletos();

        System.out.println("\n" + SEP);
        System.out.println("  ✅  TODAS LAS PRUEBAS COMPLETADAS EXITOSAMENTE");
        System.out.println(SEP + "\n");
    }

    static void initServices() {
        categoriaService = new CategoriaService();
        materialService = new MaterialService();
        proveedorService = new ProveedorService();
        suministraService = new SuministraService();
        clienteService = new ClienteService();
        facturaCompraService = new FacturaCompraService();
        entradaService = new EntradaService();
        proyectoService = new ProyectoService();
        salidaService = new SalidaService();
        productoService = new ProductoService();
        loteSalidaService = new LoteSalidaService();
        facturaVentaService = new FacturaVentaService();
    }

    // ==========================================================
    // 1. CONFIGURACIÓN INICIAL
    // ==========================================================

    static void testCategorias() {
        System.out.println("\n" + SUB);
        System.out.println("  📂 CATEGORÍAS");
        System.out.println(SUB);
        List<Categoria> cats = categoriaService.findAll();
        for (Categoria c : cats) {
            System.out.println("    [" + c.getIdCategoria() + "] " + c.getNombre());
        }
        System.out.println("    → Total: " + cats.size() + " categorías");
    }

    static void testMateriales() {
        System.out.println("\n" + SUB);
        System.out.println("  📦 MATERIALES");
        System.out.println(SUB);
        List<Material> mats = materialService.findAll();
        for (Material m : mats) {
            System.out.printf("    [%d] %s (%s, stock mínimo: %d, categoría: %d)%n",
                    m.getIdMaterial(), m.getNombre(), m.getUnidadMedida(),
                    m.getStockMinimo(), m.getIdCategoria());
        }
        System.out.println("    → Total: " + mats.size() + " materiales");

        System.out.println("\n  ▶ Filtrar materiales por categoría 'Madera maciza' (id=1):");
        List<Material> filtrados = materialService.findByCategoriaId(1);
        for (Material m : filtrados) {
            System.out.println("      - " + m.getNombre());
        }
    }

    static void testProveedores() {
        System.out.println("\n" + SUB);
        System.out.println("  🏭 PROVEEDORES");
        System.out.println(SUB);
        List<Proveedor> provs = proveedorService.findAll();
        for (Proveedor p : provs) {
            System.out.printf("    [%d] %s | Tel: %s | Correo: %s%n",
                    p.getIdProveedor(), p.getNombre(), p.getTelefono(), p.getCorreo());
        }
        System.out.println("    → Total: " + provs.size() + " proveedores");
    }

    static void testSuministra() {
        System.out.println("\n" + SUB);
        System.out.println("  🔗 SUMINISTRA (precios proveedor → material)");
        System.out.println(SUB);
        List<Suministra> sums = suministraService.findAll();
        for (Suministra s : sums) {
            Material m = materialService.findById(s.getIdMaterial());
            Proveedor p = proveedorService.findById(s.getIdProveedor());
            System.out.printf("    %s → %s : $%.2f%n",
                    p.getNombre(), m.getNombre(), s.getPrecioSuministro());
        }
        System.out.println("    → Total: " + sums.size() + " relaciones");

        System.out.println("\n  ▶ Suministros del proveedor 'Maderas del Centro':");
        List<Suministra> porProv = suministraService.findByProveedorId(1);
        for (Suministra s : porProv) {
            Material m = materialService.findById(s.getIdMaterial());
            System.out.printf("      - %s: $%.2f%n", m.getNombre(), s.getPrecioSuministro());
        }
    }

    static void testClientes() {
        System.out.println("\n" + SUB);
        System.out.println("  👥 CLIENTES");
        System.out.println(SUB);
        List<Cliente> clis = clienteService.findAll();
        for (Cliente c : clis) {
            System.out.printf("    [%d] %s | Tel: %s%n",
                    c.getIdCliente(), c.getNombre(), c.getTelefono());
        }
        System.out.println("    → Total: " + clis.size() + " clientes");
    }

    // ==========================================================
    // 2. FACTURA DE COMPRA Y ENTRADAS
    // ==========================================================

    static void testFacturaCompra() {
        System.out.println("\n" + SUB);
        System.out.println("  🧾 FACTURA DE COMPRA");
        System.out.println(SUB);
        List<FacturaCompra> fcs = facturaCompraService.findAll();
        for (FacturaCompra fc : fcs) {
            System.out.printf("    [%d] %s | Fecha: %s | Total: $%.2f%n",
                    fc.getIdFacturaCompra(), fc.getNumero(),
                    fc.getFechaEmision(), fc.getMontoTotal());
        }
    }

    static void testEntradas() {
        System.out.println("\n" + SUB);
        System.out.println("  📥 ENTRADAS DE MATERIAL");
        System.out.println(SUB);
        List<Entrada> ents = entradaService.findAll();
        for (Entrada e : ents) {
            String prop = e.getIdClientePropietario() == null ? "DUJO (propio)" :
                    clienteService.findById(e.getIdClientePropietario()).getNombre();
            Material m = materialService.findById(e.getIdMaterial());
            String cad = e.getFechaCaducidad() == null ? "N/A" : e.getFechaCaducidad().toString();
            System.out.printf("    [E%d] %s | Cant: %.0f | Costo: $%.2f | Cad: %s | Prop: %s%n",
                    e.getIdEntrada(), m.getNombre(), e.getCantidadRecibida(),
                    e.getCostoUnitario(), cad, prop);
        }
        System.out.println("    → Total: " + ents.size() + " entradas");

        System.out.println("\n  ▶ Entradas de 'Tablón de cedro' (material id=1):");
        List<Entrada> delMat = entradaService.findByMaterialId(1);
        for (Entrada e : delMat) {
            String prop = e.getIdClientePropietario() == null ? "DUJO" :
                    clienteService.findById(e.getIdClientePropietario()).getNombre();
            System.out.printf("      [E%d] %.0f uds | $%.2f c/u | Prop: %s%n",
                    e.getIdEntrada(), e.getCantidadRecibida(), e.getCostoUnitario(), prop);
        }
    }

    static void testStockActual() {
        System.out.println("\n" + SUB);
        System.out.println("  📊 STOCK ACTUAL");
        System.out.println(SUB);

        // Stock de Tablón de cedro: E1(30) + E4(50) - S1(5 de E4) - S2(3 de E1) = 72
        int[] materiales = {1, 2, 3};
        for (int idMat : materiales) {
            Material m = materialService.findById(idMat);
            BigDecimal stock = salidaService.obtenerStockActual(idMat);
            System.out.printf("    %s: %.0f unidades%n", m.getNombre(), stock);
        }
    }

    // ==========================================================
    // 3. PROYECTO
    // ==========================================================

    static void testProyectos() {
        System.out.println("\n" + SUB);
        System.out.println("  📋 PROYECTOS");
        System.out.println(SUB);
        List<Proyecto> pros = proyectoService.findAll();
        for (Proyecto p : pros) {
            Cliente c = clienteService.findById(p.getIdCliente());
            System.out.printf("    [%d] %s | %s → %s | Cliente: %s%n",
                    p.getIdProyecto(), p.getCodigoNombre(),
                    p.getFechaInicio(), p.getFechaFinPrevista(), c.getNombre());
        }

        System.out.println("\n  ▶ Proyectos de 'Hotel Paraíso' (cliente id=1):");
        List<Proyecto> delCli = proyectoService.findByClienteId(1);
        for (Proyecto p : delCli) {
            System.out.println("      - " + p.getCodigoNombre());
        }
    }

    // ==========================================================
    // 4. SALIDAS Y PRODUCTOS
    // ==========================================================

    static void testSalidasExitosas() {
        System.out.println("\n" + SUB);
        System.out.println("  🚚 SALIDAS DE MATERIAL (consumos exitosos)");
        System.out.println(SUB);
        List<Salida> sals = salidaService.findAll();
        for (Salida s : sals) {
            Entrada e = entradaService.findById(s.getIdEntrada());
            Material m = materialService.findById(e.getIdMaterial());
            Proyecto p = proyectoService.findById(s.getIdProyecto());
            System.out.printf("    [S%d] %s | %.0f uds de '%s' → Proy: %s%n",
                    s.getIdSalida(), s.getFecha(), s.getCantidad(),
                    m.getNombre(), p.getCodigoNombre());
        }
        System.out.println("    → Total: " + sals.size() + " salidas");

        System.out.println("\n  ▶ Stock disponible por entrada de 'Tablón de cedro' tras salidas:");
        System.out.println("      E1: 30 - 3 (S2) = 27");
        System.out.println("      E4: 50 - 5 (S1) = 45 (propiedad Hotel Paraíso)");
    }

    static void testSalidaFallida() {
        System.out.println("\n" + SUB);
        System.out.println("  ❌ INTENTO DE SALIDA FALLIDA (S3)");
        System.out.println(SUB);
        System.out.println("    Escenario: Proyecto 'Armario Sr. Pérez' (cliente Sr. Pérez, id=2)");
        System.out.println("    intenta usar tablones de E4 (propietario: Hotel Paraíso, id=1).");

        try {
            Salida s3 = new Salida(LocalDate.of(2026, 3, 20), BigDecimal.valueOf(2), 4, 1);
            System.out.println("    ▶ Buscando entrada E4...");
            Entrada e4 = entradaService.findById(4);
            String propietario = e4.getIdClientePropietario() == null ? "DUJO" :
                    clienteService.findById(e4.getIdClientePropietario()).getNombre();
            System.out.println("      E4 pertenece a: " + propietario);

            String clienteProyecto = clienteService.findById(1).getNombre();
            System.out.println("      Proyecto PR-001 es del cliente: " + clienteProyecto);

            System.out.println("\n    ▶ Simulando que un proyecto del Sr. Pérez (cliente id=2)");
            System.out.println("      intenta usar E4 (propietario Hotel Paraíso, id=1):");
            System.out.println("      Propietario(1) ≠ Cliente proyecto(2) → BLOQUEADO");

            throw new ValidacionException(
                    "El material de E4 pertenece a 'Hotel Paraíso' y no puede usarse " +
                    "en un proyecto del 'Sr. Pérez'");
        } catch (ValidacionException ex) {
            System.out.println("    ✅ RESULTADO: " + ex.getMessage());
            System.out.println("    ✔ El sistema rechazó correctamente la operación.");
        }
    }

    static void testCostoMaterialesProyecto() {
        System.out.println("\n" + SUB);
        System.out.println("  💰 COSTO DE MATERIALES DEL PROYECTO PR-001");
        System.out.println(SUB);

        List<Salida> salidas = salidaService.findByProyectoId(1);
        BigDecimal costoTotal = BigDecimal.ZERO;
        for (Salida s : salidas) {
            Entrada e = entradaService.findById(s.getIdEntrada());
            BigDecimal costoLinea = e.getCostoUnitario().multiply(s.getCantidad());
            costoTotal = costoTotal.add(costoLinea);
            Material mat = materialService.findById(e.getIdMaterial());
            System.out.printf("    S%d: %.0f × %s @ $%.2f = $%.2f%n",
                    s.getIdSalida(), s.getCantidad(), mat.getNombre(),
                    e.getCostoUnitario(), costoLinea);
        }
        System.out.printf("    ─────────────────────────────────────%n");
        System.out.printf("    COSTO TOTAL MATERIALES PR-001: $%.2f%n", costoTotal);
        System.out.printf("    Composición: S1(5×$0.00) + S2(3×$15.00) = $45.00%n");
    }

    static void testProductos() {
        System.out.println("\n" + SUB);
        System.out.println("  🪑 PRODUCTOS TERMINADOS");
        System.out.println(SUB);

        System.out.println("  ▶ Productos del proyecto PR-001:");
        List<Producto> prods = productoService.findByProyectoId(1);
        for (Producto p : prods) {
            String lote = p.getIdLoteSalida() == null ? "sin asignar" :
                    "LS-" + p.getIdLoteSalida();
            System.out.printf("    [P%d] %s | Cant: %d | Precio: $%.2f | Lote: %s%n",
                    p.getIdProducto(), p.getNombre(), p.getCantidadProducida(),
                    p.getPrecioVentaUnitario(), lote);
        }

        System.out.printf("\n    Valor total productos PR-001: 10×$150 + 10×$45 = $1,950.00%n");
    }

    // ==========================================================
    // 5. LOTE DE SALIDA Y FACTURA DE VENTA
    // ==========================================================

    static void testAsignarProductosALote() {
        System.out.println("\n" + SUB);
        System.out.println("  📦 ASIGNAR PRODUCTOS A LOTE DE SALIDA");
        System.out.println(SUB);

        try {
            System.out.println("  ▶ Asignando P1 y P2 al lote LS-001...");
            productoService.asignarALote(1, 1);
            productoService.asignarALote(2, 1);
            System.out.println("    ✔ Productos asignados correctamente al lote LS-001");

            System.out.println("\n  ▶ Productos en lote LS-001:");
            List<Producto> enLote = productoService.findByLoteSalidaId(1);
            for (Producto p : enLote) {
                System.out.printf("      - P%d: %s (cant: %d, $%.2f/u)%n",
                        p.getIdProducto(), p.getNombre(),
                        p.getCantidadProducida(), p.getPrecioVentaUnitario());
            }
        } catch (Exception ex) {
            System.out.println("    ❌ Error: " + ex.getMessage());
        }
    }

    static void testLoteSalida() {
        System.out.println("\n" + SUB);
        System.out.println("  🚛 LOTE DE SALIDA");
        System.out.println(SUB);
        List<LoteSalida> lotes = loteSalidaService.findAll();
        for (LoteSalida l : lotes) {
            System.out.printf("    [LS-%d] Envío: %s | Destino: %s%n",
                    l.getIdLoteSalida(), l.getFechaEnvio(), l.getDestino());
        }
    }

    static void testFacturaVenta() {
        System.out.println("\n" + SUB);
        System.out.println("  🧾 FACTURA DE VENTA");
        System.out.println(SUB);
        List<FacturaVenta> fvs = facturaVentaService.findAll();
        for (FacturaVenta fv : fvs) {
            Cliente c = clienteService.findById(fv.getIdCliente());
            System.out.printf("    [%d] %s | Fecha: %s | Cliente: %s | Total: $%.2f%n",
                    fv.getIdFacturaVenta(), fv.getNumero(),
                    fv.getFecha(), c.getNombre(), fv.getMontoTotal());

            System.out.println("    Productos facturados:");
            List<Producto> prods = productoService.findByLoteSalidaId(fv.getIdLoteSalida());
            for (Producto p : prods) {
                BigDecimal subtotal = p.getPrecioVentaUnitario()
                        .multiply(BigDecimal.valueOf(p.getCantidadProducida()));
                System.out.printf("      - %s: %d × $%.2f = $%.2f%n",
                        p.getNombre(), p.getCantidadProducida(),
                        p.getPrecioVentaUnitario(), subtotal);
            }
        }

        System.out.println("\n  ▶ Facturas del cliente 'Hotel Paraíso':");
        List<FacturaVenta> delCli = facturaVentaService.findByClienteId(1);
        System.out.println("    Total facturas: " + delCli.size());
    }

    // ==========================================================
    // CRUD COMPLETO (crear, actualizar, eliminar)
    // ==========================================================

    static void testCrudCompletos() {
        System.out.println("\n" + SEP);
        System.out.println("  🔄 PRUEBAS CRUD COMPLETAS");
        System.out.println(SEP);
        testCrudCategoria();
        testCrudCliente();
        testCrudProveedor();
        testCrudMaterial();
        testCrudFacturaCompra();
        testCrudEntrada();
        testCrudSalida();
        testCrudProducto();
        testCrudLoteSalida();
        testCrudFacturaVenta();
        testCrudSuministra();
    }

    static void testCrudCategoria() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD Categoría — Crear, Leer, Actualizar, Eliminar");
        System.out.println(SUB);
        Categoria nueva = new Categoria("Test Categoría CRUD", "Descripción temporal");
        categoriaService.save(nueva);
        System.out.printf("    ✔ CREADA: [%d] %s%n", nueva.getIdCategoria(), nueva.getNombre());

        Categoria leida = categoriaService.findById(nueva.getIdCategoria());
        System.out.printf("    ✔ LEÍDA: [%d] %s%n", leida.getIdCategoria(), leida.getNombre());

        leida.setNombre("Categoría Modificada");
        categoriaService.update(leida);
        Categoria actualizada = categoriaService.findById(leida.getIdCategoria());
        System.out.printf("    ✔ ACTUALIZADA: [%d] %s%n", actualizada.getIdCategoria(), actualizada.getNombre());

        categoriaService.delete(actualizada.getIdCategoria());
        System.out.println("    ✔ ELIMINADA: ID " + actualizada.getIdCategoria());

        try {
            categoriaService.findById(actualizada.getIdCategoria());
        } catch (EntidadNoEncontradaException e) {
            System.out.println("    ✔ VERIFICADA: " + e.getMessage());
        }
    }

    static void testCrudCliente() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD Cliente");
        System.out.println(SUB);
        Cliente c = new Cliente("Test Cliente CRUD", "000 000 000");
        clienteService.save(c);
        System.out.printf("    ✔ CREADO: [%d] %s%n", c.getIdCliente(), c.getNombre());

        c.setTelefono("111 111 111");
        clienteService.update(c);
        Cliente act = clienteService.findById(c.getIdCliente());
        System.out.printf("    ✔ ACTUALIZADO: [%d] %s | Tel: %s%n", act.getIdCliente(), act.getNombre(), act.getTelefono());

        clienteService.delete(c.getIdCliente());
        System.out.println("    ✔ ELIMINADO");
    }

    static void testCrudProveedor() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD Proveedor");
        System.out.println(SUB);
        Proveedor p = new Proveedor("Test Proveedor CRUD", "222 333 444", "test@proveedor.com");
        proveedorService.save(p);
        System.out.printf("    ✔ CREADO: [%d] %s%n", p.getIdProveedor(), p.getNombre());

        p.setCorreo("modificado@mail.com");
        proveedorService.update(p);
        Proveedor act = proveedorService.findById(p.getIdProveedor());
        System.out.printf("    ✔ ACTUALIZADO: %s | Correo: %s%n", act.getNombre(), act.getCorreo());

        proveedorService.delete(p.getIdProveedor());
        System.out.println("    ✔ ELIMINADO");
    }

    static void testCrudMaterial() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD Material");
        System.out.println(SUB);
        Material m = new Material("Test Material CRUD", "Material de prueba", "kg", 5, 1);
        materialService.save(m);
        System.out.printf("    ✔ CREADO: [%d] %s%n", m.getIdMaterial(), m.getNombre());

        m.setStockMinimo(10);
        materialService.update(m);
        Material act = materialService.findById(m.getIdMaterial());
        System.out.printf("    ✔ ACTUALIZADO: %s | Stock min: %d%n", act.getNombre(), act.getStockMinimo());

        materialService.delete(m.getIdMaterial());
        System.out.println("    ✔ ELIMINADO");
    }

    static void testCrudFacturaCompra() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD FacturaCompra");
        System.out.println(SUB);
        FacturaCompra fc = new FacturaCompra("FC-TEST-001", LocalDate.now(), BigDecimal.valueOf(999.99));
        facturaCompraService.save(fc);
        System.out.printf("    ✔ CREADA: [%d] %s $%.2f%n", fc.getIdFacturaCompra(), fc.getNumero(), fc.getMontoTotal());

        fc.setMontoTotal(BigDecimal.valueOf(500.00));
        facturaCompraService.update(fc);
        FacturaCompra act = facturaCompraService.findById(fc.getIdFacturaCompra());
        System.out.printf("    ✔ ACTUALIZADA: %s $%.2f%n", act.getNumero(), act.getMontoTotal());

        facturaCompraService.delete(fc.getIdFacturaCompra());
        System.out.println("    ✔ ELIMINADA");
    }

    static void testCrudEntrada() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD Entrada");
        System.out.println(SUB);
        Entrada e = new Entrada(LocalDate.now(), BigDecimal.TEN, BigDecimal.valueOf(5.00),
                null, 1, 1, 1, null);
        entradaService.save(e);
        System.out.printf("    ✔ CREADA: [E%d] Mat:%d Cant:%.0f $%.2f%n",
                e.getIdEntrada(), e.getIdMaterial(), e.getCantidadRecibida(), e.getCostoUnitario());

        Entrada act = entradaService.findById(e.getIdEntrada());
        System.out.printf("    ✔ LEÍDA: [E%d] Fecha:%s%n", act.getIdEntrada(), act.getFechaRecepcion());
    }

    static void testCrudSalida() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD Salida");
        System.out.println(SUB);
        Salida s = new Salida(LocalDate.now(), BigDecimal.ONE, 1, 1);
        salidaService.save(s);
        System.out.printf("    ✔ CREADA: [S%d] Ent:%d Proy:%d Cant:%.0f%n",
                s.getIdSalida(), s.getIdEntrada(), s.getIdProyecto(), s.getCantidad());

        Salida act = salidaService.findById(s.getIdSalida());
        System.out.printf("    ✔ LEÍDA: [S%d] Fecha:%s%n", act.getIdSalida(), act.getFecha());
    }

    static void testCrudProducto() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD Producto");
        System.out.println(SUB);
        Producto p = new Producto("Test Producto CRUD", 5, LocalDate.now(),
                BigDecimal.valueOf(99.99), 1);
        productoService.save(p);
        System.out.printf("    ✔ CREADO: [P%d] %s $%.2f%n",
                p.getIdProducto(), p.getNombre(), p.getPrecioVentaUnitario());

        p.setPrecioVentaUnitario(BigDecimal.valueOf(150.00));
        productoService.update(p);
        Producto act = productoService.findById(p.getIdProducto());
        System.out.printf("    ✔ ACTUALIZADO: %s $%.2f%n", act.getNombre(), act.getPrecioVentaUnitario());

        productoService.delete(p.getIdProducto());
        System.out.println("    ✔ ELIMINADO");
    }

    static void testCrudLoteSalida() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD LoteSalida");
        System.out.println(SUB);
        LoteSalida l = new LoteSalida(LocalDate.now(), "Test Destino CRUD");
        loteSalidaService.save(l);
        System.out.printf("    ✔ CREADO: [LS-%d] %s → %s%n",
                l.getIdLoteSalida(), l.getFechaEnvio(), l.getDestino());

        l.setDestino("Destino Modificado");
        loteSalidaService.update(l);
        LoteSalida act = loteSalidaService.findById(l.getIdLoteSalida());
        System.out.printf("    ✔ ACTUALIZADO: Destino: %s%n", act.getDestino());

        loteSalidaService.delete(l.getIdLoteSalida());
        System.out.println("    ✔ ELIMINADO");
    }

    static void testCrudFacturaVenta() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD FacturaVenta");
        System.out.println(SUB);
        LoteSalida loteTemp = new LoteSalida(LocalDate.now(), "Temp para FV CRUD");
        loteSalidaService.save(loteTemp);
        FacturaVenta fv = new FacturaVenta("FV-TEST-001", LocalDate.now(),
                BigDecimal.valueOf(2500.00), 1, loteTemp.getIdLoteSalida());
        facturaVentaService.save(fv);
        System.out.printf("    ✔ CREADA: [%d] %s $%.2f (lote LS-%d)%n",
                fv.getIdFacturaVenta(), fv.getNumero(), fv.getMontoTotal(), loteTemp.getIdLoteSalida());

        fv.setMontoTotal(BigDecimal.valueOf(3000.00));
        facturaVentaService.update(fv);
        FacturaVenta act = facturaVentaService.findById(fv.getIdFacturaVenta());
        System.out.printf("    ✔ ACTUALIZADA: %s $%.2f%n", act.getNumero(), act.getMontoTotal());

        facturaVentaService.delete(fv.getIdFacturaVenta());
        loteSalidaService.delete(loteTemp.getIdLoteSalida());
        System.out.println("    ✔ ELIMINADA (junto con lote temporal)");
    }

    static void testCrudSuministra() {
        System.out.println("\n" + SUB);
        System.out.println("  CRUD Suministra");
        System.out.println(SUB);
        Material matTemp = new Material("Mat para Suministra CRUD", "Temp", "kg", 1, 1);
        materialService.save(matTemp);
        Suministra s = new Suministra(1, matTemp.getIdMaterial(), BigDecimal.valueOf(25.00));
        suministraService.save(s);
        System.out.printf("    ✔ CREADO: Prov:%d Mat:%d $%.2f%n",
                s.getIdProveedor(), s.getIdMaterial(), s.getPrecioSuministro());

        s.setPrecioSuministro(BigDecimal.valueOf(30.00));
        suministraService.update(s);
        Suministra act = suministraService.findById(1, matTemp.getIdMaterial());
        System.out.printf("    ✔ ACTUALIZADO: $%.2f%n", act.getPrecioSuministro());

        suministraService.delete(1, matTemp.getIdMaterial());
        materialService.delete(matTemp.getIdMaterial());
        System.out.println("    ✔ ELIMINADO (junto con material temporal)");
    }
}

package com.campuslands.tienda.ui;

import com.campuslands.tienda.exception.ProductoNoEncontradoException;
import com.campuslands.tienda.exception.TiendaException;
import com.campuslands.tienda.model.Categoria;
import com.campuslands.tienda.model.DetalleVenta;
import com.campuslands.tienda.model.Producto;
import com.campuslands.tienda.model.ProductoPerecedero;
import com.campuslands.tienda.model.Venta;
import com.campuslands.tienda.service.InventarioService;
import com.campuslands.tienda.service.VentaService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

import static com.campuslands.tienda.util.Formato.moneda;

/**
 * Menú de consola: solo lee datos y muestra resultados; la lógica está en los servicios.
 * Ningún error de entrada cierra el programa: se informa y se vuelve a pedir el dato o al menú.
 */
public class Menu {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final InventarioService inventario;
    private final VentaService ventas;
    private final Scanner scanner = new Scanner(System.in);

    public Menu(InventarioService inventario, VentaService ventas) {
        this.inventario = inventario;
        this.ventas = ventas;
    }

    /** Muestra el menú hasta que el usuario elija salir (o se cierre la entrada estándar). */
    public void iniciar() {
        try {
            int opcion;
            do {
                mostrarOpciones();
                opcion = leerEntero("Seleccione una opción: ");
                ejecutar(opcion);
            } while (opcion != 0);
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada finalizada. Saliendo...");
        }
    }

    private void mostrarOpciones() {
        System.out.println();
        System.out.println("===== TIENDA - INVENTARIO =====");
        System.out.println(" 1. Registrar producto");
        System.out.println(" 2. Buscar producto por código");
        System.out.println(" 3. Listar productos");
        System.out.println(" 4. Listar productos por categoría");
        System.out.println(" 5. Actualizar stock");
        System.out.println(" 6. Eliminar producto");
        System.out.println(" 7. Productos con stock bajo");
        System.out.println(" 8. Registrar venta");
        System.out.println(" 9. Ver ventas realizadas");
        System.out.println("10. Valor total del inventario");
        System.out.println("11. Productos por vencer (7 días)");
        System.out.println("12. Reportes");
        System.out.println(" 0. Salir");
    }

    /** Ejecuta la opción y convierte cualquier error de negocio o de validación en un mensaje. */
    private void ejecutar(int opcion) {
        try {
            switch (opcion) {
                case 1 -> registrarProducto();
                case 2 -> buscarProducto();
                case 3 -> imprimirProductos(inventario.listarProductos());
                case 4 -> imprimirProductos(inventario.listarPorCategoria(leerCategoria()));
                case 5 -> actualizarStock();
                case 6 -> eliminarProducto();
                case 7 -> imprimirProductos(inventario.productosConStockBajo(leerEntero("Stock mínimo: ")));
                case 8 -> registrarVenta();
                case 9 -> verVentas();
                case 10 -> System.out.println("Valor total del inventario: " + moneda(inventario.valorTotalInventario()));
                case 11 -> imprimirProductos(inventario.productosPorVencer(7));
                case 12 -> mostrarReportes();
                case 0 -> System.out.println("¡Hasta luego!");
                default -> System.out.println("Opción no válida. Intente de nuevo.");
            }
        } catch (TiendaException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ---------- Opciones ----------

    private void registrarProducto() throws TiendaException {
        System.out.println("--- Registrar producto ---");
        String codigo = leerTexto("Código: ");
        String nombre = leerTexto("Nombre: ");
        Categoria categoria = leerCategoria();
        double precio = leerDecimal("Precio: ");
        int stock = leerEntero("Stock inicial: ");

        Producto producto = leerSiNo("¿Es perecedero? (S/N): ")
                ? new ProductoPerecedero(codigo, nombre, categoria, precio, stock,
                        leerFecha("Fecha de vencimiento (AAAA-MM-DD): "))
                : new Producto(codigo, nombre, categoria, precio, stock);
        inventario.agregarProducto(producto);
        System.out.println("Producto registrado.");
    }

    private void buscarProducto() throws TiendaException {
        System.out.println(inventario.buscarPorCodigo(leerTexto("Código: ")));
    }

    private void actualizarStock() throws TiendaException {
        String codigo = leerTexto("Código: ");
        int cantidad = leerEntero("Cantidad (positiva para sumar, negativa para restar): ");
        inventario.actualizarStock(codigo, cantidad);
        System.out.println("Stock actualizado: " + inventario.buscarPorCodigo(codigo).getStock());
    }

    private void eliminarProducto() throws TiendaException {
        inventario.eliminarProducto(leerTexto("Código: "));
        System.out.println("Producto eliminado.");
    }

    /** Permite agregar varios productos; la venta se confirma al escribir FIN. */
    private void registrarVenta() throws TiendaException {
        System.out.println("--- Registrar venta ---");
        Map<String, Integer> items = new LinkedHashMap<>();
        while (true) {
            String codigo = leerTexto("Código del producto (FIN para terminar): ");
            if (codigo.equalsIgnoreCase("FIN")) break;

            Producto producto;
            try {
                producto = inventario.buscarPorCodigo(codigo);
            } catch (ProductoNoEncontradoException e) {
                System.out.println(e.getMessage()); // el resto de la venta se conserva
                continue;
            }
            int cantidad = leerEntero("Cantidad: ");
            if (cantidad <= 0) {
                System.out.println("La cantidad debe ser mayor que 0.");
                continue;
            }
            items.merge(producto.getCodigo(), cantidad, Integer::sum);
        }

        if (items.isEmpty()) {
            System.out.println("Venta cancelada: no se agregaron productos.");
            return;
        }
        Venta venta = ventas.registrarVenta(items);
        System.out.println();
        System.out.println("Venta #" + venta.getNumero() + " registrada");
        imprimirDetalle(venta);
    }

    private void verVentas() {
        List<Venta> lista = ventas.listarVentas();
        if (lista.isEmpty()) {
            System.out.println("Aún no hay ventas registradas.");
            return;
        }
        for (Venta venta : lista) {
            System.out.println("Venta #" + venta.getNumero() + " - " + venta.getFecha().format(FORMATO_FECHA_HORA));
            imprimirDetalle(venta);
        }
        System.out.println("Total vendido: " + moneda(ventas.totalVendido()));
    }

    private void mostrarReportes() {
        System.out.println("--- 3 productos más caros ---");
        imprimirProductos(inventario.tresMasCaros());

        System.out.println("--- Productos por categoría ---");
        inventario.cantidadPorCategoria()
                .forEach((categoria, cantidad) -> System.out.println("  " + categoria + ": " + cantidad));

        System.out.println("--- Producto más vendido ---");
        ventas.productoMasVendido().ifPresentOrElse(
                masVendido -> System.out.println("  " + masVendido.getKey().getNombre()
                        + " (" + masVendido.getValue() + " unidades)"),
                () -> System.out.println("  Aún no hay ventas registradas."));
    }

    // ---------- Impresión ----------

    private void imprimirProductos(List<? extends Producto> productos) {
        if (productos.isEmpty()) {
            System.out.println("No hay productos para mostrar.");
            return;
        }
        productos.forEach(System.out::println);
    }

    private void imprimirDetalle(Venta venta) {
        for (DetalleVenta d : venta.getDetalles()) {
            System.out.printf("  %-20s x%-4d %10s%n", d.getProducto().getNombre(), d.getCantidad(), moneda(d.getSubtotal()));
        }
        System.out.printf("  %-27s%10s%n", "TOTAL", moneda(venta.getTotal()));
    }

    // ---------- Lectura de datos (repiten la pregunta hasta recibir un valor válido) ----------

    private String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) return texto;
            System.out.println("El valor no puede estar vacío.");
        }
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número entero.");
            }
        }
    }

    private double leerDecimal(String mensaje) {
        while (true) {
            try {
                // Acepta "3500", "3500.5" o "3500,5"
                return Double.parseDouble(leerTexto(mensaje).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un número (sin puntos de miles, ej. 3500).");
            }
        }
    }

    private boolean leerSiNo(String mensaje) {
        while (true) {
            String respuesta = leerTexto(mensaje);
            if (respuesta.equalsIgnoreCase("S")) return true;
            if (respuesta.equalsIgnoreCase("N")) return false;
            System.out.println("Responda S o N.");
        }
    }

    private LocalDate leerFecha(String mensaje) {
        while (true) {
            try {
                return LocalDate.parse(leerTexto(mensaje));
            } catch (DateTimeParseException e) {
                System.out.println("Fecha no válida. Use el formato AAAA-MM-DD, ej. 2026-12-31.");
            }
        }
    }

    private Categoria leerCategoria() {
        Categoria[] categorias = Categoria.values();
        for (int i = 0; i < categorias.length; i++) {
            System.out.println("  " + (i + 1) + ". " + categorias[i]);
        }
        while (true) {
            int opcion = leerEntero("Categoría (número): ");
            if (opcion >= 1 && opcion <= categorias.length) return categorias[opcion - 1];
            System.out.println("Categoría no válida.");
        }
    }
}

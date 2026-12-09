package com.campuslands.tienda.service;

import com.campuslands.tienda.exception.ProductoNoEncontradoException;
import com.campuslands.tienda.exception.StockInsuficienteException;
import com.campuslands.tienda.model.DetalleVenta;
import com.campuslands.tienda.model.Producto;
import com.campuslands.tienda.model.Venta;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Registro y consulta de ventas. Usa el inventario para validar y descontar stock. */
public class VentaService {

    private final InventarioService inventario;
    // ArrayList: las ventas solo se agregan al final y se recorren en orden.
    private final List<Venta> ventas = new ArrayList<>();
    private int siguienteNumero = 1;

    public VentaService(InventarioService inventario) {
        this.inventario = inventario;
    }

    /**
     * Registra una venta a partir de código → cantidad.
     * <p>
     * Es "todo o nada": primero se valida cada producto y su stock, y solo si todo
     * está bien se descuenta. Si algo falla no se modifica ningún stock.
     *
     * @throws ProductoNoEncontradoException si algún código no existe
     * @throws StockInsuficienteException    si algún producto no alcanza
     */
    public Venta registrarVenta(Map<String, Integer> items)
            throws ProductoNoEncontradoException, StockInsuficienteException {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un producto");
        }

        // 1) Validar. Se agrupa por producto por si el mismo código llega dos veces
        //    (p. ej. "p001" y "P001"): el stock se compara contra la suma.
        Map<Producto, Integer> cantidades = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> item : items.entrySet()) {
            Integer cantidad = item.getValue();
            if (cantidad == null || cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad de " + item.getKey() + " debe ser mayor que 0");
            }
            cantidades.merge(inventario.buscarPorCodigo(item.getKey()), cantidad, Integer::sum);
        }
        for (Map.Entry<Producto, Integer> entrada : cantidades.entrySet()) {
            Producto producto = entrada.getKey();
            if (entrada.getValue() > producto.getStock()) {
                throw new StockInsuficienteException(producto.getNombre(), producto.getStock(), entrada.getValue());
            }
        }

        // 2) Todo es válido: descontar stock y guardar la venta.
        List<DetalleVenta> detalles = new ArrayList<>();
        for (Map.Entry<Producto, Integer> entrada : cantidades.entrySet()) {
            Producto producto = entrada.getKey();
            producto.setStock(producto.getStock() - entrada.getValue());
            detalles.add(new DetalleVenta(producto, entrada.getValue()));
        }
        Venta venta = new Venta(siguienteNumero++, detalles);
        ventas.add(venta);
        return venta;
    }

    public List<Venta> listarVentas() {
        return List.copyOf(ventas);
    }

    public double totalVendido() {
        double total = 0;
        for (Venta venta : ventas) {
            total += venta.getTotal();
        }
        return total;
    }

    /**
     * Reporte: producto con más unidades vendidas en todas las ventas.
     *
     * @return el producto y sus unidades vendidas, o vacío si aún no hay ventas
     */
    public Optional<Map.Entry<Producto, Integer>> productoMasVendido() {
        return ventas.stream()
                .flatMap(venta -> venta.getDetalles().stream())
                .collect(Collectors.groupingBy(DetalleVenta::getProducto,
                        Collectors.summingInt(DetalleVenta::getCantidad)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }
}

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

public class VentaService {

    private final InventarioService inventario;
    // las ventas solo se agregan al final y se recorren en orden, con un ArrayList basta
    private final List<Venta> ventas = new ArrayList<>();
    private int siguienteNumero = 1;

    public VentaService(InventarioService inventario) {
        this.inventario = inventario;
    }

    // Recibe código -> cantidad. Primero valido todo y solo al final descuento,
    // así si un producto no tiene stock no se descuenta nada de la venta.
    public Venta registrarVenta(Map<String, Integer> items)
            throws ProductoNoEncontradoException, StockInsuficienteException {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un producto");
        }

        // agrupo por producto por si llega el mismo código dos veces ("p001" y "P001"),
        // para comparar el stock contra la suma de las dos cantidades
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

        // si llegó hasta aquí todo está bien: descuento y guardo la venta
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

    // ---------- Parte 3 ----------

    // suma las unidades vendidas de cada producto en todas las ventas y toma el mayor.
    // Viene vacío si todavía no hay ventas.
    public Optional<Map.Entry<Producto, Integer>> productoMasVendido() {
        return ventas.stream()
                .flatMap(venta -> venta.getDetalles().stream())
                .collect(Collectors.groupingBy(DetalleVenta::getProducto,
                        Collectors.summingInt(DetalleVenta::getCantidad)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }
}

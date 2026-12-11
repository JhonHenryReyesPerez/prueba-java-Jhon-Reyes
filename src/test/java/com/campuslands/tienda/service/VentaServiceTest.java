package com.campuslands.tienda.service;

import com.campuslands.tienda.Main;
import com.campuslands.tienda.exception.StockInsuficienteException;
import com.campuslands.tienda.model.Producto;
import com.campuslands.tienda.model.Venta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VentaServiceTest {

    private InventarioService inventario;
    private VentaService ventas;

    @BeforeEach
    void setUp() throws Exception {
        inventario = new InventarioService();
        for (Producto p : Main.productosPrecargados()) {
            inventario.agregarProducto(p);
        }
        ventas = new VentaService(inventario);
    }

    @Test
    void registrarVenta() throws Exception {
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put("P001", 2);
        items.put("P004", 1);

        Venta venta = ventas.registrarVenta(items);

        assertEquals(9800, venta.getTotal());
        assertEquals(18, inventario.buscarPorCodigo("P001").getStock());
        assertEquals(14, inventario.buscarPorCodigo("P004").getStock());
    }

    @Test
    void venderSinStockSuficiente() throws Exception {
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put("P001", 2);
        items.put("P005", 5); // solo hay 2

        assertThrows(StockInsuficienteException.class, () -> ventas.registrarVenta(items));
        // no se debe descontar nada, ni siquiera el arroz
        assertEquals(20, inventario.buscarPorCodigo("P001").getStock());
        assertEquals(2, inventario.buscarPorCodigo("P005").getStock());
    }

    @Test
    void totalVendido() throws Exception {
        ventas.registrarVenta(Map.of("P001", 2));
        ventas.registrarVenta(Map.of("P002", 1));
        assertEquals(11200, ventas.totalVendido());
    }
}

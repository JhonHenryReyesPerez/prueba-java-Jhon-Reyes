package com.campuslands.tienda.service;

import com.campuslands.tienda.DatosIniciales;
import com.campuslands.tienda.exception.ProductoNoEncontradoException;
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
        for (Producto p : DatosIniciales.productos()) {
            inventario.agregarProducto(p);
        }
        ventas = new VentaService(inventario);
    }

    private static Map<String, Integer> items(Object... codigoCantidad) {
        Map<String, Integer> items = new LinkedHashMap<>();
        for (int i = 0; i < codigoCantidad.length; i += 2) {
            items.put((String) codigoCantidad[i], (Integer) codigoCantidad[i + 1]);
        }
        return items;
    }

    @Test
    void registrarVentaDelEjemplo() throws Exception {
        Venta venta = ventas.registrarVenta(items("P001", 2, "P004", 1));

        assertEquals(1, venta.getNumero());
        assertEquals(9_800, venta.getTotal(), 0.001);
        assertEquals(18, inventario.buscarPorCodigo("P001").getStock());
        assertEquals(14, inventario.buscarPorCodigo("P004").getStock());
    }

    @Test
    void sinStockSuficienteNoDescuentaNada() throws Exception {
        // P001 sí alcanza, P005 no: no debe tocarse ninguno de los dos
        assertThrows(StockInsuficienteException.class,
                () -> ventas.registrarVenta(items("P001", 2, "P005", 5)));

        assertEquals(20, inventario.buscarPorCodigo("P001").getStock());
        assertEquals(2, inventario.buscarPorCodigo("P005").getStock());
        assertTrue(ventas.listarVentas().isEmpty());
    }

    @Test
    void mismoCodigoRepetidoSeSumaAlValidarStock() {
        // 2 + 2 > 3 aunque cada línea por separado sí alcanzaría
        assertThrows(StockInsuficienteException.class,
                () -> ventas.registrarVenta(items("P003", 2, "p003", 2)));
    }

    @Test
    void codigoInexistenteLanzaExcepcion() {
        assertThrows(ProductoNoEncontradoException.class, () -> ventas.registrarVenta(items("X1", 1)));
    }

    @Test
    void cantidadInvalidaOVentaVacia() {
        assertThrows(IllegalArgumentException.class, () -> ventas.registrarVenta(items("P001", 0)));
        assertThrows(IllegalArgumentException.class, () -> ventas.registrarVenta(Map.of()));
    }

    @Test
    void totalVendidoYNumeracionConsecutiva() throws Exception {
        ventas.registrarVenta(items("P001", 2, "P004", 1));
        Venta segunda = ventas.registrarVenta(items("P002", 1));

        assertEquals(2, segunda.getNumero());
        assertEquals(14_000, ventas.totalVendido(), 0.001);
    }

    @Test
    void productoMasVendidoSumaTodasLasVentas() throws Exception {
        assertTrue(ventas.productoMasVendido().isEmpty());

        ventas.registrarVenta(items("P001", 2, "P004", 3));
        ventas.registrarVenta(items("P001", 2));

        var masVendido = ventas.productoMasVendido().orElseThrow();
        assertEquals("P001", masVendido.getKey().getCodigo());
        assertEquals(4, masVendido.getValue());
    }
}

package com.campuslands.tienda.service;

import com.campuslands.tienda.DatosIniciales;
import com.campuslands.tienda.exception.ProductoDuplicadoException;
import com.campuslands.tienda.exception.ProductoNoEncontradoException;
import com.campuslands.tienda.exception.StockInsuficienteException;
import com.campuslands.tienda.model.Categoria;
import com.campuslands.tienda.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class InventarioServiceTest {

    private InventarioService inventario;

    @BeforeEach
    void setUp() throws Exception {
        inventario = new InventarioService();
        for (Producto p : DatosIniciales.productos()) {
            inventario.agregarProducto(p);
        }
    }

    private static List<String> codigos(List<? extends Producto> productos) {
        return productos.stream().map(Producto::getCodigo).toList();
    }

    @Test
    void valorTotalConDatosPrecargados() {
        assertEquals(186_400, inventario.valorTotalInventario(), 0.001);
    }

    @Test
    void stockBajoConMinimoCinco() {
        assertEquals(List.of("P003", "P005"), codigos(inventario.productosConStockBajo(5)));
    }

    @Test
    void agregarCodigoDuplicadoLanzaExcepcion() {
        Producto repetido = new Producto("p001", "Otro arroz", Categoria.ALIMENTOS, 1000, 1);
        assertThrows(ProductoDuplicadoException.class, () -> inventario.agregarProducto(repetido));
    }

    @Test
    void buscarNoDistingueMayusculas() throws Exception {
        assertEquals("Arroz 500 g", inventario.buscarPorCodigo(" p001 ").getNombre());
    }

    @Test
    void buscarCodigoInexistenteLanzaExcepcion() {
        assertThrows(ProductoNoEncontradoException.class, () -> inventario.buscarPorCodigo("X999"));
    }

    @Test
    void listarPorCategoria() {
        assertEquals(List.of("P001", "P005"), codigos(inventario.listarPorCategoria(Categoria.ALIMENTOS)));
    }

    @Test
    void actualizarStockSumaYResta() throws Exception {
        inventario.actualizarStock("P003", 7);
        inventario.actualizarStock("P003", -4);
        assertEquals(6, inventario.buscarPorCodigo("P003").getStock());
    }

    @Test
    void actualizarStockNoDejaNegativo() throws Exception {
        assertThrows(StockInsuficienteException.class, () -> inventario.actualizarStock("P005", -3));
        assertEquals(2, inventario.buscarPorCodigo("P005").getStock());
    }

    @Test
    void eliminarProducto() throws Exception {
        inventario.eliminarProducto("P002");
        assertThrows(ProductoNoEncontradoException.class, () -> inventario.buscarPorCodigo("P002"));
        assertThrows(ProductoNoEncontradoException.class, () -> inventario.eliminarProducto("P002"));
    }

    @Test
    void productosPorVencerSoloIncluyePerecederos() {
        assertEquals(List.of("P005"), codigos(inventario.productosPorVencer(7)));
    }

    @Test
    void tresMasCaros() {
        assertEquals(List.of("P003", "P005", "P002"), codigos(inventario.tresMasCaros()));
    }

    @Test
    void cantidadPorCategoria() {
        assertEquals(Map.of(Categoria.ALIMENTOS, 2L, Categoria.BEBIDAS, 1L,
                Categoria.PAPELERIA, 1L, Categoria.ASEO, 1L), inventario.cantidadPorCategoria());
    }

    @Test
    void productoValidaSusDatos() {
        assertThrows(IllegalArgumentException.class, () -> new Producto(" ", "A", Categoria.ASEO, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Producto("X", "", Categoria.ASEO, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Producto("X", "A", Categoria.ASEO, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Producto("X", "A", Categoria.ASEO, 1, -1));
    }
}

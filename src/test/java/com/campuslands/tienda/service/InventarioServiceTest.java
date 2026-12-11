package com.campuslands.tienda.service;

import com.campuslands.tienda.Main;
import com.campuslands.tienda.exception.ProductoDuplicadoException;
import com.campuslands.tienda.exception.ProductoNoEncontradoException;
import com.campuslands.tienda.exception.StockInsuficienteException;
import com.campuslands.tienda.model.Categoria;
import com.campuslands.tienda.model.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventarioServiceTest {

    private InventarioService inventario;

    @BeforeEach
    void setUp() throws Exception {
        inventario = new InventarioService();
        for (Producto p : Main.productosPrecargados()) {
            inventario.agregarProducto(p);
        }
    }

    @Test
    void valorTotalDelInventario() {
        assertEquals(186400, inventario.valorTotalInventario());
    }

    @Test
    void productosConStockBajo() {
        List<Producto> bajos = inventario.productosConStockBajo(5);
        assertEquals(2, bajos.size());
        assertEquals("P003", bajos.get(0).getCodigo());
        assertEquals("P005", bajos.get(1).getCodigo());
    }

    @Test
    void agregarCodigoDuplicado() {
        Producto repetido = new Producto("P001", "Otro arroz", Categoria.ALIMENTOS, 1000, 1);
        assertThrows(ProductoDuplicadoException.class, () -> inventario.agregarProducto(repetido));
    }

    @Test
    void buscarCodigoQueNoExiste() {
        assertThrows(ProductoNoEncontradoException.class, () -> inventario.buscarPorCodigo("P999"));
    }

    @Test
    void stockNoQuedaNegativo() throws Exception {
        assertThrows(StockInsuficienteException.class, () -> inventario.actualizarStock("P005", -3));
        assertEquals(2, inventario.buscarPorCodigo("P005").getStock());
    }
}

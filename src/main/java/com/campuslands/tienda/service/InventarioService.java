package com.campuslands.tienda.service;

import com.campuslands.tienda.exception.ProductoDuplicadoException;
import com.campuslands.tienda.exception.ProductoNoEncontradoException;
import com.campuslands.tienda.exception.StockInsuficienteException;
import com.campuslands.tienda.model.Categoria;
import com.campuslands.tienda.model.Producto;
import com.campuslands.tienda.model.ProductoPerecedero;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class InventarioService {

    // Uso un LinkedHashMap con el código como clave: casi todo se busca por código,
    // no se pueden repetir claves y además mantiene el orden en que se agregan.
    private final Map<String, Producto> productos = new LinkedHashMap<>();

    public void agregarProducto(Producto p) throws ProductoDuplicadoException {
        if (p == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (productos.containsKey(p.getCodigo())) {
            throw new ProductoDuplicadoException(p.getCodigo());
        }
        productos.put(p.getCodigo(), p);
    }

    public Producto buscarPorCodigo(String codigo) throws ProductoNoEncontradoException {
        Producto producto = productos.get(Producto.normalizarCodigo(codigo));
        if (producto == null) {
            throw new ProductoNoEncontradoException(codigo);
        }
        return producto;
    }

    // devuelvo una copia para que desde afuera no puedan modificar el mapa
    public List<Producto> listarProductos() {
        return List.copyOf(productos.values());
    }

    public List<Producto> listarPorCategoria(Categoria categoria) {
        return productos.values().stream()
                .filter(p -> p.getCategoria() == categoria)
                .toList();
    }

    // cantidad positiva suma, negativa resta. Si quedaría en negativo no cambia nada.
    public void actualizarStock(String codigo, int cantidad)
            throws ProductoNoEncontradoException, StockInsuficienteException {
        Producto producto = buscarPorCodigo(codigo);
        int nuevoStock = producto.getStock() + cantidad;
        if (nuevoStock < 0) {
            throw new StockInsuficienteException(producto.getNombre(), producto.getStock(), -cantidad);
        }
        producto.setStock(nuevoStock);
    }

    public void eliminarProducto(String codigo) throws ProductoNoEncontradoException {
        if (productos.remove(Producto.normalizarCodigo(codigo)) == null) {
            throw new ProductoNoEncontradoException(codigo);
        }
    }

    public List<Producto> productosConStockBajo(int minimo) {
        return productos.values().stream()
                .filter(p -> p.getStock() < minimo)
                .toList();
    }

    public double valorTotalInventario() {
        return productos.values().stream()
                .mapToDouble(p -> p.getPrecio() * p.getStock())
                .sum();
    }

    // ---------- Parte 3 ----------

    public List<ProductoPerecedero> productosPorVencer(int dias) {
        LocalDate hoy = LocalDate.now();
        return productos.values().stream()
                .filter(p -> p instanceof ProductoPerecedero)
                .map(p -> (ProductoPerecedero) p)
                .filter(p -> p.venceEnLosProximos(dias, hoy))
                .toList();
    }

    public List<Producto> tresMasCaros() {
        return productos.values().stream()
                .sorted(Comparator.comparingDouble(Producto::getPrecio).reversed())
                .limit(3)
                .toList();
    }

    public Map<Categoria, Long> cantidadPorCategoria() {
        // con EnumMap las categorías salen en el mismo orden del enum
        return productos.values().stream()
                .collect(Collectors.groupingBy(Producto::getCategoria,
                        () -> new EnumMap<>(Categoria.class), Collectors.counting()));
    }
}

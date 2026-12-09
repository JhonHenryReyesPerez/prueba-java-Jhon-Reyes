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

/** Lógica del inventario: altas, bajas, consultas y control de stock. */
public class InventarioService {

    // LinkedHashMap con el código como clave: búsqueda directa por código,
    // imposibilidad de duplicados por clave y listado en orden de registro.
    private final Map<String, Producto> productos = new LinkedHashMap<>();

    /** @throws ProductoDuplicadoException si ya hay un producto con ese código */
    public void agregarProducto(Producto p) throws ProductoDuplicadoException {
        if (p == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (productos.containsKey(p.getCodigo())) {
            throw new ProductoDuplicadoException(p.getCodigo());
        }
        productos.put(p.getCodigo(), p);
    }

    /** Busca sin distinguir mayúsculas ("p001" encuentra "P001"). */
    public Producto buscarPorCodigo(String codigo) throws ProductoNoEncontradoException {
        Producto producto = productos.get(Producto.normalizarCodigo(codigo));
        if (producto == null) {
            throw new ProductoNoEncontradoException(codigo);
        }
        return producto;
    }

    /** @return copia de solo lectura, para que no se altere el inventario desde fuera */
    public List<Producto> listarProductos() {
        return List.copyOf(productos.values());
    }

    public List<Producto> listarPorCategoria(Categoria categoria) {
        return productos.values().stream()
                .filter(p -> p.getCategoria() == categoria)
                .toList();
    }

    /**
     * Suma la cantidad al stock (o la resta si es negativa).
     *
     * @throws StockInsuficienteException si el stock quedaría negativo; en ese caso no cambia nada
     */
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

    /** Productos cuyo stock es estrictamente menor que el mínimo. */
    public List<Producto> productosConStockBajo(int minimo) {
        return productos.values().stream()
                .filter(p -> p.getStock() < minimo)
                .toList();
    }

    /** Productos perecederos que vencen entre hoy y los próximos {@code dias} días. */
    public List<ProductoPerecedero> productosPorVencer(int dias) {
        LocalDate hoy = LocalDate.now();
        return productos.values().stream()
                .filter(p -> p instanceof ProductoPerecedero)
                .map(p -> (ProductoPerecedero) p)
                .filter(p -> p.venceEnLosProximos(dias, hoy))
                .toList();
    }

    /** Reporte: los 3 productos de mayor precio, del más caro al más barato. */
    public List<Producto> tresMasCaros() {
        return productos.values().stream()
                .sorted(Comparator.comparingDouble(Producto::getPrecio).reversed())
                .limit(3)
                .toList();
    }

    /** Reporte: cuántos productos hay en cada categoría (solo las que tienen alguno). */
    public Map<Categoria, Long> cantidadPorCategoria() {
        // EnumMap para que el reporte salga en el orden en que se declaró el enum
        return productos.values().stream()
                .collect(Collectors.groupingBy(Producto::getCategoria,
                        () -> new EnumMap<>(Categoria.class), Collectors.counting()));
    }

    /** Suma de precio × stock de todos los productos. */
    public double valorTotalInventario() {
        return productos.values().stream()
                .mapToDouble(p -> p.getPrecio() * p.getStock())
                .sum();
    }
}

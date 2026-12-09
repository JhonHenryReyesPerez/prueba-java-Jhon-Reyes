package com.campuslands.tienda;

import com.campuslands.tienda.exception.ProductoDuplicadoException;
import com.campuslands.tienda.model.Producto;
import com.campuslands.tienda.persistence.ProductoCsvRepository;
import com.campuslands.tienda.service.InventarioService;
import com.campuslands.tienda.service.VentaService;
import com.campuslands.tienda.ui.Menu;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Punto de entrada: arma los servicios, carga los productos y abre el menú.
 * Los productos se leen de productos.csv si existe (si no, se usan los precargados)
 * y se guardan en ese archivo al salir.
 */
public class Main {

    public static void main(String[] args) {
        ProductoCsvRepository repositorio = new ProductoCsvRepository(Path.of("productos.csv"));
        InventarioService inventario = new InventarioService();

        boolean puedeGuardar = cargarProductos(repositorio, inventario);
        new Menu(inventario, new VentaService(inventario)).iniciar();

        if (puedeGuardar) {
            guardarProductos(repositorio, inventario);
        } else {
            System.out.println("No se guardaron cambios para no sobrescribir " + repositorio.getArchivo()
                    + ". Revise o elimine el archivo dañado.");
        }
    }

    /**
     * @return false si el CSV existe pero está dañado: en ese caso se usan los datos
     * precargados y no se debe guardar al salir, para no perder el archivo original
     */
    private static boolean cargarProductos(ProductoCsvRepository repositorio, InventarioService inventario) {
        List<Producto> productos = DatosIniciales.productos();
        boolean archivoValido = true;

        if (repositorio.existe()) {
            try {
                productos = repositorio.cargar();
                System.out.println("Se cargaron " + productos.size() + " productos desde " + repositorio.getArchivo());
            } catch (IOException e) {
                System.out.println("No se pudo leer " + repositorio.getArchivo() + ": " + e.getMessage()
                        + ". Se usan los datos precargados.");
                archivoValido = false;
            }
        }

        for (Producto producto : productos) {
            try {
                inventario.agregarProducto(producto);
            } catch (ProductoDuplicadoException e) {
                System.out.println("Se omitió un producto: " + e.getMessage());
            }
        }
        return archivoValido;
    }

    private static void guardarProductos(ProductoCsvRepository repositorio, InventarioService inventario) {
        try {
            repositorio.guardar(inventario.listarProductos());
            System.out.println("Productos guardados en " + repositorio.getArchivo());
        } catch (IOException e) {
            System.out.println("No se pudieron guardar los productos: " + e.getMessage());
        }
    }
}

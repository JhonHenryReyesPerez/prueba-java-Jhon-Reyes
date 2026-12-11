package com.campuslands.tienda;

import com.campuslands.tienda.exception.ProductoDuplicadoException;
import com.campuslands.tienda.model.Categoria;
import com.campuslands.tienda.model.Producto;
import com.campuslands.tienda.model.ProductoPerecedero;
import com.campuslands.tienda.persistence.ProductoCsvRepository;
import com.campuslands.tienda.service.InventarioService;
import com.campuslands.tienda.service.VentaService;
import com.campuslands.tienda.ui.Menu;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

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

    // Productos que pide el enunciado (punto 2.5)
    public static List<Producto> productosPrecargados() {
        return List.of(
                new Producto("P001", "Arroz 500 g", Categoria.ALIMENTOS, 3500, 20),
                new Producto("P002", "Gaseosa 1,5 L", Categoria.BEBIDAS, 4200, 12),
                new Producto("P003", "Cuaderno 100 hojas", Categoria.PAPELERIA, 5000, 3),
                new Producto("P004", "Jabón en barra", Categoria.ASEO, 2800, 15),
                // la leche la dejé como perecedera (vence en 5 días) para probar la opción 11
                new ProductoPerecedero("P005", "Leche 1 L", Categoria.ALIMENTOS, 4500, 2,
                        LocalDate.now().plusDays(5))
        );
    }

    // Si existe productos.csv carga de ahí, si no usa los precargados.
    // Devuelve false si el archivo está dañado, para no sobrescribirlo al salir.
    private static boolean cargarProductos(ProductoCsvRepository repositorio, InventarioService inventario) {
        List<Producto> productos = productosPrecargados();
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

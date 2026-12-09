package com.campuslands.tienda;

import com.campuslands.tienda.exception.ProductoDuplicadoException;
import com.campuslands.tienda.model.Producto;
import com.campuslands.tienda.service.InventarioService;
import com.campuslands.tienda.service.VentaService;
import com.campuslands.tienda.ui.Menu;

/** Punto de entrada: arma los servicios, carga los productos y abre el menú. */
public class Main {

    public static void main(String[] args) {
        InventarioService inventario = new InventarioService();
        for (Producto producto : DatosIniciales.productos()) {
            agregar(inventario, producto);
        }
        new Menu(inventario, new VentaService(inventario)).iniciar();
    }

    private static void agregar(InventarioService inventario, Producto producto) {
        try {
            inventario.agregarProducto(producto);
        } catch (ProductoDuplicadoException e) {
            System.out.println("Se omitió un producto: " + e.getMessage());
        }
    }
}

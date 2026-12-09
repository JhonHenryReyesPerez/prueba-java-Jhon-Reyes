package com.campuslands.tienda;

import com.campuslands.tienda.model.Categoria;
import com.campuslands.tienda.model.Producto;
import com.campuslands.tienda.model.ProductoPerecedero;

import java.time.LocalDate;
import java.util.List;

/** Productos precargados que pide el enunciado (punto 2.5). */
public final class DatosIniciales {

    private DatosIniciales() {
    }

    public static List<Producto> productos() {
        return List.of(
                new Producto("P001", "Arroz 500 g", Categoria.ALIMENTOS, 3500, 20),
                new Producto("P002", "Gaseosa 1,5 L", Categoria.BEBIDAS, 4200, 12),
                new Producto("P003", "Cuaderno 100 hojas", Categoria.PAPELERIA, 5000, 3),
                new Producto("P004", "Jabón en barra", Categoria.ASEO, 2800, 15),
                // La leche es perecedera: vence en 5 días para que aparezca en "Productos por vencer"
                new ProductoPerecedero("P005", "Leche 1 L", Categoria.ALIMENTOS, 4500, 2,
                        LocalDate.now().plusDays(5))
        );
    }
}

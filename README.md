# Prueba práctica de Java - nivel básico

Aplicación de consola en Java 17, sin frameworks ni base de datos. Hice la Parte 1, la Parte 2 y todos los puntos de la Parte 3.

## Cómo compilar y ejecutar

Se necesita JDK 17 o superior. No hace falta tener Maven instalado porque el proyecto trae el wrapper (`mvnw`).

```bash
# compilar, correr las pruebas y generar el jar
./mvnw package            # en Windows: mvnw.cmd package

# Parte 1 - ejercicios de lógica
java -cp target/classes com.campuslands.ejercicios.Ejercicios

# Parte 2 y 3 - tienda
java -jar target/prueba-java-1.0.jar

# solo las pruebas
./mvnw test
```

También se puede abrir en IntelliJ como proyecto Maven y ejecutar `Ejercicios` o `Main` directamente.

## Estructura

```
src/main/java/com/campuslands/
├── ejercicios/
│   └── Ejercicios.java       Parte 1 (un método estático por ejercicio + main)
└── tienda/                   Parte 2 y 3
    ├── Main.java             arranque y datos precargados
    ├── model/                Producto, Categoria, DetalleVenta, Venta, ProductoPerecedero
    ├── service/              InventarioService, VentaService
    ├── exception/            ProductoNoEncontradoException, ProductoDuplicadoException,
    │                         StockInsuficienteException (y TiendaException como base)
    ├── ui/                   Menu
    ├── persistence/          ProductoCsvRepository (Parte 3, archivo CSV)
    └── util/                 Formato (precios como $ 3.500)
```

Seguí la estructura sugerida. Solo agregué `persistence` para lo del archivo CSV y `util` para el formato de moneda, porque lo usan tanto el modelo como el menú.

## Qué hice

**Parte 1**
- 1.1 Estadísticas de un arreglo, sin streams ni `Arrays.sort`.
- 1.2 Palíndromo.
- 1.3 Contador de palabras.
- 1.4 Eliminar duplicados.
- 1.5 Validar contraseña. Si falla, muestra todas las reglas que no cumple.

**Parte 2**
- Modelo con validaciones. Si algo está mal se lanza `IllegalArgumentException`.
- Las tres excepciones propias.
- `InventarioService` y `VentaService` con todos los métodos que pide el enunciado.
- Menú con `Scanner` que no se cierra por errores. Si se escriben letras donde van números, se elige una opción que no existe o un código que no está, muestra un mensaje y vuelve a pedir el dato.
- Datos precargados. Con ellos el valor del inventario da **$ 186.400** y el stock bajo con mínimo 5 muestra **P003 y P005**.

**Parte 3**
- Reportes con Streams (opción 12): los 3 productos más caros, cuántos productos hay por categoría con `groupingBy` y el producto más vendido.
- Archivo CSV: los productos se cargan de `productos.csv` al iniciar y se guardan al salir.
- Herencia: `ProductoPerecedero` extiende de `Producto`. La opción 11 lista los que vencen en los próximos 7 días.
- Pruebas con JUnit 5 para `InventarioService`, `VentaService`, los ejercicios, el CSV y los perecederos (33 en total).
- Maven para compilar y ejecutar.

Algunas aclaraciones:
- La leche (P005) la dejé como producto perecedero que vence 5 días después de abrir el programa, para que la opción 11 muestre algo. El precio y el stock son los del enunciado, así que los totales no cambian.
- Cuando ya existe `productos.csv`, se cargan los productos de ahí y no los precargados. Para volver a los datos iniciales basta con borrar el archivo.
- Las ventas no se guardan en el archivo, solo los productos.

## Colecciones que usé

- **`LinkedHashMap<String, Producto>` en el inventario**, con el código como clave. Casi todas las operaciones (buscar, actualizar stock, eliminar y revisar duplicados) son por código, y con un mapa no tengo que recorrer toda la lista. Elegí `LinkedHashMap` y no `HashMap` para que al listar salgan en el orden en que se registraron.
- **`ArrayList<Venta>` para las ventas.** Solo se agregan al final y se recorren en orden; nunca se buscan por clave.
- **`LinkedHashMap<Producto, Integer>` al registrar una venta**, para agrupar las cantidades por producto. Así, si alguien ingresa el mismo código dos veces, el stock se valida contra la suma.
- **`List.copyOf`** al devolver listas desde los servicios, para que desde afuera no se pueda modificar el inventario.
- **`EnumMap`** en el reporte por categoría, para que salgan en el orden del enum.
- **En la Parte 1**, `LinkedHashMap` en el contador de palabras y `LinkedHashSet` para quitar duplicados, porque los dos mantienen el orden en que aparecen los datos.

## Algunas decisiones

- Las excepciones propias heredan de una clase base `TiendaException`, que es checked. Así el compilador obliga a manejarlas y en el menú las atrapo todas en un solo `catch`.
- En `registrarVenta` primero valido todos los productos y después descuento el stock. Si uno falla no se descuenta nada.
- `DetalleVenta` guarda el precio del momento de la venta, por si después cambia el precio del producto.
- Los códigos no distinguen mayúsculas: `p001` y `P001` son el mismo producto.
- Si `productos.csv` está dañado, el programa arranca con los datos precargados y al salir no lo sobrescribe, para no perder la información.

## Cómo lo probé

- Con las pruebas de JUnit (`./mvnw test`): código duplicado, producto que no existe, stock que no queda negativo, valor total del inventario, la venta del ejemplo ($ 9.800), venta sin stock suficiente que no descuenta nada, guardar y cargar el CSV, etc.
- A mano en el menú, escribiendo letras en vez de números, opciones que no existen, códigos inexistentes y haciendo la venta del ejemplo del enunciado.

## Dificultades

- Lograr que, si un producto de la venta no tiene stock, no se descuente nada de los demás. Lo resolví separando la validación del descuento.
- El caso en que se ingresa el mismo producto dos veces en una venta: cada línea por separado pasaba la validación, pero la suma no alcanzaba.
- En el CSV, los nombres con coma ("Gaseosa 1,5 L") dañaban las columnas, por eso usé `;`. También tuve que cuidar que un archivo dañado no se sobrescribiera al salir.
- Mostrar una `List<ProductoPerecedero>` con el mismo método que una `List<Producto>`. Lo solucioné con `List<? extends Producto>`.
- El formato de los precios en pesos (`$ 3.500`). Lo hice con `DecimalFormat`.

# Prueba práctica de Java (nivel básico)

Aplicación de consola en Java 17, sin frameworks ni base de datos. Incluye los ejercicios de lógica (Parte 1), el inventario de una tienda (Parte 2) y todos los puntos opcionales (Parte 3).

## Cómo compilar y ejecutar

Requisitos: JDK 17 o superior. No hace falta instalar Maven porque el proyecto trae el wrapper (`mvnw`).

```bash
# Compilar, ejecutar las pruebas y generar el .jar
./mvnw package          # En Windows: mvnw.cmd package

# Ejecutar la tienda (Parte 2 y 3)
java -jar target/prueba-java-1.0.jar

# Ejecutar los ejercicios de lógica (Parte 1)
java -cp target/classes com.campuslands.ejercicios.Ejercicios

# Solo las pruebas
./mvnw test
```

También se puede abrir en IntelliJ como proyecto Maven y ejecutar `Main` o `Ejercicios`.

## Estructura

```
src/main/java/com/campuslands/
├── ejercicios/Ejercicios.java          Parte 1
└── tienda/
    ├── Main.java                       Arranque: carga datos, abre el menú, guarda al salir
    ├── DatosIniciales.java             Productos precargados (2.5)
    ├── model/                          Categoria, Producto, ProductoPerecedero, DetalleVenta, Venta
    ├── service/                        InventarioService, VentaService
    ├── exception/                      TiendaException (base) y las 3 excepciones propias
    ├── persistence/                    ProductoCsvRepository
    ├── ui/Menu.java                    Lectura de datos y opciones
    └── util/Formato.java               Formato de moneda ($ 3.500)
src/test/java/...                       Pruebas JUnit 5
```

## Qué se completó

| Parte | Punto | Estado |
|---|---|---|
| 1 | 1.1 a 1.5 (estadísticas sin streams ni `Arrays.sort`, palíndromo, contador de palabras, eliminar duplicados, validar contraseña) | ✅ |
| 2 | 2.1 Modelo con validaciones (`IllegalArgumentException`) | ✅ |
| 2 | 2.2 Excepciones propias en el paquete `exception` | ✅ |
| 2 | 2.3 `InventarioService` y `VentaService` (la venta es "todo o nada") | ✅ |
| 2 | 2.4 Menú con `Scanner` que no se cae por errores de entrada; venta de varios productos con `FIN` | ✅ |
| 2 | 2.5 Datos precargados (inventario de $ 186.400; stock bajo con mínimo 5: P003 y P005) | ✅ |
| 3 | Reportes con Streams: 3 más caros, cantidad por categoría (`groupingBy`), más vendido (opción 12) | ✅ |
| 3 | Archivo CSV: se carga al iniciar y se guarda al salir (`productos.csv`) | ✅ |
| 3 | Herencia: `ProductoPerecedero` y opción 11 con los que vencen en los próximos 7 días | ✅ |
| 3 | Pruebas unitarias con JUnit 5 (33 pruebas) | ✅ |
| 3 | Maven para compilar y ejecutar | ✅ |

Notas:
- En los datos precargados, la leche (P005) es un `ProductoPerecedero` que vence 5 días después de abrir el programa, para que la opción 11 muestre algo. Sus valores de precio y stock son los del enunciado, así que los totales para comprobar no cambian.
- Si existe `productos.csv`, los productos se leen de ese archivo y no de los precargados. Para volver a los datos del enunciado basta con borrar el archivo.
- Las ventas no se guardan en el archivo; solo los productos, como pide el enunciado.

## Colecciones usadas y por qué

- **`LinkedHashMap<String, Producto>` en `InventarioService`**, con el código como clave. La mayoría de las operaciones (buscar, actualizar stock, eliminar y validar duplicados) son por código, y un mapa las resuelve de forma directa sin recorrer la lista. Se eligió la versión *Linked* para que el listado salga en el orden de registro y no en un orden aleatorio como con `HashMap`.
- **`ArrayList<Venta>` en `VentaService`.** Las ventas solo se agregan al final y se recorren en orden, y nunca se buscan por clave.
- **`LinkedHashMap<Producto, Integer>` al registrar una venta**, para agrupar las cantidades por producto. Si el mismo código se ingresa dos veces (por ejemplo `P003` y `p003`), el stock se valida contra la suma y no contra cada línea por separado.
- **`List.copyOf(...)`** al devolver listas desde los servicios. Así nadie puede modificar el inventario o las ventas desde fuera (encapsulamiento).
- **`EnumMap`** en el reporte por categoría, para que salga en el orden del enum.
- **En la Parte 1:** `LinkedHashMap` en el contador de palabras y `LinkedHashSet` para eliminar duplicados. Ambos conservan el orden de aparición, que es lo que muestran los ejemplos.

## Decisiones de diseño

- **Excepciones verificadas (checked).** Las tres excepciones propias heredan de `TiendaException extends Exception`, de modo que el compilador obliga a manejarlas. El menú las atrapa en un solo punto (`Menu.ejecutar`) y muestra el mensaje.
- **Venta "todo o nada".** `registrarVenta` primero valida todos los productos y su stock y solo después descuenta. Si falla algo, no se modifica ningún stock.
- **`DetalleVenta` guarda el precio unitario** del momento de la venta, para que un cambio de precio posterior no altere ventas ya registradas.
- **Código sin distinguir mayúsculas.** `p001` y `P001` son el mismo producto, porque el código se normaliza al crearlo y al buscarlo.
- **Lectura robusta.** Los métodos `leerEntero`, `leerDecimal`, etc. del menú repiten la pregunta si el dato no es válido. Si se cierra la entrada estándar, el programa termina de forma ordenada y guarda.
- **CSV seguro.** Se usa `;` como separador porque hay nombres con coma ("Gaseosa 1,5 L"). Si el archivo existe pero está dañado, se usan los datos precargados y **no se sobrescribe** al salir, para no perder el archivo original.

## Cómo se probó

- Pruebas JUnit 5 (`./mvnw test`). Cubren los ejercicios de la Parte 1; el código duplicado, el producto inexistente, el stock que nunca queda negativo, el valor total ($ 186.400) y el stock bajo en `InventarioService`; la venta del ejemplo ($ 9.800), la venta sin stock que no descuenta nada, la numeración consecutiva y el producto más vendido en `VentaService`; y además el CSV (guardar/cargar y archivo dañado) y el vencimiento de perecederos.
- Pruebas manuales del menú: letras donde van números, opciones inexistentes, códigos que no existen y la venta del ejemplo del enunciado.

## Dificultades encontradas

- **Garantizar que una venta fallida no descuente stock.** Se resolvió separando la validación del descuento en dos recorridos.
- **El mismo producto ingresado dos veces en una venta**, con distinta mayúscula o no, podía pasar la validación de stock por separado. Se agrupan las cantidades por producto antes de validar.
- **El formato del CSV.** Los nombres pueden llevar coma, por eso se usa `;`. Además, un archivo dañado no debe sobrescribirse al salir.
- **Mostrar una `List<ProductoPerecedero>` con el mismo método que una `List<Producto>`.** Se resolvió con el comodín `List<? extends Producto>`.
- **El formato de moneda colombiano** (`$ 3.500`, con punto de miles). Se usó `DecimalFormat` con símbolos personalizados.

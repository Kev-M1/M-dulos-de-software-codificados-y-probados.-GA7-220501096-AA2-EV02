# Plan y resultados de pruebas

Evidencia GA7-220501096-AA2-EV02 · Módulo web de gestión de productos

## 1. Entorno de las pruebas

| Elemento | Versión |
|---|---|
| Servidor de aplicaciones | Apache Tomcat 10.1 (Jakarta EE 10) |
| Java | OpenJDK 21 (compilado para Java 17) |
| Base de datos | MariaDB 10.11 con el script `database/tienda_deportiva_script_completo.sql` (compatible con MySQL 8) |
| Navegador | Chromium (pruebas de interfaz) |
| Fecha | 8 de diciembre de 2026 |

Antes de cada serie de pruebas la base de datos se recreó con el script, de modo que parte siempre de los
8 productos de ejemplo.

## 2. Tipos de prueba

1. **Pruebas funcionales por HTTP** (58 comprobaciones automatizadas): envían solicitudes GET y POST al
   servlet con sesión y cookies, y verifican el código de respuesta, el contenido de la página y el estado real
   de la base de datos.
2. **Pruebas de interfaz con navegador** (18 pasos): un navegador real hace clic en los botones, llena y envía
   los formularios, y se comprueba lo que ve el usuario.
3. **Revisión visual** de las pantallas en computador y en celular.

## 3. Casos de prueba

| ID | Función | Método | Entrada | Resultado esperado | Resultado |
|---|---|---|---|---|---|
| PT-01 | Listar | GET | `/productos` | Tabla con los 8 productos, tildes correctas, precios como `$ 329.900`, stock bajo en rojo | Aprobada |
| PT-02 | Buscar | GET | `?q=adidas` | 2 productos (Guayos Predator, Botella Térmica) | Aprobada |
| PT-03 | Buscar sin resultados | GET | `?q=zzzz` | Mensaje "No se encontraron productos" | Aprobada |
| PT-04 | Buscar con código malicioso | GET | `?q=<script>alert(1)</script>` | El texto se muestra escapado; no se ejecuta | Aprobada |
| PT-05 | Formulario nuevo | GET | `?accion=nuevo` | Formulario POST con 4 categorías y "activo" marcado | Aprobada |
| PT-06 | Registrar válido | POST | Producto con tildes, ñ, precio 59900.50 | 302 a `/productos`, mensaje con el ID 9, datos exactos en la BD | Aprobada |
| PT-07 | Registrar con HTML | POST | Nombre `Camiseta Ñandú <b>XSS</b>` | Se guarda literal y se muestra escapado | Aprobada |
| PT-08 | Validar varios errores | POST | Nombre y marca vacíos, precio 0, stock −3 | Los 4 errores se listan juntos; el formulario conserva los datos; nada se inserta | Aprobada |
| PT-09 | Validar formato de precio | POST | Precio `89.900` (punto de miles) | "El precio no es válido…" | Aprobada |
| PT-10 | Validar categoría | POST | Categoría 99 | "La categoría 99 no existe." | Aprobada |
| PT-11 | Validar ID manipulado | POST | `idProducto=abc` | "El identificador del producto no es válido." | Aprobada |
| PT-12 | Editar (cargar) | GET | `?accion=editar&id=1` | Formulario con los datos de Tenis Running Pegasus | Aprobada |
| PT-13 | Actualizar | POST | Cambia nombre, marca, precio, stock y categoría | 302, mensaje "actualizado", cambios en la BD | Aprobada |
| PT-14 | Actualizar inexistente | POST | `idProducto=999` | Aviso "el producto ya no existe" | Aprobada |
| PT-15 | Activar / desactivar | POST | `accion=cambiarEstado&id=9` (dos veces) | Alterna `activo` en la BD y la etiqueta en pantalla | Aprobada |
| PT-16 | Detalle | GET | `?accion=detalle&id=2` | Datos de Guayos Fútbol Predator | Aprobada |
| PT-17 | Detalle inexistente | GET | `id=999` | Error 404 con página amigable | Aprobada |
| PT-18 | ID inválido | GET | `id=abc` o sin `id` | Error 400 | Aprobada |
| PT-19 | Acción desconocida | GET / POST | `accion=hackear` | Error 400 | Aprobada |
| PT-20 | Eliminar con confirmación | GET + POST | `confirmarEliminar` y luego `eliminar` | Muestra confirmación; al aceptar elimina y avisa | Aprobada |
| PT-21 | Eliminar con pedidos | POST | `accion=eliminar&id=1` | Aviso "ya aparece en pedidos"; el producto sigue en la BD | Aprobada |
| PT-22 | Eliminar por GET | GET | `?accion=eliminar&id=3` | Error 400; no se borra nada | Aprobada |
| PT-23 | Eliminar inexistente | POST | ID ya eliminado | Aviso "el producto ya no existe" | Aprobada |
| PT-24 | Protección de JSP | GET | `/WEB-INF/vistas/productos/lista.jsp` | 404: no accesible directamente | Aprobada |
| PT-25 | URL inexistente | GET | `/nada` | 404 con página amigable de SportZone | Aprobada |
| PT-26 | Post/Redirect/Get | Navegador | Recargar la página tras registrar | No se duplica el producto ni reaparece el mensaje | Aprobada |
| PT-27 | Mensaje flash | HTTP | Segunda consulta del listado | El mensaje aparece una sola vez | Aprobada |
| PT-28 | Validación del navegador | Navegador | Enviar el formulario vacío | El navegador lo bloquea (campos obligatorios) | Aprobada |
| PT-29 | Vista móvil | Navegador | Pantalla de 390 px | Productos como tarjetas con todas las acciones visibles | Aprobada |
| PT-30 | Errores de consola | Navegador | Recorrido completo | Sin errores de JavaScript | Aprobada |

## 4. Hallazgos durante las pruebas y correcciones

| Hallazgo | Causa | Corrección |
|---|---|---|
| `No suitable driver found` al abrir el listado en Tomcat | `DriverManager` no detecta el driver ubicado en `WEB-INF/lib` dentro de un servidor de aplicaciones | `ConexionBd` carga el driver de forma explícita (`db.driver` en `db.properties`) |
| El formulario mostraba solo el primer error de validación | El servicio se detenía en el primer problema | Se agregó `obtenerErrores()`, que devuelve todos los errores a la vez |
| Mensajes con error de concordancia ("La marca es obligatorio") | Texto armado con el artículo del campo | Mensajes neutros: "Campo obligatorio: marca." |
| El botón "Nuevo producto" se partía en dos líneas y la tabla obligaba a deslizar en el celular | Estilos solo pensados para pantallas anchas | Diseño responsive: tarjetas en pantallas pequeñas |

## 5. Capturas

| | |
|---|---|
| ![Listado](capturas/01-listado-de-productos.png) | ![Formulario](capturas/02-formulario-nuevo-producto.png) |
| Listado de productos | Formulario de nuevo producto |
| ![Éxito](capturas/03-registro-exitoso.png) | ![Errores](capturas/04-errores-de-validacion.png) |
| Registro exitoso con mensaje | Errores de validación |
| ![Confirmar](capturas/05-confirmar-eliminacion.png) | ![Con pedidos](capturas/06-eliminar-producto-con-pedidos.png) |
| Confirmación antes de eliminar | Producto con pedidos: no se elimina |

![Vista móvil](capturas/07-vista-movil.png)

## 6. Cómo repetir las pruebas manualmente

1. Cargue el script SQL, configure `db.properties` y despliegue el WAR en Tomcat 10.1.
2. Abra `http://localhost:8080/sportzone-web/` y recorra los casos PT-01 a PT-30 en el orden de la tabla.
3. Para PT-08 a PT-11 y PT-19 (datos que el navegador normalmente bloquea), quite los atributos `required`, `min` y
   `step` con las herramientas de desarrollo del navegador (F12) o envíe la solicitud con una herramienta como
   Postman o `curl`.

# Artefactos del módulo web de gestión de productos

Evidencia GA7-220501096-AA2-EV02 · SportZone

Artefactos del ciclo de vida del software que sirvieron de base para codificar el módulo web.

## 1. Requerimientos

| Código | Tipo | Requerimiento |
|---|---|---|
| RF-09 | Funcional | El administrador puede registrar, consultar, actualizar y eliminar productos del catálogo desde el navegador |
| RF-10 | Funcional | El administrador puede activar o desactivar un producto sin eliminarlo |
| RNF-01 | Usabilidad | La interfaz se adapta a pantallas de computador y de celular |
| RNF-02 | Seguridad | Los datos escritos por el usuario no se interpretan como código (sin inyección SQL ni XSS) |
| RNF-03 | Fiabilidad | Las operaciones que modifican datos usan POST y no se repiten al recargar la página |

> RF-09 y RF-10 son nuevos respecto al documento de mockups (AA3-EV02), que solo contemplaba la vista del
> cliente. Conviene agregarlos a la lista de requerimientos del proyecto.

## 2. Historias de usuario

| ID | Historia | Criterios de aceptación |
|---|---|---|
| HU-01 | Como **administrador**, quiero ver la lista de productos, para conocer el estado del inventario. | Se muestran ID, nombre, marca, categoría, precio, stock y estado. El stock menor a 20 se resalta. |
| HU-02 | Como **administrador**, quiero buscar productos por nombre o marca, para encontrarlos rápido. | La búsqueda no distingue mayúsculas, acepta partes del texto y conserva el texto escrito. |
| HU-03 | Como **administrador**, quiero ver el detalle de un producto, para consultar todos sus datos. | Si el producto no existe se muestra una página de error clara (404). |
| HU-04 | Como **administrador**, quiero registrar un producto en un formulario, para ampliar el catálogo. | Se validan los datos en el navegador y en el servidor. Si hay errores, se listan todos juntos y el formulario conserva lo escrito. Al guardar se muestra el ID asignado. |
| HU-05 | Como **administrador**, quiero editar un producto, para corregir precios, stock o descripciones. | El formulario aparece con los datos actuales. Las mismas validaciones aplican. |
| HU-06 | Como **administrador**, quiero eliminar un producto con confirmación previa, para evitar borrados accidentales. | Se pide confirmación. Si el producto está en pedidos no se elimina y se sugiere desactivarlo. |
| HU-07 | Como **administrador**, quiero activar o desactivar un producto, para ocultarlo sin perder su historial. | Un clic cambia el estado; el producto inactivo se distingue visualmente en la lista. |
| HU-08 | Como **administrador**, quiero usar el sistema desde el celular, para gestionar el catálogo fuera del computador. | En pantallas pequeñas cada producto se muestra como tarjeta con sus acciones. |

## 3. Casos de uso

Actor principal: **Administrador**.

```mermaid
flowchart LR
    A([Administrador]) --> CU1[CU-01 Listar productos]
    A --> CU2[CU-02 Buscar por nombre o marca]
    A --> CU3[CU-03 Ver detalle]
    A --> CU4[CU-04 Registrar producto]
    A --> CU5[CU-05 Editar producto]
    A --> CU6[CU-06 Eliminar producto]
    A --> CU7[CU-07 Activar o desactivar]
    CU4 -. incluye .-> V[Validar datos]
    CU5 -. incluye .-> V
    CU6 -. incluye .-> C[Confirmar eliminación]
```

| Caso de uso | Historia | Flujo principal | Flujos alternos |
|---|---|---|---|
| CU-01 Listar | HU-01 | Abre `/productos`; el sistema consulta la BD y muestra la tabla | Sin productos: mensaje informativo |
| CU-02 Buscar | HU-02 | Escribe texto y pulsa Buscar (GET `?q=`); el sistema muestra coincidencias | Sin coincidencias: mensaje. Pulsa Limpiar: vuelve al listado |
| CU-03 Ver detalle | HU-03 | Pulsa Ver; el sistema muestra todos los datos | ID inexistente: error 404. ID inválido: error 400 |
| CU-04 Registrar | HU-04 | Pulsa "Nuevo producto", llena el formulario y lo envía (POST); el sistema valida, inserta, redirige y muestra el ID | Datos inválidos: se muestran todos los errores y se conserva lo escrito |
| CU-05 Editar | HU-05 | Pulsa Editar, modifica y guarda (POST); el sistema valida, actualiza y redirige | El producto ya no existe: aviso. Datos inválidos: errores |
| CU-06 Eliminar | HU-06 | Pulsa Eliminar, revisa la confirmación y acepta (POST); el sistema elimina y redirige | Cancela: no se elimina. Producto con pedidos: se impide y se sugiere desactivar |
| CU-07 Activar/desactivar | HU-07 | Pulsa Activar o Desactivar (POST); el sistema cambia el estado y redirige | Producto inexistente: error 404 |

## 4. Mapa de navegación

```mermaid
flowchart TD
    I["index.jsp"] -->|jsp:forward| L["Listado<br/>GET /productos"]
    L -->|Buscar GET q| L
    L -->|Nuevo producto| F["Formulario<br/>GET accion=nuevo"]
    L -->|Editar| FE["Formulario precargado<br/>GET accion=editar"]
    L -->|Ver| D["Detalle<br/>GET accion=detalle"]
    L -->|Eliminar| CE["Confirmación<br/>GET accion=confirmarEliminar"]
    L -->|Activar/Desactivar| P3["POST cambiarEstado"]
    F -->|Registrar| P1["POST guardar"]
    FE -->|Guardar cambios| P1
    CE -->|Sí, eliminar| P2["POST eliminar"]
    P1 -->|éxito: 302| L
    P1 -->|errores| F
    P2 -->|302| L
    P3 -->|302| L
    D --> FE
```

## 5. Diagrama de clases

```mermaid
classDiagram
    direction LR

    class HttpServlet {
        <<abstract>>
    }
    class Filter {
        <<interface>>
    }
    class ProductoServlet {
        -ProductoServicio productoServicio
        +init() void
        #doGet(request, response) void
        #doPost(request, response) void
    }
    class FiltroCodificacion {
        +doFilter(request, response, chain) void
    }
    class ProductoServicio {
        +registrar(Producto) int
        +consultarPorId(int) Optional~Producto~
        +listar() List~Producto~
        +buscar(String) List~Producto~
        +actualizar(Producto) boolean
        +eliminar(int) boolean
        +listarCategorias() List~Categoria~
        +obtenerErrores(Producto) List~String~
    }
    class ProductoDao {
        <<interface>>
    }
    class CategoriaDao {
        <<interface>>
    }
    class ProductoDaoJdbc
    class CategoriaDaoJdbc
    class ConexionBd {
        +obtenerConexion()$ Connection
    }
    class AccesoDatosException {
        +esViolacionIntegridad() boolean
    }
    class Producto
    class Categoria

    ProductoServlet --|> HttpServlet
    FiltroCodificacion ..|> Filter
    ProductoServlet --> ProductoServicio
    ProductoServicio --> ProductoDao
    ProductoServicio --> CategoriaDao
    ProductoDaoJdbc ..|> ProductoDao
    CategoriaDaoJdbc ..|> CategoriaDao
    ProductoDaoJdbc ..> ConexionBd
    CategoriaDaoJdbc ..> ConexionBd
    ProductoDaoJdbc ..> AccesoDatosException
    ProductoServlet ..> AccesoDatosException
    Producto "*" --> "1" Categoria : pertenece a
```

Los atributos de `Producto` y `Categoria` son los mismos de la evidencia GA7-AA2-EV01 (columnas de las tablas
`productos` y `categorias`).

## 6. Diagrama de secuencia: registrar un producto

```mermaid
sequenceDiagram
    actor A as Administrador
    participant N as Navegador
    participant F as FiltroCodificacion
    participant S as ProductoServlet
    participant V as ProductoServicio
    participant D as ProductoDaoJdbc
    participant B as MySQL

    A->>N: Llena el formulario y pulsa "Registrar producto"
    N->>F: POST /productos (accion=guardar)
    F->>S: doPost() con UTF-8
    S->>S: construirProducto() lee y convierte los campos
    S->>V: obtenerErrores(producto)
    V-->>S: lista vacía
    S->>V: registrar(producto)
    V->>D: insertar(producto)
    D->>B: INSERT INTO productos ...
    B-->>D: ID generado
    D-->>V: ID
    V-->>S: ID
    S-->>N: 302 Redirect a /productos (mensaje guardado en la sesión)
    N->>S: GET /productos
    S-->>N: lista.jsp con el mensaje de éxito
```

## 7. Modelo de datos

El módulo usa las tablas `productos` y `categorias` del diagrama entidad-relación de la evidencia AA2-EV02
(`docs/diagrama_er_tienda_deportiva.png`). La correspondencia columna ↔ atributo ↔ validación está en la
documentación de la evidencia GA7-AA2-EV01.

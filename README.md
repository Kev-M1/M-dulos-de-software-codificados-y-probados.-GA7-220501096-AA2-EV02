# SportZone – Módulo web de gestión de productos (Servlets + JSP)

**Evidencia GA7-220501096-AA2-EV02 – Módulos de software codificados y probados**
Aprendiz: Kevin Moncada Alvarez · Ficha 3336197 · Tecnología en Análisis y Desarrollo de Software · SENA

Versión **web** del módulo de productos de SportZone. El administrador gestiona el catálogo
(**C**rear, **C**onsultar, **A**ctualizar y **E**liminar) desde el navegador, mediante formularios HTML
procesados por un **servlet** (métodos **GET** y **POST**) y páginas **JSP**, con acceso a la base de datos
MySQL `tienda_deportiva` por **JDBC**.

![Listado de productos](docs/capturas/01-listado-de-productos.png)

## Contexto dentro del proyecto

Este módulo continúa el trabajo de las evidencias anteriores y reutiliza sus capas de acceso a datos:

| Artefacto / evidencia previa | Cómo se usa aquí |
|---|---|
| Modelo entidad-relación y script SQL (AA2-EV02 / EV03 de GA6) | Tablas `productos` y `categorias`; el código y las validaciones respetan sus tipos y restricciones |
| Módulo JDBC de consola (GA7-AA2-EV01) | Se reutilizan sin cambios `modelo`, `dao`, `config` y `excepcion`; el servicio se amplió con `obtenerErrores` para mostrar todos los errores de un formulario a la vez |
| Mockups navegables (AA3-EV02) | Identidad visual (colores esmeralda y tipografía) y datos del producto que se muestran |
| Historias de usuario, casos de uso, diagramas | En [`docs/artefactos_modulo_web.md`](docs/artefactos_modulo_web.md) |
| Plan y resultados de pruebas | En [`docs/plan_de_pruebas.md`](docs/plan_de_pruebas.md) |

## Tecnologías

- Java 17 · Maven (empaquetado WAR)
- **Jakarta EE 10**: Servlet 6.0, JSP 3.1, JSTL 3.0 — requiere **Apache Tomcat 10.1** (no funciona en Tomcat 9)
- JDBC con MySQL Connector/J 8.4.0 · MySQL 8.0

## Arquitectura (patrón MVC)

```
com.sportzone
├── controlador/ProductoServlet   Controlador: recibe GET y POST, llama al servicio, elige la vista
├── filtro/FiltroCodificacion     Filtro: fuerza UTF-8 en solicitudes y respuestas
├── servicio/ProductoServicio     Reglas de negocio y validaciones
├── dao/                          ProductoDao, CategoriaDao y sus implementaciones JDBC
├── modelo/                       Producto, Categoria
├── config/ConexionBd             Conexión JDBC (lee db.properties)
└── excepcion/AccesoDatosException

src/main/webapp
├── index.jsp                     Inicio (reenvía a /productos)
├── css/estilos.css               Estilos
└── WEB-INF
    ├── web.xml                   Configuración: bienvenida, sesión, páginas de error, locale es_CO
    └── vistas
        ├── comunes/encabezado.jsp, pie.jspf
        ├── productos/lista.jsp, formulario.jsp, detalle.jsp, confirmar-eliminacion.jsp
        └── error.jsp
```

Las páginas JSP están dentro de `WEB-INF`, por lo que **no se pueden abrir directamente** desde el
navegador: siempre se llega a ellas a través del servlet.

## Formularios y métodos HTTP

Regla aplicada: **GET para consultar, POST para modificar datos.**

| Método | URL | Qué hace | Resultado |
|---|---|---|---|
| GET | `/productos` | Lista todos los productos | `lista.jsp` |
| GET | `/productos?q=texto` | Busca por nombre o marca (formulario de búsqueda) | `lista.jsp` |
| GET | `/productos?accion=nuevo` | Muestra el formulario vacío | `formulario.jsp` |
| GET | `/productos?accion=editar&id=N` | Muestra el formulario con los datos actuales | `formulario.jsp` (404 si no existe) |
| GET | `/productos?accion=detalle&id=N` | Muestra el detalle de un producto | `detalle.jsp` (404 si no existe) |
| GET | `/productos?accion=confirmarEliminar&id=N` | Pide confirmación antes de eliminar | `confirmar-eliminacion.jsp` |
| **POST** | `/productos` con `accion=guardar` | **Inserta** (sin `idProducto`) o **actualiza** (con `idProducto`) | Redirige a `/productos` o vuelve al formulario con errores |
| **POST** | `/productos` con `accion=cambiarEstado` | Activa o desactiva el producto | Redirige a `/productos` |
| **POST** | `/productos` con `accion=eliminar` | **Elimina** el producto | Redirige a `/productos` |

Detalles de diseño:

- **Post/Redirect/Get:** tras un POST exitoso el servidor redirige; si el usuario recarga la página, el
  navegador no vuelve a enviar el formulario ni duplica el registro.
- **Mensajes flash:** el resultado ("Producto registrado…") se guarda en la sesión, sobrevive a la
  redirección y se muestra una sola vez.
- **Eliminar nunca se hace por GET:** un enlace puede ser visitado por error o por un rastreador; por
  eso la eliminación exige una pantalla de confirmación y un formulario POST.
- Si un producto ya aparece en pedidos, la base de datos impide eliminarlo; el sistema lo detecta y
  sugiere **desactivarlo** (que lo oculta del catálogo sin perder el historial de ventas).

## Elementos JSP utilizados

| Elemento | Sintaxis | Dónde se usa |
|---|---|---|
| Directiva `page` | `<%@ page contentType=… pageEncoding=… %>` | Todas las JSP (`isErrorPage="true"` en `error.jsp`) |
| Directiva `taglib` | `<%@ taglib prefix="c" uri="jakarta.tags.core" %>` | `encabezado`, `lista`, `formulario`, `detalle`, `confirmar-eliminacion`, `error` |
| Directiva `include` (estática) | `<%@ include file="…/pie.jspf" %>` | Todas las vistas (pie de página) |
| Acción `jsp:include` + `jsp:param` | `<jsp:include page="…encabezado.jsp"><jsp:param …/></jsp:include>` | Todas las vistas (encabezado con título) |
| Acción `jsp:forward` | `<jsp:forward page="/productos" />` | `index.jsp` |
| Declaración | `<%! … %>` | `pie.jspf` (constante `NOMBRE_TIENDA`) |
| Scriptlet | `<% … %>` | `pie.jspf` (cálculo del año actual) |
| Expresión | `<%= … %>` | `pie.jspf` (muestra nombre de la tienda y año) |
| Comentario JSP | `<%-- … --%>` | Varias páginas (no se envía al navegador) |
| Lenguaje de expresiones (EL) | `${producto.nombre}`, `${esEdicion ? … : …}` | Todas las vistas |
| Objetos implícitos | `param`, `pageContext`, `requestScope` | `encabezado.jsp`, `error.jsp` |
| JSTL `core` | `c:set`, `c:out`, `c:if`, `c:choose/when/otherwise`, `c:forEach` | Todas las vistas |
| JSTL `fmt` | `fmt:formatNumber` (moneda COP) | `lista.jsp`, `detalle.jsp` |

Los scriptlets se limitaron a una sola página, y el resto de la lógica de presentación se hace con EL y JSTL,
que es la práctica recomendada. Todo dato escrito por el usuario se muestra con `c:out`, que escapa el HTML
y evita ataques XSS.

## Cómo ejecutarlo

### 1. Requisitos

JDK 17 o superior · Apache Tomcat **10.1.x** · MySQL 8 · (opcional) Maven 3.9+ · un IDE como NetBeans,
IntelliJ IDEA o Eclipse para Java EE.

### 2. Crear la base de datos

Ejecute `database/tienda_deportiva_script_completo.sql` en MySQL Workbench. Si lo carga por consola y los
acentos se ven mal (`BalÃ³n`), use `mysql -u root -p --default-character-set=utf8mb4 < …`.

### 3. Configurar la conexión

Copie `src/main/resources/db.properties.example` como `src/main/resources/db.properties` y escriba su
usuario y contraseña de MySQL (el archivo está en `.gitignore`, no se sube al repositorio).

### 4. Compilar y desplegar

**Con Maven y Tomcat manual:**

```
mvn clean package
```

Copie `target/sportzone-web.war` a la carpeta `webapps` de Tomcat 10.1, inicie Tomcat y abra
<http://localhost:8080/sportzone-web/>.

**Con un IDE:** abra la carpeta como proyecto Maven, registre un servidor Tomcat 10.1 y ejecute el proyecto.
(La ruta de contexto puede cambiar según el IDE; la aplicación responde en `/productos` bajo esa ruta.)

> Si ve el error `ClassNotFoundException: javax.servlet...` o la página no carga, está usando Tomcat 9:
> este proyecto usa los paquetes `jakarta.*` de Tomcat 10.1.

## Estándares de codificación aplicados

| Elemento | Convención | Ejemplos |
|---|---|---|
| Paquetes | minúsculas, dominio inverso | `com.sportzone.controlador`, `com.sportzone.filtro` |
| Clases | `PascalCase`; los servlets terminan en `Servlet` y los filtros empiezan por `Filtro` | `ProductoServlet`, `FiltroCodificacion`, `ProductoDaoJdbc` |
| Métodos | `camelCase` con verbo | `mostrarFormularioEdicion`, `construirProducto`, `trasladarMensajeFlash` |
| Variables y atributos | `camelCase` descriptivos | `productoServicio`, `esEdicion`, `termino` |
| Constantes | `MAYUSCULAS_CON_GUION_BAJO` | `ACCION_GUARDAR`, `VISTA_LISTA`, `PATRON_PRECIO` |
| Parámetros HTTP | `camelCase` | `idProducto`, `idCategoria`, `imagenUrl` |
| Archivos web | minúsculas con guion medio | `confirmar-eliminacion.jsp`, `estilos.css` |

Además: una responsabilidad por clase, Javadoc en clases y métodos públicos, consultas con
`PreparedStatement`, sin credenciales en el código y sin lógica de negocio dentro de las JSP.

## Seguridad y limitaciones conocidas

Aplicado: consultas parametrizadas (sin inyección SQL), salida escapada con `c:out` (sin XSS), operaciones que
modifican datos solo por POST, JSP protegidas dentro de `WEB-INF`, páginas de error que no muestran detalles técnicos
y validación en el navegador y en el servidor.

Pendiente para la versión final de la tienda (fuera del alcance de esta evidencia):

- **Autenticación y roles:** hoy cualquiera que abra la URL puede administrar productos. Debe protegerse con
  inicio de sesión de administrador (la tabla `clientes` ya prevé contraseñas cifradas en una columna `VARCHAR(255)`).
- **Token CSRF** en los formularios POST (se agrega junto con el inicio de sesión).
- **Pool de conexiones** (por ejemplo, `DataSource` de Tomcat) en lugar de abrir una conexión por consulta.
- **Paginación** del listado cuando el catálogo crezca.

## Pruebas

El plan, los casos y sus resultados están en [`docs/plan_de_pruebas.md`](docs/plan_de_pruebas.md).

## Control de versiones con Git

Ejecute estos comandos dentro de la carpeta `sportzone-web` para crear el historial del proyecto paso a paso:

```bash
git init
git branch -M main

git add pom.xml .gitignore src/main/resources/db.properties.example
git commit -m "chore: estructura inicial del proyecto Maven web (WAR) y .gitignore"

git add src/main/java/com/sportzone/modelo src/main/java/com/sportzone/excepcion src/main/java/com/sportzone/config
git commit -m "feat: modelo, excepcion de acceso a datos y conexion JDBC"

git add src/main/java/com/sportzone/dao src/main/java/com/sportzone/servicio database
git commit -m "feat: DAO JDBC y servicio con validaciones de negocio"

git add src/main/java/com/sportzone/filtro
git commit -m "feat: filtro de codificacion UTF-8"

git add src/main/java/com/sportzone/controlador
git commit -m "feat: ProductoServlet con metodos GET y POST"

git add src/main/webapp/WEB-INF/web.xml src/main/webapp/index.jsp
git commit -m "feat: configuracion web.xml y pagina de inicio"

git add src/main/webapp/WEB-INF/vistas
git commit -m "feat: vistas JSP (listado, formulario, detalle, confirmacion y error)"

git add src/main/webapp/css
git commit -m "style: hoja de estilos con la identidad de SportZone"

git add README.md docs
git commit -m "docs: README, artefactos del modulo y plan de pruebas"

git remote add origin https://github.com/Kev-M1/Modulos-de-software-codificados-y-probados.-GA7-220501096-AA2-EV02.git
git push -u origin main
```

Repositorio remoto del proyecto: <https://github.com/Kev-M1/Modulos-de-software-codificados-y-probados.-GA7-220501096-AA2-EV02>

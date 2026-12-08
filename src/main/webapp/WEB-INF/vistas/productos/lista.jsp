<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/vistas/comunes/encabezado.jsp">
  <jsp:param name="titulo" value="Productos" />
</jsp:include>

<div class="titulo-pagina">
  <h1>Gestión de productos</h1>
  <p>Catálogo de la tienda: consulte, registre, actualice o retire productos.</p>
</div>

<c:if test="${not empty mensaje}">
  <div class="alerta alerta--${tipoMensaje}" role="status"><c:out value="${mensaje}" /></div>
</c:if>

<%-- Formulario de búsqueda: método GET (solo consulta, el texto queda visible en la URL) --%>
<form class="busqueda" method="get" action="${ctx}/productos">
  <label class="sr-only" for="q">Buscar por nombre o marca</label>
  <input type="search" id="q" name="q" value="<c:out value='${termino}' />" placeholder="Buscar por nombre o marca">
  <button type="submit" class="boton">Buscar</button>
  <c:if test="${not empty termino}">
    <a class="boton boton--secundario" href="${ctx}/productos">Limpiar</a>
  </c:if>
</form>

<c:choose>
  <c:when test="${empty productos}">
    <p class="vacio">No se encontraron productos.</p>
  </c:when>
  <c:otherwise>
    <p class="resumen">${productos.size()} producto(s)<c:if test="${not empty termino}"> para «<c:out value="${termino}" />»</c:if></p>
    <div class="tabla-contenedor">
      <table class="tabla">
        <thead>
          <tr>
            <th>ID</th><th>Nombre</th><th>Marca</th><th>Categoría</th>
            <th class="num">Precio</th><th class="num">Stock</th><th>Estado</th><th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${productos}">
            <tr class="${p.activo ? '' : 'fila-inactiva'}">
              <td data-label="ID">${p.idProducto}</td>
              <td data-label="Nombre"><c:out value="${p.nombre}" /></td>
              <td data-label="Marca"><c:out value="${p.marca}" /></td>
              <td data-label="Categoría"><c:out value="${p.nombreCategoria}" /></td>
              <td class="num" data-label="Precio"><fmt:formatNumber value="${p.precio}" type="currency" currencySymbol="$" maxFractionDigits="0" /></td>
              <td class="num ${p.stock lt 20 ? 'stock-bajo' : ''}" data-label="Stock">${p.stock}</td>
              <td data-label="Estado">
                <span class="etiqueta ${p.activo ? 'etiqueta--ok' : 'etiqueta--off'}">${p.activo ? 'Activo' : 'Inactivo'}</span>
              </td>
              <td class="acciones">
                <a href="${ctx}/productos?accion=detalle&amp;id=${p.idProducto}">Ver</a>
                <a href="${ctx}/productos?accion=editar&amp;id=${p.idProducto}">Editar</a>
                <%-- Cambiar estado modifica datos: se envía por POST --%>
                <form class="en-linea" method="post" action="${ctx}/productos">
                  <input type="hidden" name="accion" value="cambiarEstado">
                  <input type="hidden" name="id" value="${p.idProducto}">
                  <button type="submit" class="enlace">${p.activo ? 'Desactivar' : 'Activar'}</button>
                </form>
                <a class="peligro" href="${ctx}/productos?accion=confirmarEliminar&amp;id=${p.idProducto}">Eliminar</a>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/vistas/comunes/pie.jspf" %>

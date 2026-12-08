<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/vistas/comunes/encabezado.jsp">
  <jsp:param name="titulo" value="Detalle del producto" />
</jsp:include>

<div class="titulo-pagina">
  <h1><c:out value="${producto.nombre}" /></h1>
  <p><span class="etiqueta ${producto.activo ? 'etiqueta--ok' : 'etiqueta--off'}">${producto.activo ? 'Activo' : 'Inactivo'}</span></p>
</div>

<dl class="detalle">
  <dt>ID</dt>          <dd>${producto.idProducto}</dd>
  <dt>Categoría</dt>   <dd><c:out value="${producto.nombreCategoria}" /></dd>
  <dt>Marca</dt>       <dd><c:out value="${producto.marca}" /></dd>
  <dt>Descripción</dt> <dd><c:out value="${empty producto.descripcion ? '—' : producto.descripcion}" /></dd>
  <dt>Precio</dt>      <dd><fmt:formatNumber value="${producto.precio}" type="currency" currencySymbol="$" maxFractionDigits="0" /></dd>
  <dt>Stock</dt>       <dd>${producto.stock} unidades</dd>
  <dt>Imagen</dt>      <dd><c:out value="${empty producto.imagenUrl ? '—' : producto.imagenUrl}" /></dd>
</dl>

<div class="formulario__botones">
  <a class="boton boton--primario" href="${ctx}/productos?accion=editar&amp;id=${producto.idProducto}">Editar</a>
  <a class="boton boton--secundario" href="${ctx}/productos">Volver al listado</a>
</div>

<%@ include file="/WEB-INF/vistas/comunes/pie.jspf" %>

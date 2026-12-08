<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/vistas/comunes/encabezado.jsp">
  <jsp:param name="titulo" value="Eliminar producto" />
</jsp:include>

<div class="titulo-pagina">
  <h1>Eliminar producto</h1>
</div>

<div class="alerta alerta--error" role="alert">
  ¿Seguro que desea eliminar <strong><c:out value="${producto.nombre}" /></strong>
  (<c:out value="${producto.marca}" />, ID ${producto.idProducto})? Esta acción no se puede deshacer.
</div>

<%-- Eliminar modifica datos: por eso se confirma con un formulario POST y no con un enlace GET --%>
<form class="formulario__botones" method="post" action="${ctx}/productos">
  <input type="hidden" name="accion" value="eliminar">
  <input type="hidden" name="id" value="${producto.idProducto}">
  <button type="submit" class="boton boton--peligro">Sí, eliminar</button>
  <a class="boton boton--secundario" href="${ctx}/productos">Cancelar</a>
</form>

<%@ include file="/WEB-INF/vistas/comunes/pie.jspf" %>

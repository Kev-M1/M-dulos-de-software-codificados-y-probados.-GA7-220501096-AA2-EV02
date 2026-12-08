<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="codigo" value="${pageContext.errorData.statusCode}" />
<jsp:include page="/WEB-INF/vistas/comunes/encabezado.jsp">
  <jsp:param name="titulo" value="Error" />
</jsp:include>

<div class="titulo-pagina">
  <h1>
    <c:choose>
      <c:when test="${codigo == 404}">Página no encontrada</c:when>
      <c:when test="${codigo == 400}">Solicitud no válida</c:when>
      <c:otherwise>Algo salió mal</c:otherwise>
    </c:choose>
  </h1>
</div>

<div class="alerta alerta--error" role="alert">
  <c:choose>
    <c:when test="${codigo == 404 || codigo == 400}">
      <c:out value="${requestScope['jakarta.servlet.error.message']}" />
    </c:when>
    <c:otherwise>
      Ocurrió un error inesperado al procesar su solicitud. Intente de nuevo; si el problema continúa,
      avise al administrador del sistema.
    </c:otherwise>
  </c:choose>
</div>

<div class="formulario__botones">
  <a class="boton boton--primario" href="${ctx}/productos">Volver al listado de productos</a>
</div>

<%@ include file="/WEB-INF/vistas/comunes/pie.jspf" %>

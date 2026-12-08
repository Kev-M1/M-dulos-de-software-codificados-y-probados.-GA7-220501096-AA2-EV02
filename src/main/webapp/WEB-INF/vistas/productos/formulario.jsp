<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="tituloPagina" value="${esEdicion ? 'Editar producto' : 'Nuevo producto'}" />
<jsp:include page="/WEB-INF/vistas/comunes/encabezado.jsp">
  <jsp:param name="titulo" value="${tituloPagina}" />
</jsp:include>

<div class="titulo-pagina">
  <h1><c:out value="${tituloPagina}" /></h1>
  <p>Los campos marcados con * son obligatorios.</p>
</div>

<c:if test="${not empty errores}">
  <div class="alerta alerta--error" role="alert">
    <strong>Revise los datos del formulario:</strong>
    <ul>
      <c:forEach var="error" items="${errores}">
        <li><c:out value="${error}" /></li>
      </c:forEach>
    </ul>
  </div>
</c:if>

<%-- Formulario de registro/edición: método POST (modifica datos y no expone nada en la URL) --%>
<form class="formulario" method="post" action="${ctx}/productos">
  <input type="hidden" name="accion" value="guardar">
  <c:if test="${esEdicion}">
    <input type="hidden" name="idProducto" value="${producto.idProducto}">
  </c:if>

  <div class="campo">
    <label for="idCategoria">Categoría *</label>
    <select id="idCategoria" name="idCategoria" required>
      <option value="">Seleccione una categoría</option>
      <c:forEach var="categoria" items="${categorias}">
        <option value="${categoria.idCategoria}" ${categoria.idCategoria == producto.idCategoria ? 'selected' : ''}>
          <c:out value="${categoria.nombre}" />
        </option>
      </c:forEach>
    </select>
  </div>

  <div class="campo">
    <label for="nombre">Nombre *</label>
    <input type="text" id="nombre" name="nombre" maxlength="100" required value="<c:out value='${producto.nombre}' />">
  </div>

  <div class="campo">
    <label for="marca">Marca *</label>
    <input type="text" id="marca" name="marca" maxlength="50" required value="<c:out value='${producto.marca}' />">
  </div>

  <div class="campo campo--ancho">
    <label for="descripcion">Descripción</label>
    <textarea id="descripcion" name="descripcion" rows="3" maxlength="300"><c:out value="${producto.descripcion}" /></textarea>
  </div>

  <div class="campo">
    <label for="precio">Precio en pesos (COP) *</label>
    <input type="number" id="precio" name="precio" min="0.01" max="99999999.99" step="0.01" required value="${producto.precio}">
  </div>

  <div class="campo">
    <label for="stock">Stock (unidades) *</label>
    <input type="number" id="stock" name="stock" min="0" step="1" required value="${producto.stock}">
  </div>

  <div class="campo campo--ancho">
    <label for="imagenUrl">URL de la imagen</label>
    <input type="text" id="imagenUrl" name="imagenUrl" maxlength="255" value="<c:out value='${producto.imagenUrl}' />">
  </div>

  <div class="campo campo--ancho campo--casilla">
    <input type="checkbox" id="activo" name="activo" ${producto.activo ? 'checked' : ''}>
    <label for="activo">Producto activo (visible en la tienda)</label>
  </div>

  <div class="formulario__botones">
    <button type="submit" class="boton boton--primario">${esEdicion ? 'Guardar cambios' : 'Registrar producto'}</button>
    <a class="boton boton--secundario" href="${ctx}/productos">Cancelar</a>
  </div>
</form>

<%@ include file="/WEB-INF/vistas/comunes/pie.jspf" %>

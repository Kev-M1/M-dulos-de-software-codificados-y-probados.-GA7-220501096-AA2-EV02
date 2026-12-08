<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Encabezado común. Recibe el título de la página con <jsp:param name="titulo" .../> --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${param.titulo}" /> | SportZone</title>
  <link rel="stylesheet" href="${ctx}/css/estilos.css">
</head>
<body>
<header class="barra">
  <div class="barra__contenido">
    <a class="logo" href="${ctx}/productos">Sport<span>Zone</span></a>
    <nav class="barra__navegacion" aria-label="Principal">
      <a href="${ctx}/productos">Productos</a>
      <a class="boton boton--primario" href="${ctx}/productos?accion=nuevo">+ Nuevo producto</a>
    </nav>
  </div>
</header>
<main class="contenedor">

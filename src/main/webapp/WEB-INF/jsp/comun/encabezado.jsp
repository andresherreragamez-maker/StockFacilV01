<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>StockFácil</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
    </head>
    <body class="bg-light">
        <%-- Semana 6: menú sin login. En las semanas 10 y 11 se agregan la sesión y los roles. --%>
        <nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
            <div class="container">
                <a class="navbar-brand" href="${pageContext.request.contextPath}/"><img src="${pageContext.request.contextPath}/img/logo.png" width="40" height="40" alt="Logo StockFácil" class="me-2">StockFácil</a>

                <c:if test="${not empty sessionScope.usuario}">
                    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#menuPrincipal" aria-label="Abrir menú"><span class="navbar-toggler-icon"></span></button>
                    <div class="collapse navbar-collapse" id="menuPrincipal">

                    <ul class="navbar-nav me-auto">
                        <li class="nav-item"><a class="nav-link"href="${pageContext.request.contextPath}/proveedores">Proveedores</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/categorias">Categorías</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/productos">Productos</a></li>
                        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/movimientos">Movimientos</a></li>

                        <c:if test="${sessionScope.usuario.rol == 'ADMIN'}">

                            <li class="nav-item">
                                <a class="nav-link"
                                   href="${pageContext.request.contextPath}/usuarios">
                                    Usuarios
                                </a>
                            </li>

                            <li class="nav-item">
                                <a class="nav-link"
                                   href="${pageContext.request.contextPath}/reportes">
                                    Reportes
                                </a>
                            </li>

                        </c:if>

                    </ul>

                    <span class="navbar-text me-3">
                        <c:out value="${sessionScope.usuario.nombre}"/> (<c:out value="${sessionScope.usuario.rol}"/>)
                    </span>
                    <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/logout">Salir</a>
                    </div>
                </c:if>

            </div>
        </nav>
        <main class="container">

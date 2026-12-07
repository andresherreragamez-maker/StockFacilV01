
<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../comun/encabezado.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h1 class="h3">Categorías</h1>
    
    <c:if test="${sessionScope.usuario.rol == 'ADMIN'}">
    <a class="btn btn-primary" href="categorias?accion=nuevo">Nueva categoría</a>
    </c:if>
    
</div>


<form method="get" action="categorias" class="mb-3">
    <div class="d-flex align-items-center gap-2">
        <input
            type="text"
            name="nombre"
            class="form-control"
            style="max-width: 300px;"
            placeholder="Buscar por nombre"
            value="<c:out value='${param.nombre}'/>"
        >

        <button type="submit" class="btn btn-outline-primary">
            Buscar
        </button>

        <a href="categorias" class="link-primary">
            Limpiar
        </a>
    </div>
</form>

<table class="table table-striped bg-white">
    <thead>
        <tr><th>Nombre</th><th>Descripción</th><th>Estado</th><th></th></tr>
    </thead>
    <tbody>
        <c:forEach var="cat" items="${categorias}">
            <tr>
                <td><c:out value="${cat.nombre}"/></td>
                <td><c:out value="${cat.descripcion}"/></td>
                <td>${cat.activo ? 'Activa' : 'Inactiva'}</td>
                
                <td class="text-end">                    
                    <c:if test="${sessionScope.usuario.rol == 'ADMIN'}">
                    <a class="btn btn-sm btn-outline-secondary"
                      href="categorias?accion=editar&id=${cat.idCategoria}">Editar</a>
                    <c:if test="${cat.activo}">
                        <form method="post" action="categorias" class="d-inline"
                             onsubmit="return confirm('¿Desactivar esta categoría?')">
                            <input type="hidden" name="accion" value="desactivar">
                            <input type="hidden" name="id" value="${cat.idCategoria}">
                            <button class="btn btn-sm btn-outline-danger">Desactivar</button>
                        </form>
                    </c:if>
                </c:if>
                </td>
            </tr>
        </c:forEach>
    </tbody>
</table>
<%@ include file="../comun/pie.jsp" %>

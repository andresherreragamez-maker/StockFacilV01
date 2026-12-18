<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="WEB-INF/jsp/comun/encabezado.jsp" %>
<h1 class="h3">Bienvenido, <c:out value="${sessionScope.usuario.nombre}"/></h1>
<p class="text-muted">Panel de gestión de inventarios. Seleccione un módulo para comenzar.</p>
<div class="row g-4 mb-4">
    <div class="col-12 col-md-6 col-lg-4"><div class="card h-100"><div class="card-body d-flex flex-column p-4">
                <div class="modulo-icono mb-3"><i class="bi bi-tags" aria-hidden="true"></i></div>
                <h2 class="h5">Categorías</h2><p class="text-muted flex-grow-1">Organice las categorías de productos.</p>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/categorias">Entrar al módulo</a>
            </div></div></div>
    <div class="col-12 col-md-6 col-lg-4"><div class="card h-100"><div class="card-body d-flex flex-column p-4">
                <div class="modulo-icono mb-3"><i class="bi bi-truck" aria-hidden="true"></i></div>
                <h2 class="h5">Proveedores</h2><p class="text-muted flex-grow-1">Gestione la información de proveedores.</p>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/proveedores">Entrar al módulo</a>
            </div></div></div>
    <div class="col-12 col-md-6 col-lg-4"><div class="card h-100"><div class="card-body d-flex flex-column p-4">
                <div class="modulo-icono mb-3"><i class="bi bi-box-seam" aria-hidden="true"></i></div>
                <h2 class="h5">Productos</h2><p class="text-muted flex-grow-1">Consulte productos y existencias.</p>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/productos">Entrar al módulo</a>
            </div></div></div>
    <div class="col-12 col-md-6 col-lg-4"><div class="card h-100"><div class="card-body d-flex flex-column p-4">
                <div class="modulo-icono mb-3"><i class="bi bi-arrow-left-right" aria-hidden="true"></i></div>
                <h2 class="h5">Movimientos</h2><p class="text-muted flex-grow-1">Registre entradas, salidas y ajustes.</p>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/movimientos">Entrar al módulo</a>
            </div></div></div>
            <c:if test="${sessionScope.usuario.rol == 'ADMIN'}">
        <div class="col-12 col-md-6 col-lg-4"><div class="card h-100"><div class="card-body d-flex flex-column p-4">
                    <div class="modulo-icono mb-3"><i class="bi bi-people" aria-hidden="true"></i></div>
                    <h2 class="h5">Usuarios</h2><p class="text-muted flex-grow-1">Administre usuarios y permisos.</p>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/usuarios">Entrar al módulo</a>
                </div></div></div>
        <div class="col-12 col-md-6 col-lg-4"><div class="card h-100"><div class="card-body d-flex flex-column p-4">
                    <div class="modulo-icono mb-3"><i class="bi bi-bar-chart" aria-hidden="true"></i></div>
                    <h2 class="h5">Reportes</h2><p class="text-muted flex-grow-1">Consulte y exporte reportes de inventario.</p>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/reportes">Entrar al módulo</a>
                </div></div></div>
            </c:if>
</div>
<%@ include file="WEB-INF/jsp/comun/pie.jsp" %>

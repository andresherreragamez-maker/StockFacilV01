<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %> 
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %> 
<%@ include file="comun/encabezado.jsp" %> 

<h1 class="h3 mb-4">Reportes</h1> 

<%-- Reporte 1: stock bajo --%> 

<div class="d-flex justify-content-between align-items-center mb-2">
<h2 class="h5 mb-0">Productos con stock bajo</h2>
<div class="d-flex gap-2 flex-wrap">
<a class="btn btn-sm btn-success" href="excel?reporte=stockBajo">Exportar a Excel</a>
<a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/pdf"><i class="bi bi-file-earmark-pdf"></i> Exportar a PDF</a>
</div>
</div>

<table class="table table-sm bg-white mb-5"> 
    <thead><tr><th>Código</th><th>Producto</th><th>Categoría</th><th class="text-end">Stock</th><th 
                class="text-end">Mínimo</th></tr></thead> 
    <tbody> 
        <c:forEach var="p" items="${stockBajo}"> 
            <tr><td><c:out value="${p.codigo}"/></td><td><c:out value="${p.nombre}"/></td> 
                <td><c:out value="${p.nombreCategoria}"/></td><td class="text-end">${p.stock}</td> 
                <td class="text-end">${p.stockMinimo}</td></tr> 
            </c:forEach> 
            <c:if test="${empty stockBajo}"><tr><td colspan="5" class="text-muted">Ningún producto en stock 
                    bajo.</td></tr></c:if> 
        </tbody> 
    </table> 

<%-- Reporte 2: movimientos por rango de fechas --%> 
<h2 class="h5">Movimientos por fecha</h2> 
<c:if test="${not empty error}"><div class="alert alert-warning">${error}</div>
</c:if> 
    <form method="get" action="reportes" class="row g-2 align-items-end mb-3"> 
        <div class="col-auto">
            <label class="form-label">Desde</label> 
            <input class="form-control" type="date" name="desde" value="${desde}"></div> 
    <div class="col-auto">
        <label class="form-label">Hasta</label> 
        <input class="form-control" type="date" name="hasta" value="${hasta}"></div> 
    <div class="col-auto">
        <button class="btn btn-primary">Consultar</button>
        <div class="col-auto">
    <a class="btn btn-success btn-sm"
       href="excel?reporte=movimientos&desde=${desde}&hasta=${hasta}">
        Exportar a Excel
    </a>
</div>
        
    </div> 
</form> 
<table class="table table-sm bg-white mb-5"> 
    <thead>
        <tr>
            <th>Fecha</th>
            <th>Producto</th>
            <th>Tipo</th>
            <th class="text
                                                                       end">Cantidad</th><th>Usuario</th></tr></thead> 
    <tbody> 
        <c:forEach var="m" items="${movimientos}"> 
            <tr><td>${m.fechaTexto}</td><td><c:out value="${m.nombreProducto}"/></td><td>${m.tipo}</td> 
                <td class="text-end">${m.cantidad}</td><td><c:out value="${m.nombreUsuario}"/></td></tr> 
                </c:forEach> 
                <c:if test="${empty movimientos}"><tr><td colspan="5" class="text-muted">Sin movimientos en esas 
                    fechas.</td></tr></c:if> 
        </tbody> 
    </table> 

<%-- Reporte 3: resumen por categoría --%> 
<h2 class="h5">Inventario por categoría</h2> 
<table class="table table-sm bg-white"> 
    <thead><tr><th>Categoría</th><th class="text-end">Productos</th><th class="text
                                                                                end">Unidades</th><th class="text-end">Valor</th></tr></thead> 
    <tbody> 
        <c:forEach var="r" items="${resumen}"> 
            <tr><td><c:out value="${r.categoria}"/></td><td class="text-end">${r.productos}</td> 
                <td class="text-end">${r.unidades}</td><td class="text-end">₡${r.valor}</td></tr> 
                </c:forEach> 
    </tbody> 
</table> 

<%@ include file="comun/pie.jsp" %>

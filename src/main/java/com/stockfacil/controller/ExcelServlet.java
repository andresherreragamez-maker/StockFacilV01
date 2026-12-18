
package com.stockfacil.controller;

import com.stockfacil.dao.MovimientoDAO;
import com.stockfacil.dao.ProductoDAO;
import com.stockfacil.model.Movimiento;
import com.stockfacil.model.Producto;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet("/excel")
public class ExcelServlet extends HttpServlet {
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String reporte = req.getParameter("reporte");
        try (Workbook libro = new XSSFWorkbook()) {
            String nombreArchivo;
            if ("movimientos".equals(reporte)) {
                // Reporte 2: movimientos entre dos fechas (las mismas reglas que la página de reportes)
                LocalDate hoy = LocalDate.now();
                LocalDate desde = ReporteServlet.leerFecha(req.getParameter("desde"), hoy.withDayOfMonth(1));
                LocalDate hasta = ReporteServlet.leerFecha(req.getParameter("hasta"), hoy);
                Sheet hoja = libro.createSheet("Movimientos");
                encabezados(libro, hoja, "Fecha", "Producto", "Tipo", "Cantidad", "Usuario", "Nota");
                int fila = 1;
                for (Movimiento m : movimientoDAO.listarPorFecha(desde, hasta)) {
                    Row r = hoja.createRow(fila++);
                   r.createCell(0).setCellValue(m.getFechaTexto());
                   r.createCell(1).setCellValue(m.getNombreProducto());
                   r.createCell(2).setCellValue(m.getTipo());
                   r.createCell(3).setCellValue(m.getCantidad());
                   r.createCell(4).setCellValue(m.getNombreUsuario());
                   r.createCell(5).setCellValue(m.getNota() == null ? "" : m.getNota());
                }
                nombreArchivo = "movimientos_" + desde + "_a_" + hasta + ".xlsx";
            } else {
                // Reporte 1: stock bajo (si no viene reporte, se usa este)
                Sheet hoja = libro.createSheet("Stock bajo");
                encabezados(libro, hoja, "Código", "Producto", "Categoría", "Stock", "Stock mínimo");
                int fila = 1;
                for (Producto p : productoDAO.listarStockBajo()) {
                    Row r = hoja.createRow(fila++);
                   r.createCell(0).setCellValue(p.getCodigo());
                   r.createCell(1).setCellValue(p.getNombre());
                   r.createCell(2).setCellValue(p.getNombreCategoria());
                   r.createCell(3).setCellValue(p.getStock());
                   r.createCell(4).setCellValue(p.getStockMinimo());
                }
                nombreArchivo = "stock_bajo_" + LocalDate.now() + ".xlsx";
            }
            // Estas dos líneas le dicen al navegador que lo que llega es un Excel para descargar
           resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
           resp.setHeader("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"");
           libro.write(resp.getOutputStream());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
    /** Primera fila con los títulos de las columnas en negrita, y columnas más anchas. */
    private void encabezados(Workbook libro, Sheet hoja, String... titulos) {
        Font negrita = libro.createFont();
        negrita.setBold(true);
        CellStyle estilo = libro.createCellStyle();
        estilo.setFont(negrita);
        Row fila = hoja.createRow(0);
        for (int i = 0; i < titulos.length; i++) {
           fila.createCell(i).setCellValue(titulos[i]);
           fila.getCell(i).setCellStyle(estilo);
            hoja.setColumnWidth(i, 20 * 256);   // unos 20 caracteres de ancho
        }
    }
}

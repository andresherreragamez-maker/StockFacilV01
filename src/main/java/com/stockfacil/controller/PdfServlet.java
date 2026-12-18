package com.stockfacil.controller;

import com.stockfacil.dao.ProductoDAO;
import com.stockfacil.model.Producto;
import com.stockfacil.model.Usuario;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import java.awt.Color;
import java.io.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/pdf")
public class PdfServlet extends HttpServlet {
    private final ProductoDAO dao = new ProductoDAO();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession sesion = req.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
        if (usuario == null || !"ADMIN".equals(usuario.getRol())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN); return;
        }
        LocalDate fecha = LocalDate.now(ZoneId.of("America/Costa_Rica"));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        try {
            List<Producto> productos = dao.listarStockBajo();
            PdfWriter.getInstance(doc, salida);
            doc.open();
            Color verde = new Color(18,55,42);
            try (InputStream logo = getServletContext().getResourceAsStream("/img/logo.png")) {
                if (logo == null) throw new IOException("No se encontró el logo");
                Image imagen = Image.getInstance(logo.readAllBytes());
                imagen.scaleToFit(64,64); doc.add(imagen);
            }
            doc.add(new Paragraph("StockFácil", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, verde)));
            doc.add(new Paragraph("Reporte de productos con stock bajo", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, verde)));
            doc.add(new Paragraph("Fecha de generación: " + fecha));
            PdfPTable tabla = new PdfPTable(new float[]{2,4,3,1,1});
            tabla.setWidthPercentage(100); tabla.setSpacingBefore(16); tabla.setHeaderRows(1);
            for (String titulo : new String[]{"Código", "Producto", "Categoría", "Stock", "Mínimo"}) {
                PdfPCell celda = new PdfPCell(new Phrase(titulo, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
                celda.setBackgroundColor(verde); celda.setPadding(7); tabla.addCell(celda);
            }
            for (Producto p : productos) {
                for (String valor : new String[]{p.getCodigo(), p.getNombre(), p.getNombreCategoria(), String.valueOf(p.getStock()), String.valueOf(p.getStockMinimo())}) {
                    PdfPCell celda = new PdfPCell(new Phrase(valor, FontFactory.getFont(FontFactory.HELVETICA, 10)));
                    celda.setPadding(6); tabla.addCell(celda);
                }
            }
            if (productos.isEmpty()) {
                PdfPCell celda = new PdfPCell(new Phrase("Ningún producto en stock bajo.")); celda.setColspan(5); tabla.addCell(celda);
            }
            doc.add(tabla); doc.close();
        } catch (SQLException | DocumentException e) {
            throw new ServletException("No se pudo generar el PDF", e);
        } finally { if (doc.isOpen()) doc.close(); }
        resp.setContentType("application/pdf");
        resp.setHeader("Content-Disposition", "attachment; filename=stock_bajo_" + fecha + ".pdf");
        resp.setContentLength(salida.size());
        salida.writeTo(resp.getOutputStream());
    }
}

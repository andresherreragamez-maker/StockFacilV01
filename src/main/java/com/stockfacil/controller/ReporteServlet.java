/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import com.stockfacil.dao.CategoriaDAO;
import com.stockfacil.dao.MovimientoDAO;
import com.stockfacil.dao.ProductoDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Semana 12. Una página con los tres reportes; las fechas llegan por GET.
 */
@WebServlet("/reportes")
public class ReporteServlet extends HttpServlet {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final MovimientoDAO movimientoDAO = new MovimientoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 1. Leer las fechas del filtro; si no vienen, se usa el mes actual 
        LocalDate hoy = LocalDate.now();
        LocalDate desde = leerFecha(req.getParameter("desde"), hoy.withDayOfMonth(1));
        LocalDate hasta = leerFecha(req.getParameter("hasta"), hoy);
        if (hasta.isBefore(desde)) {
            req.setAttribute("error", "La fecha final no puede ser anterior a la inicial.");
            hasta = desde;
        }

        // 2. Pedir los tres reportes y mostrarlos en una sola página 
        try {
            req.setAttribute("desde", desde);
            req.setAttribute("hasta", hasta);
            req.setAttribute("stockBajo", productoDAO.listarStockBajo());
            req.setAttribute("movimientos", movimientoDAO.listarPorFecha(desde, hasta));
            req.setAttribute("resumen", categoriaDAO.resumenPorCategoria());
            req.getRequestDispatcher("/WEB-INF/jsp/reportes.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    /**
     * Convierte el texto "2026-11-30" en fecha; si viene vacío o mal escrito,
     * usa la fecha por defecto.
     */
    private LocalDate leerFecha(String texto, LocalDate porDefecto) {
        try {
            return (texto == null || texto.isBlank()) ? porDefecto : LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            return porDefecto;
        }
    }
}

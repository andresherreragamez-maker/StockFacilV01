package com.stockfacil.dao;

import com.stockfacil.config.Conexion;
import com.stockfacil.model.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author User
 */
public class ProductoDAO {

    private static final String SELECT_BASE
            = "SELECT p.*, c.nombre AS nombre_categoria "
            + "FROM producto p JOIN categoria c ON c.id_categoria = p.id_categoria ";

    public List<Producto> listar() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY p.nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Producto> listarActivos() throws SQLException {
        String sql = SELECT_BASE + "WHERE P.ACTIVO = 1 ORDER BY P.NOMBRE";
        List<Producto> lista = new ArrayList<>();

        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // Listar productos según la categoría seleccionada
    public List<Producto> listarPorCategoria(int idCategoria) throws SQLException {

        String sql = SELECT_BASE + "WHERE p.id_categoria = ? ORDER BY p.nombre";

        List<Producto> lista = new ArrayList<>();

        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCategoria);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }
    
    public List<Producto> buscar(String texto, Integer categoria) throws SQLException {
        String sql = SELECT_BASE + "WHERE 1=1";
        if (!texto.isEmpty()) sql += " AND (LOWER(p.nombre) LIKE ? OR LOWER(p.codigo) LIKE ?)";
        if (categoria != null) sql += " AND p.id_categoria = ?";
        sql += " ORDER BY p.nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            if (!texto.isEmpty()) {
                String patron = "%" + texto.toLowerCase(java.util.Locale.ROOT) + "%";
                ps.setString(i++, patron);
                ps.setString(i++, patron);
            }
            if (categoria != null) ps.setInt(i, categoria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Producto buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.id_producto = ?";
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public boolean existeCodigo(String codigo, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM producto WHERE codigo = ? AND id_producto <> ?";
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO producto (codigo, nombre, id_categoria, precio, stock_minimo) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getIdCategoria());
            ps.setBigDecimal(4, p.getPrecio());
            ps.setInt(5, p.getStockMinimo());
            ps.executeUpdate();
        }
    }

    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE producto SET codigo = ?, nombre = ?, id_categoria = ?, precio = ?, "
                + "stock_minimo = ?, activo = ? WHERE id_producto = ?";
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getIdCategoria());
            ps.setBigDecimal(4, p.getPrecio());
            ps.setInt(5, p.getStockMinimo());
            ps.setBoolean(6, p.isActivo());
            ps.setInt(7, p.getIdProducto());
            ps.executeUpdate();
        }
    }

    public void desactivar(int id) throws SQLException {
        String sql = "UPDATE producto SET activo = 0 WHERE id_producto = ?";
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Semana 12, reporte 1 (RN-06): productos activos con stock bajo, los más
     * urgentes primero.
     */
    public List<Producto> listarStockBajo() throws SQLException {
        String sql = SELECT_BASE
                + "WHERE p.activo = 1 AND p.stock <= p.stock_minimo "
                + "ORDER BY (p.stock - p.stock_minimo), p.nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setNombreCategoria(rs.getString("nombre_categoria"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setStock(rs.getInt("stock"));
        p.setStockMinimo(rs.getInt("stock_minimo"));
        p.setActivo(rs.getBoolean("activo"));
        return p;

    }

}

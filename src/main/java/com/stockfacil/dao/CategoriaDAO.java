package com.stockfacil.dao;

import com.stockfacil.config.Conexion;
import com.stockfacil.model.Categoria;
import com.stockfacil.model.ResumenCategoria;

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
public class CategoriaDAO {

    public List<Categoria> lista() throws SQLException {
        String sql = "SELECT * FROM categoria ORDER BY nombre";
        List<Categoria> lista = new ArrayList<>();

        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;

    }

    /**
     * Semana 12, reporte 3: cuántos productos, unidades y valor hay en cada
     * categoría (GROUP BY).
     */
    public List<ResumenCategoria> resumenPorCategoria() throws SQLException {
        String sql = "SELECT c.nombre AS categoria, "
                + "       COUNT(p.id_producto) AS productos, "
                + "       COALESCE(SUM(p.stock), 0) AS unidades, "
                + "       COALESCE(SUM(p.stock * p.precio), 0) AS valor "
                + "FROM categoria c "
                + "LEFT JOIN producto p ON p.id_categoria = c.id_categoria AND p.activo = 1 "
                + "WHERE c.activo = 1 "
                + "GROUP BY c.id_categoria, c.nombre "
                + "ORDER BY valor DESC";
        List<ResumenCategoria> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ResumenCategoria r = new ResumenCategoria();
                r.setCategoria(rs.getString("categoria"));
                r.setProductos(rs.getInt("productos"));
                r.setUnidades(rs.getInt("unidades"));
                r.setValor(rs.getBigDecimal("valor"));
                lista.add(r);
            }
        }
        return lista;
    }

    private Categoria mapear(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setIdCategoria(rs.getInt("id_categoria"));
        c.setNombre(rs.getString("nombre"));
        c.setDescripcion(rs.getString("descripcion"));
        c.setActivo(rs.getBoolean("activo"));
        return c;
    }

    public Categoria buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM categoria WHERE id_categoria = ?";
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /**
     * RN-01: true si otro registro ya usa ese nombre.
     */
    public boolean existeNombre(String nombre, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM categoria WHERE nombre = ? AND id_categoria <> ?";
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void insertar(Categoria c) throws SQLException {
        String sql = "INSERT INTO categoria (nombre, descripcion) VALUES (?, ?)";
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.executeUpdate();
        }
    }

    public void actualizar(Categoria c) throws SQLException {
        String sql = "UPDATE categoria SET nombre = ?, descripcion = ?, activo = ? WHERE id_categoria = ?";
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDescripcion());
            ps.setBoolean(3, c.isActivo());
            ps.setInt(4, c.getIdCategoria());
            ps.executeUpdate();
        }
    }

    /**
     * RN-05: no se borra, se desactiva.
     */
    public void desactivar(int id) throws SQLException {
        String sql = "UPDATE categoria SET activo = 0 WHERE id_categoria = ?";
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Categoria> listarActivas() throws SQLException {
        String sql = "SELECT * FROM CATEGORIA WHERE ACTIVO = 1 ORDER BY NOMBRE";
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Categoria> buscar(String nombre) throws SQLException {

        String sql = "SELECT * FROM categoria "
                + "WHERE nombre LIKE ? "
                + "ORDER BY nombre";

        List<Categoria> lista = new ArrayList<>();

        try (Connection con = Conexion.obtener(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }

}

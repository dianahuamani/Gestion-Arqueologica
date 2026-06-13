package expediciones.dao;

import expediciones.model.SitioArqueologico;
import expediciones.util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SitioArqueologicoDAO {

    // ── Listar todos ──────────────────────────────────────────────────────────
    public List<SitioArqueologico> listar() throws SQLException {
        List<SitioArqueologico> lista = new ArrayList<>();
        String sql = "SELECT * FROM SITIO_ARQUEOLOGICO ORDER BY codigo";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── Buscar por código ─────────────────────────────────────────────────────
    public SitioArqueologico buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT * FROM SITIO_ARQUEOLOGICO WHERE codigo = ?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    // ── Insertar ──────────────────────────────────────────────────────────────
    public boolean insertar(SitioArqueologico s) throws SQLException {
        String sql = "INSERT INTO SITIO_ARQUEOLOGICO VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getNombre());
            ps.setString(3, s.getPais());
            ps.setInt   (4, s.getAnioDescubrimiento());
            ps.setString(5, s.getEstadoConservacion());
            return ps.executeUpdate() > 0;
        }
    }

    // ── Actualizar ────────────────────────────────────────────────────────────
    public boolean actualizar(SitioArqueologico s) throws SQLException {
        String sql = "UPDATE SITIO_ARQUEOLOGICO SET nombre=?, pais=?, " +
                     "anio_descubrimiento=?, estado_conservacion=? WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, s.getNombre());
            ps.setString(2, s.getPais());
            ps.setInt   (3, s.getAnioDescubrimiento());
            ps.setString(4, s.getEstadoConservacion());
            ps.setString(5, s.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    // ── Eliminar ──────────────────────────────────────────────────────────────
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM SITIO_ARQUEOLOGICO WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Mapeo ResultSet → objeto ──────────────────────────────────────────────
    private SitioArqueologico mapear(ResultSet rs) throws SQLException {
        return new SitioArqueologico(
            rs.getString("codigo"),
            rs.getString("nombre"),
            rs.getString("pais"),
            rs.getInt   ("anio_descubrimiento"),
            rs.getString("estado_conservacion")
        );
    }
}

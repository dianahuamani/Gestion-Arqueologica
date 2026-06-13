package expediciones.dao;

import expediciones.model.Expedicion;
import expediciones.util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpedicionDAO {

    public List<Expedicion> listar() throws SQLException {
        List<Expedicion> lista = new ArrayList<>();
        String sql = "SELECT * FROM EXPEDICION ORDER BY codigo";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public Expedicion buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT * FROM EXPEDICION WHERE codigo = ?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public boolean insertar(Expedicion e) throws SQLException {
        String sql = "INSERT INTO EXPEDICION VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, e.getCodigo());
            ps.setString(2, e.getNombre());
            ps.setDate  (3, Date.valueOf(e.getFechaInicio()));
            ps.setDate  (4, Date.valueOf(e.getFechaFin()));
            ps.setString(5, e.getCodigoSitio());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Expedicion e) throws SQLException {
        String sql = "UPDATE EXPEDICION SET nombre=?, fecha_inicio=?, fecha_fin=?, " +
                     "codigo_sitio=? WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setDate  (2, Date.valueOf(e.getFechaInicio()));
            ps.setDate  (3, Date.valueOf(e.getFechaFin()));
            ps.setString(4, e.getCodigoSitio());
            ps.setString(5, e.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM EXPEDICION WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    private Expedicion mapear(ResultSet rs) throws SQLException {
        return new Expedicion(
            rs.getString("codigo"),
            rs.getString("nombre"),
            rs.getDate  ("fecha_inicio").toLocalDate(),
            rs.getDate  ("fecha_fin").toLocalDate(),
            rs.getString("codigo_sitio")
        );
    }
}

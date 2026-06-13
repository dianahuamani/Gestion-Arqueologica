package expediciones.dao;

import expediciones.model.Hallazgo;
import expediciones.util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HallazgoDAO {

    public List<Hallazgo> listar() throws SQLException {
        List<Hallazgo> lista = new ArrayList<>();
        String sql = "SELECT * FROM HALLAZGO ORDER BY codigo";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public Hallazgo buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT * FROM HALLAZGO WHERE codigo = ?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public boolean insertar(Hallazgo h) throws SQLException {
        String sql = "INSERT INTO HALLAZGO VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, h.getCodigo());
            ps.setString(2, h.getNombre());
            ps.setString(3, h.getTipo());
            ps.setDate  (4, Date.valueOf(h.getFechaDescubrimiento()));
            ps.setString(5, h.getCodigoExpedicion());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Hallazgo h) throws SQLException {
        String sql = "UPDATE HALLAZGO SET nombre=?, tipo=?, fecha_descubrimiento=?, " +
                     "codigo_expedicion=? WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, h.getNombre());
            ps.setString(2, h.getTipo());
            ps.setDate  (3, Date.valueOf(h.getFechaDescubrimiento()));
            ps.setString(4, h.getCodigoExpedicion());
            ps.setString(5, h.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM HALLAZGO WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    private Hallazgo mapear(ResultSet rs) throws SQLException {
        return new Hallazgo(
            rs.getString("codigo"),
            rs.getString("nombre"),
            rs.getString("tipo"),
            rs.getDate  ("fecha_descubrimiento").toLocalDate(),
            rs.getString("codigo_expedicion")
        );
    }
}

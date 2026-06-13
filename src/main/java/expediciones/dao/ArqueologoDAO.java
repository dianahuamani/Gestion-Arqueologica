package expediciones.dao;

import expediciones.model.Arqueologo;
import expediciones.util.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArqueologoDAO {

    public List<Arqueologo> listar() throws SQLException {
        List<Arqueologo> lista = new ArrayList<>();
        String sql = "SELECT * FROM ARQUEOLOGO ORDER BY codigo";
        try (Statement st = Conexion.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public Arqueologo buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT * FROM ARQUEOLOGO WHERE codigo = ?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public boolean insertar(Arqueologo a) throws SQLException {
        String sql = "INSERT INTO ARQUEOLOGO VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, a.getCodigo());
            ps.setString(2, a.getNombres());
            ps.setString(3, a.getApellidos());
            ps.setString(4, a.getEspecialidad());
            ps.setString(5, a.getNacionalidad());
            ps.setInt   (6, a.getAniosExperiencia());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Arqueologo a) throws SQLException {
        String sql = "UPDATE ARQUEOLOGO SET nombres=?, apellidos=?, especialidad=?, " +
                     "nacionalidad=?, anios_experiencia=? WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, a.getNombres());
            ps.setString(2, a.getApellidos());
            ps.setString(3, a.getEspecialidad());
            ps.setString(4, a.getNacionalidad());
            ps.setInt   (5, a.getAniosExperiencia());
            ps.setString(6, a.getCodigo());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM ARQUEOLOGO WHERE codigo=?";
        try (PreparedStatement ps = Conexion.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    private Arqueologo mapear(ResultSet rs) throws SQLException {
        return new Arqueologo(
            rs.getString("codigo"),
            rs.getString("nombres"),
            rs.getString("apellidos"),
            rs.getString("especialidad"),
            rs.getString("nacionalidad"),
            rs.getInt   ("anios_experiencia")
        );
    }
}

package expediciones.ui;

import expediciones.dao.ArqueologoDAO;
import expediciones.model.Arqueologo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ArqueologoPanel extends JPanel {

    private final ArqueologoDAO dao = new ArqueologoDAO();

    private final JTextField txtCodigo       = new JTextField(10);
    private final JTextField txtNombres      = new JTextField(20);
    private final JTextField txtApellidos    = new JTextField(20);
    private final JTextField txtEspecialidad = new JTextField(20);
    private final JTextField txtNacionalidad = new JTextField(15);
    private final JTextField txtExperiencia  = new JTextField(5);

    private final String[] columnas = {"Código","Nombres","Apellidos","Especialidad","Nacionalidad","Años Exp."};
    private final DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    public ArqueologoPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(crearFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        cargarTabla();
    }

    private JPanel crearFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Arqueólogo"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,4,4,4);
        g.anchor = GridBagConstraints.WEST;

        int row = 0;
        agregarCampo(form, g, row++, "Código:",        txtCodigo);
        agregarCampo(form, g, row++, "Nombres:",       txtNombres);
        agregarCampo(form, g, row++, "Apellidos:",     txtApellidos);
        agregarCampo(form, g, row++, "Especialidad:",  txtEspecialidad);
        agregarCampo(form, g, row++, "Nacionalidad:",  txtNacionalidad);
        agregarCampo(form, g, row++, "Años Exp.:",     txtExperiencia);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton btnGuardar    = new JButton("Guardar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar   = new JButton("Eliminar");
        JButton btnLimpiar    = new JButton("Limpiar");

        btnGuardar.addActionListener   (e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener  (e -> eliminar());
        btnLimpiar.addActionListener   (e -> limpiar());

        botones.add(btnGuardar); botones.add(btnActualizar);
        botones.add(btnEliminar); botones.add(btnLimpiar);

        g.gridx = 0; g.gridy = row; g.gridwidth = 2;
        form.add(botones, g);

        tabla.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                int r = tabla.getSelectedRow();
                txtCodigo.setText      ((String) modelo.getValueAt(r, 0));
                txtNombres.setText     ((String) modelo.getValueAt(r, 1));
                txtApellidos.setText   ((String) modelo.getValueAt(r, 2));
                txtEspecialidad.setText((String) modelo.getValueAt(r, 3));
                txtNacionalidad.setText((String) modelo.getValueAt(r, 4));
                txtExperiencia.setText (String.valueOf(modelo.getValueAt(r, 5)));
            }
        });

        return form;
    }

    private void agregarCampo(JPanel p, GridBagConstraints g, int row, String label, JComponent campo) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1; p.add(new JLabel(label), g);
        g.gridx = 1; p.add(campo, g);
    }

    private void guardar() {
        try {
            dao.insertar(leerCampos());
            cargarTabla(); limpiar();
            JOptionPane.showMessageDialog(this, "Arqueólogo guardado.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        try {
            dao.actualizar(leerCampos());
            cargarTabla(); limpiar();
            JOptionPane.showMessageDialog(this, "Arqueólogo actualizado.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        String cod = txtCodigo.getText().trim();
        if (cod.isEmpty()) { JOptionPane.showMessageDialog(this, "Seleccione un arqueólogo."); return; }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + cod + "?") != JOptionPane.YES_OPTION) return;
        try {
            dao.eliminar(cod);
            cargarTabla(); limpiar();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Arqueologo leerCampos() {
        return new Arqueologo(
            txtCodigo.getText().trim(), txtNombres.getText().trim(),
            txtApellidos.getText().trim(), txtEspecialidad.getText().trim(),
            txtNacionalidad.getText().trim(), Integer.parseInt(txtExperiencia.getText().trim())
        );
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        try {
            for (Arqueologo a : dao.listar()) {
                modelo.addRow(new Object[]{
                    a.getCodigo(), a.getNombres(), a.getApellidos(),
                    a.getEspecialidad(), a.getNacionalidad(), a.getAniosExperiencia()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar: " + ex.getMessage());
        }
    }

    private void limpiar() {
        txtCodigo.setText(""); txtNombres.setText(""); txtApellidos.setText("");
        txtEspecialidad.setText(""); txtNacionalidad.setText(""); txtExperiencia.setText("");
        tabla.clearSelection();
    }
}

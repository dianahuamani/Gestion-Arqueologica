package expediciones.ui;

import expediciones.dao.ExpedicionDAO;
import expediciones.dao.SitioArqueologicoDAO;
import expediciones.model.Expedicion;
import expediciones.model.SitioArqueologico;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ExpedicionPanel extends JPanel {

    private final ExpedicionDAO          daoExp   = new ExpedicionDAO();
    private final SitioArqueologicoDAO   daoSitio = new SitioArqueologicoDAO();

    private final JTextField txtCodigo  = new JTextField(10);
    private final JTextField txtNombre  = new JTextField(25);
    private final JTextField txtInicio  = new JTextField(12);   // yyyy-MM-dd
    private final JTextField txtFin     = new JTextField(12);
    private final JComboBox<SitioArqueologico> cmbSitio = new JComboBox<>();

    private final String[] columnas = {"Código","Nombre","Fecha Inicio","Fecha Fin","Sitio"};
    private final DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    public ExpedicionPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        cargarComboSitios();
        add(crearFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        cargarTabla();
    }

    private void cargarComboSitios() {
        try {
            for (SitioArqueologico s : daoSitio.listar()) cmbSitio.addItem(s);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar sitios: " + ex.getMessage());
        }
    }

    private JPanel crearFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Expedición"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,4,4,4);
        g.anchor = GridBagConstraints.WEST;

        int row = 0;
        agregarCampo(form, g, row++, "Código:",         txtCodigo);
        agregarCampo(form, g, row++, "Nombre:",         txtNombre);
        agregarCampo(form, g, row++, "Fecha Inicio (yyyy-MM-dd):", txtInicio);
        agregarCampo(form, g, row++, "Fecha Fin (yyyy-MM-dd):",    txtFin);
        agregarCampo(form, g, row++, "Sitio:",          cmbSitio);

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
                txtCodigo.setText((String) modelo.getValueAt(r, 0));
                txtNombre.setText((String) modelo.getValueAt(r, 1));
                txtInicio.setText(String.valueOf(modelo.getValueAt(r, 2)));
                txtFin.setText   (String.valueOf(modelo.getValueAt(r, 3)));
                String codSitio = (String) modelo.getValueAt(r, 4);
                for (int i = 0; i < cmbSitio.getItemCount(); i++) {
                    if (cmbSitio.getItemAt(i).getCodigo().equals(codSitio)) {
                        cmbSitio.setSelectedIndex(i); break;
                    }
                }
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
            daoExp.insertar(leerCampos());
            cargarTabla(); limpiar();
            JOptionPane.showMessageDialog(this, "Expedición guardada.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        try {
            daoExp.actualizar(leerCampos());
            cargarTabla(); limpiar();
            JOptionPane.showMessageDialog(this, "Expedición actualizada.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        String cod = txtCodigo.getText().trim();
        if (cod.isEmpty()) { JOptionPane.showMessageDialog(this, "Seleccione una expedición."); return; }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + cod + "?") != JOptionPane.YES_OPTION) return;
        try {
            daoExp.eliminar(cod);
            cargarTabla(); limpiar();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Expedicion leerCampos() {
        SitioArqueologico sitio = (SitioArqueologico) cmbSitio.getSelectedItem();
        return new Expedicion(
            txtCodigo.getText().trim(),
            txtNombre.getText().trim(),
            LocalDate.parse(txtInicio.getText().trim()),
            LocalDate.parse(txtFin.getText().trim()),
            sitio != null ? sitio.getCodigo() : ""
        );
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        try {
            for (Expedicion e : daoExp.listar()) {
                modelo.addRow(new Object[]{
                    e.getCodigo(), e.getNombre(),
                    e.getFechaInicio(), e.getFechaFin(), e.getCodigoSitio()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar: " + ex.getMessage());
        }
    }

    private void limpiar() {
        txtCodigo.setText(""); txtNombre.setText("");
        txtInicio.setText(""); txtFin.setText("");
        if (cmbSitio.getItemCount() > 0) cmbSitio.setSelectedIndex(0);
        tabla.clearSelection();
    }
}

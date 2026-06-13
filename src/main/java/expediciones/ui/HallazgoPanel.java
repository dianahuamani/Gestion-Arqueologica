package expediciones.ui;

import expediciones.dao.ExpedicionDAO;
import expediciones.dao.HallazgoDAO;
import expediciones.model.Expedicion;
import expediciones.model.Hallazgo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class HallazgoPanel extends JPanel {

    private final HallazgoDAO  daoHall = new HallazgoDAO();
    private final ExpedicionDAO daoExp = new ExpedicionDAO();

    private final JTextField txtCodigo = new JTextField(10);
    private final JTextField txtNombre = new JTextField(25);
    private final JTextField txtTipo   = new JTextField(15);
    private final JTextField txtFecha  = new JTextField(12);
    private final JComboBox<Expedicion> cmbExpedicion = new JComboBox<>();

    private final String[] columnas = {"Código","Nombre","Tipo","Fecha Desc.","Expedición"};
    private final DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    public HallazgoPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        cargarComboExpediciones();
        add(crearFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        cargarTabla();
    }

    private void cargarComboExpediciones() {
        try {
            for (Expedicion e : daoExp.listar()) cmbExpedicion.addItem(e);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar expediciones: " + ex.getMessage());
        }
    }

    private JPanel crearFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Hallazgo"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,4,4,4);
        g.anchor = GridBagConstraints.WEST;

        int row = 0;
        agregarCampo(form, g, row++, "Código:",                    txtCodigo);
        agregarCampo(form, g, row++, "Nombre:",                    txtNombre);
        agregarCampo(form, g, row++, "Tipo:",                      txtTipo);
        agregarCampo(form, g, row++, "Fecha Desc. (yyyy-MM-dd):",  txtFecha);
        agregarCampo(form, g, row++, "Expedición:",                cmbExpedicion);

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
                txtTipo.setText  ((String) modelo.getValueAt(r, 2));
                txtFecha.setText (String.valueOf(modelo.getValueAt(r, 3)));
                String codExp = (String) modelo.getValueAt(r, 4);
                for (int i = 0; i < cmbExpedicion.getItemCount(); i++) {
                    if (cmbExpedicion.getItemAt(i).getCodigo().equals(codExp)) {
                        cmbExpedicion.setSelectedIndex(i); break;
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
            daoHall.insertar(leerCampos());
            cargarTabla(); limpiar();
            JOptionPane.showMessageDialog(this, "Hallazgo guardado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        try {
            daoHall.actualizar(leerCampos());
            cargarTabla(); limpiar();
            JOptionPane.showMessageDialog(this, "Hallazgo actualizado.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        String cod = txtCodigo.getText().trim();
        if (cod.isEmpty()) { JOptionPane.showMessageDialog(this, "Seleccione un hallazgo."); return; }
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + cod + "?") != JOptionPane.YES_OPTION) return;
        try {
            daoHall.eliminar(cod);
            cargarTabla(); limpiar();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Hallazgo leerCampos() {
        Expedicion exp = (Expedicion) cmbExpedicion.getSelectedItem();
        return new Hallazgo(
            txtCodigo.getText().trim(),
            txtNombre.getText().trim(),
            txtTipo.getText().trim(),
            LocalDate.parse(txtFecha.getText().trim()),
            exp != null ? exp.getCodigo() : ""
        );
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        try {
            for (Hallazgo h : daoHall.listar()) {
                modelo.addRow(new Object[]{
                    h.getCodigo(), h.getNombre(), h.getTipo(),
                    h.getFechaDescubrimiento(), h.getCodigoExpedicion()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar: " + ex.getMessage());
        }
    }

    private void limpiar() {
        txtCodigo.setText(""); txtNombre.setText(""); txtTipo.setText(""); txtFecha.setText("");
        if (cmbExpedicion.getItemCount() > 0) cmbExpedicion.setSelectedIndex(0);
        tabla.clearSelection();
    }
}

package expediciones.ui;

import expediciones.dao.SitioArqueologicoDAO;
import expediciones.model.SitioArqueologico;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class SitioPanel extends JPanel {

    private final SitioArqueologicoDAO dao = new SitioArqueologicoDAO();

    // Campos del formulario
    private final JTextField txtCodigo  = new JTextField(10);
    private final JTextField txtNombre  = new JTextField(20);
    private final JTextField txtPais    = new JTextField(15);
    private final JTextField txtAnio    = new JTextField(6);
    private final JComboBox<String> cmbEstado = new JComboBox<>(
            new String[]{"Excelente","Bueno","Regular","Malo","Crítico"});

    // Tabla
    private final String[] columnas = {"Código","Nombre","País","Año Desc.","Estado Conservación"};
    private final DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);

    public SitioPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(crearFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        cargarTabla();
    }

    // ── Formulario ────────────────────────────────────────────────────────────
    private JPanel crearFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Sitio Arqueológico"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4,4,4,4);
        g.anchor = GridBagConstraints.WEST;

        int row = 0;
        agregarCampo(form, g, row++, "Código:",               txtCodigo);
        agregarCampo(form, g, row++, "Nombre:",               txtNombre);
        agregarCampo(form, g, row++, "País:",                 txtPais);
        agregarCampo(form, g, row++, "Año Descubrimiento:",   txtAnio);
        agregarCampo(form, g, row++, "Estado Conservación:",  cmbEstado);

        // Botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton btnGuardar   = new JButton("Guardar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar  = new JButton("Eliminar");
        JButton btnLimpiar   = new JButton("Limpiar");

        btnGuardar.addActionListener   (e -> guardar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener  (e -> eliminar());
        btnLimpiar.addActionListener   (e -> limpiar());

        botones.add(btnGuardar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        g.gridx = 0; g.gridy = row; g.gridwidth = 2;
        form.add(botones, g);

        // Clic en fila → rellena formulario
        tabla.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                int r = tabla.getSelectedRow();
                txtCodigo.setText ((String) modelo.getValueAt(r, 0));
                txtNombre.setText ((String) modelo.getValueAt(r, 1));
                txtPais.setText   ((String) modelo.getValueAt(r, 2));
                txtAnio.setText   (String.valueOf(modelo.getValueAt(r, 3)));
                cmbEstado.setSelectedItem(modelo.getValueAt(r, 4));
            }
        });

        return form;
    }

    private void agregarCampo(JPanel p, GridBagConstraints g, int row, String label, JComponent campo) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1;
        p.add(new JLabel(label), g);
        g.gridx = 1;
        p.add(campo, g);
    }

    // ── Operaciones CRUD ──────────────────────────────────────────────────────
    private void guardar() {
        try {
            dao.insertar(leerCampos());
            cargarTabla();
            limpiar();
            JOptionPane.showMessageDialog(this, "Sitio guardado correctamente.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        try {
            dao.actualizar(leerCampos());
            cargarTabla();
            limpiar();
            JOptionPane.showMessageDialog(this, "Sitio actualizado correctamente.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        String cod = txtCodigo.getText().trim();
        if (cod.isEmpty()) { JOptionPane.showMessageDialog(this, "Seleccione un sitio."); return; }
        int conf = JOptionPane.showConfirmDialog(this, "¿Eliminar sitio " + cod + "?");
        if (conf != JOptionPane.YES_OPTION) return;
        try {
            dao.eliminar(cod);
            cargarTabla();
            limpiar();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private SitioArqueologico leerCampos() {
        return new SitioArqueologico(
            txtCodigo.getText().trim(),
            txtNombre.getText().trim(),
            txtPais.getText().trim(),
            Integer.parseInt(txtAnio.getText().trim()),
            (String) cmbEstado.getSelectedItem()
        );
    }

    private void cargarTabla() {
        modelo.setRowCount(0);
        try {
            List<SitioArqueologico> lista = dao.listar();
            for (SitioArqueologico s : lista) {
                modelo.addRow(new Object[]{
                    s.getCodigo(), s.getNombre(), s.getPais(),
                    s.getAnioDescubrimiento(), s.getEstadoConservacion()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar: " + ex.getMessage());
        }
    }

    private void limpiar() {
        txtCodigo.setText(""); txtNombre.setText(""); txtPais.setText(""); txtAnio.setText("");
        cmbEstado.setSelectedIndex(0); tabla.clearSelection();
    }
}

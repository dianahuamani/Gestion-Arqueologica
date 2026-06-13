package expediciones.ui;

import expediciones.util.Conexion;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Sistema de Gestión de Expediciones Arqueológicas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);

        // Pestañas principales
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Sitios Arqueológicos", new SitioPanel());
        tabs.addTab("Arqueólogos",          new ArqueologoPanel());
        tabs.addTab("Expediciones",         new ExpedicionPanel());
        tabs.addTab("Hallazgos",            new HallazgoPanel());

        add(tabs, BorderLayout.CENTER);

        // Barra de estado
        JLabel lblEstado = new JLabel(" Conectado a: expediciones_db @ 127.0.0.1:3306");
        lblEstado.setBorder(BorderFactory.createEtchedBorder());
        add(lblEstado, BorderLayout.SOUTH);

        // Cerrar conexión al salir
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                Conexion.cerrar();
            }
        });
    }

    public static void main(String[] args) {
        // Apariencia nativa del sistema operativo
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}

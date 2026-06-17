import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class VistaEmpleados extends JFrame {

    private JTextField txtId, txtNombre;
    private JComboBox<String> comboDepartamento;
    private JButton btnModificar, btnEliminar, btnFoto;
    private JLabel lblFoto;
    private String rutaFotoActual = "";

    private JTable tablaEmpleados;
    private DefaultTableModel modeloTabla;
    private EmpleadoDAO empleadoDAO;

    public VistaEmpleados() {
        empleadoDAO = new EmpleadoDAO();

        setTitle("Gestión de Empleados - CRUD Completo");
        setSize(850, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- PANEL IZQUIERDO (Formulario) ---
        JPanel panelIzquierdo = new JPanel(new GridLayout(6, 2, 10, 10));
        panelIzquierdo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panelIzquierdo.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        panelIzquierdo.add(txtId);

        panelIzquierdo.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panelIzquierdo.add(txtNombre);

        // JComboBox para Departamentos
        panelIzquierdo.add(new JLabel("Departamento:"));
        comboDepartamento = new JComboBox<>(new String[]{"Recursos Humanos", "Finanzas", "IT"});
        panelIzquierdo.add(comboDepartamento);

        // Componentes para Foto
        btnFoto = new JButton("Buscar Foto");
        lblFoto = new JLabel();
        lblFoto.setPreferredSize(new Dimension(100, 100));
        lblFoto.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panelIzquierdo.add(btnFoto);
        panelIzquierdo.add(lblFoto);

        btnModificar = new JButton("Guardar / Modificar");
        btnEliminar = new JButton("Eliminar");
        panelIzquierdo.add(btnModificar);
        panelIzquierdo.add(btnEliminar);

        add(panelIzquierdo, BorderLayout.WEST);

        // --- PANEL DERECHO (Tabla) ---
        String[] columnas = {"ID", "Nombre", "ID Depto", "Ruta Foto"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaEmpleados = new JTable(modeloTabla);
        add(new JScrollPane(tablaEmpleados), BorderLayout.CENTER);

        cargarDatosTabla();
        configurarEventos();
    }

    private void cargarDatosTabla() {
        modeloTabla.setRowCount(0); 
        ArrayList<Empleado> lista = empleadoDAO.consultarTodos();
        for (Empleado emp : lista) {
            Object[] fila = {emp.getId(), emp.getNombre(), emp.getIdDepto(), emp.getRutaFoto()};
            modeloTabla.addRow(fila);
        }
    }

    private void configurarEventos() {
        // Clic en Buscar Foto
        btnFoto.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int seleccion = fileChooser.showOpenDialog(this);
            if (seleccion == JFileChooser.APPROVE_OPTION) {
                rutaFotoActual = fileChooser.getSelectedFile().getAbsolutePath();
                ImageIcon iconoOriginal = new ImageIcon(rutaFotoActual);
                Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                lblFoto.setIcon(new ImageIcon(imagenEscalada));
            }
        });

        // Clic en la Tabla
        tablaEmpleados.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tablaEmpleados.getSelectedRow();
                if (fila >= 0) {
                    txtId.setText(tablaEmpleados.getValueAt(fila, 0).toString());
                    txtNombre.setText(tablaEmpleados.getValueAt(fila, 1).toString());
                    
                    int idDepto = (int) tablaEmpleados.getValueAt(fila, 2);
                    comboDepartamento.setSelectedIndex(idDepto - 1); // Ajusta el índice del combo (1 -> indice 0)
                    
                    rutaFotoActual = (String) tablaEmpleados.getValueAt(fila, 3);
                    if (rutaFotoActual != null && !rutaFotoActual.isEmpty()) {
                        ImageIcon iconoOriginal = new ImageIcon(rutaFotoActual);
                        Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                        lblFoto.setIcon(new ImageIcon(imagenEscalada));
                    } else {
                        lblFoto.setIcon(null);
                    }
                }
            }
        });

        // Botón Modificar / Insertar
        btnModificar.addActionListener(e -> {
            String nombre = txtNombre.getText();
            int idDepartamento = comboDepartamento.getSelectedIndex() + 1; // Extraer valor clave [cite: 119]

            if (txtId.getText().isEmpty()) {
                // Si no hay ID, es un empleado nuevo (INSERT)
                Empleado emp = new Empleado(nombre, idDepartamento, rutaFotoActual);
                empleadoDAO.insertar(emp);
                JOptionPane.showMessageDialog(this, "Empleado insertado.");
            } else {
                // Si hay ID, modificamos (UPDATE)
                int id = Integer.parseInt(txtId.getText());
                Empleado emp = new Empleado(id, nombre, idDepartamento, rutaFotoActual);
                empleadoDAO.modificar(emp);
                JOptionPane.showMessageDialog(this, "Empleado modificado.");
            }
            cargarDatosTabla();
            limpiarCampos();
        });

        // Botón Eliminar
        btnEliminar.addActionListener(e -> {
            if (!txtId.getText().isEmpty()) {
                int id = Integer.parseInt(txtId.getText());
                empleadoDAO.eliminar(id);
                cargarDatosTabla();
                limpiarCampos();
                JOptionPane.showMessageDialog(this, "Empleado eliminado.");
            }
        });
    }

    private void limpiarCampos() {
        txtId.setText("");
        txtNombre.setText("");
        comboDepartamento.setSelectedIndex(0);
        lblFoto.setIcon(null);
        rutaFotoActual = "";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VistaEmpleados vista = new VistaEmpleados();
            vista.setVisible(true);
            vista.setLocationRelativeTo(null);
        });
    }
}
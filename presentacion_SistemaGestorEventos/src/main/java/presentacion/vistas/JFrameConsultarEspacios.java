package presentacion.vistas;

public class JFrameConsultarEspacios extends javax.swing.JFrame {

    public JFrameConsultarEspacios() {
        initComponents();
        cargarHorarios();
        setLocationRelativeTo(null);
    }

    public JFrameConsultarEspacios(JFrameBienvenida bienvenida) {
        this();
        txtFecha.setText(java.time.LocalDate.now().toString());
        btnRegresar.addActionListener(e -> dispose());
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent e) {
                bienvenida.setVisible(true);
            }
        });
        btnConsultar.addActionListener(e -> {
            try {
                if (cmbHoraInicio.getSelectedItem() == null || cmbHoraFin.getSelectedItem() == null) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Selecciona las horas de inicio y fin.");
                    return;
                }
                java.time.LocalDate fecha = java.time.LocalDate.parse(txtFecha.getText().trim());
                java.time.LocalTime inicio = java.time.LocalTime.parse((String) cmbHoraInicio.getSelectedItem());
                java.time.LocalTime fin = java.time.LocalTime.parse((String) cmbHoraFin.getSelectedItem());
                int asistentes = Integer.parseInt(txtAsistentes.getText().trim());
                String tipo = (String) cmbTipoLocal.getSelectedItem();
                negocioEvento.gestor.GestorEspacios gestor = new negocioEvento.gestor.GestorEspacios();
                java.util.List<dto.DTOLocalEvento> locales = gestor.consultar(fecha, inicio, fin, asistentes, tipo);
                if (locales.isEmpty()) {
                    javax.swing.JOptionPane.showMessageDialog(this, "No hay espacios disponibles.");
                    return;
                }
                new JFrameSeleccionarEspacio(gestor, fecha, inicio, fin, asistentes, tipo, locales, this).setVisible(true);
                setVisible(false);
            } catch (IllegalArgumentException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage());
            } catch (RuntimeException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Revisa los datos: fecha AAAA-MM-DD, horas HH:mm y asistentes positivos.");
            }
        });
    }

    private void cargarHorarios() {
        for (int minuto = 0; minuto < 1440; minuto += 15) {
            String hora = String.format("%02d:%02d", minuto / 60, minuto % 60);
            cmbHoraInicio.addItem(hora);
            cmbHoraFin.addItem(hora);
        }
        cmbHoraInicio.setSelectedIndex(-1);
        cmbHoraFin.setSelectedIndex(-1);
        cmbHoraInicio.addActionListener(e -> {
            if (cmbHoraInicio.getSelectedItem() != null) {
                java.time.LocalTime inicio = java.time.LocalTime.parse((String) cmbHoraInicio.getSelectedItem());
                cmbHoraFin.setSelectedItem(inicio.plusHours(5).toString());
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblTitulo.setText("Consultar espacios disponibles");
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 2, 24));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblDatos = new javax.swing.JLabel();
        lblDatos.setText("Datos de consulta");
        lblFecha = new javax.swing.JLabel();
        lblFecha.setText("Fecha (AAAA-MM-DD)");
        lblAsistentes = new javax.swing.JLabel();
        lblAsistentes.setText("Numero de asistentes");
        txtFecha = new javax.swing.JTextField();
        txtAsistentes = new javax.swing.JTextField();
        lblInicio = new javax.swing.JLabel();
        lblInicio.setText("Hora de inicio (HH:mm)");
        lblFin = new javax.swing.JLabel();
        lblFin.setText("Hora de fin (dia siguiente si es menor)");
        cmbHoraInicio = new javax.swing.JComboBox<>();
        cmbHoraFin = new javax.swing.JComboBox<>();
        lblTipo = new javax.swing.JLabel();
        lblTipo.setText("Tipo de espacio");
        cmbTipoLocal = new javax.swing.JComboBox<>();
        cmbTipoLocal.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Salón", "Jardín", "Auditorio" }));
        btnRegresar = new javax.swing.JButton();
        btnRegresar.setText("Regresar");
        btnConsultar = new javax.swing.JButton();
        btnConsultar.setText("Consultar");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Consultar espacios disponibles");
        setResizable(false);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(30).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(lblAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(txtAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(lblFin, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(cmbHoraInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(cmbHoraFin, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(cmbTipoLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(btnConsultar, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))).addGap(30)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(22).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblFin, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(cmbHoraInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(cmbHoraFin, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(cmbTipoLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnConsultar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGap(10)));
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblDatos;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblAsistentes;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtAsistentes;
    private javax.swing.JLabel lblInicio;
    private javax.swing.JLabel lblFin;
    private javax.swing.JComboBox<String> cmbHoraInicio;
    private javax.swing.JComboBox<String> cmbHoraFin;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JComboBox<String> cmbTipoLocal;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JButton btnConsultar;
    // End of variables declaration//GEN-END:variables
}

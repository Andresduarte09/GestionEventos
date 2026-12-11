package presentacion.vistas;

public class JFrameConsultarEspacios extends javax.swing.JFrame {

    public JFrameConsultarEspacios() {
        initComponents();
        setLocationRelativeTo(null);
    }

    public JFrameConsultarEspacios(presentacion.control.ControlPresentacion control,
            dto.DTOEvento evento, JFrameBienvenida bienvenida) {
        this();
        txtFecha.setText(java.util.Objects.toString(evento.getFechaEvento(), ""));
        txtHoraInicio.setText(java.util.Objects.toString(evento.getHoraInicio(), ""));
        txtHoraFin.setText(java.util.Objects.toString(evento.getHoraFin(), ""));
        txtAsistentes.setText(String.valueOf(evento.getNumAsistentes()));
        txtTipoLocal.setText(java.util.Objects.toString(evento.getUbicacion(), ""));
        btnRegresar.addActionListener(e -> dispose());
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                bienvenida.setVisible(true);
            }
        });
        btnConsultar.addActionListener(e -> {
            if (evento.getFechaEvento() == null || evento.getHoraInicio() == null
                    || evento.getHoraFin() == null || !evento.getHoraFin().isAfter(evento.getHoraInicio())
                    || evento.getNumAsistentes() <= 0 || txtTipoLocal.getText().isBlank()) {
                javax.swing.JOptionPane.showMessageDialog(this, "El evento no tiene datos validos para consultar espacios.");
                return;
            }
            try {
                String tipo = txtTipoLocal.getText();
                if (tipo.equalsIgnoreCase("Salón de eventos")) tipo = "Salón";
                java.util.List<dto.DTOLocalEvento> locales = control.consultarLocalesDisponibles(evento, tipo);
                if (locales == null || locales.isEmpty()) {
                    javax.swing.JOptionPane.showMessageDialog(this, "No hay espacios disponibles.");
                    return;
                }
                JFrameSeleccionarEspacio ventana = new JFrameSeleccionarEspacio(evento, locales, this);
                ventana.setVisible(true);
                setVisible(false);
            } catch (RuntimeException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "No se pudieron consultar los espacios: " + ex.getMessage());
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
        lblDatos.setText("Datos del evento");
        lblFecha = new javax.swing.JLabel();
        lblFecha.setText("Fecha del evento");
        lblAsistentes = new javax.swing.JLabel();
        lblAsistentes.setText("Numero de asistentes");
        txtFecha = new javax.swing.JTextField();
        txtFecha.setEditable(false);
        txtAsistentes = new javax.swing.JTextField();
        txtAsistentes.setEditable(false);
        lblInicio = new javax.swing.JLabel();
        lblInicio.setText("Hora de inicio");
        lblFin = new javax.swing.JLabel();
        lblFin.setText("Hora de finalizacion");
        txtHoraInicio = new javax.swing.JTextField();
        txtHoraInicio.setEditable(false);
        txtHoraFin = new javax.swing.JTextField();
        txtHoraFin.setEditable(false);
        lblTipo = new javax.swing.JLabel();
        lblTipo.setText("Tipo de espacio");
        txtTipoLocal = new javax.swing.JTextField();
        txtTipoLocal.setEditable(false);
        btnRegresar = new javax.swing.JButton();
        btnRegresar.setText("Regresar");
        btnConsultar = new javax.swing.JButton();
        btnConsultar.setText("Consultar");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Consultar espacios disponibles");
        setResizable(false);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(30).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(lblAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(txtAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(lblFin, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(txtHoraInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(txtHoraFin, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(txtTipoLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(btnConsultar, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))).addGap(30)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(22).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblFin, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(txtHoraInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtHoraFin, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(txtTipoLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnConsultar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGap(10)));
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
    private javax.swing.JTextField txtHoraInicio;
    private javax.swing.JTextField txtHoraFin;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JTextField txtTipoLocal;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JButton btnConsultar;
    // End of variables declaration//GEN-END:variables
}

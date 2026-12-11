package presentacion.vistas;

public class JFrameRegistrarReserva extends javax.swing.JFrame {

    public JFrameRegistrarReserva() {
        initComponents();
        setLocationRelativeTo(null);
    }

    public JFrameRegistrarReserva(negocioEvento.gestor.GestorEspacios gestor,
            java.time.LocalDate fecha, java.time.LocalTime inicio, java.time.LocalTime fin,
            int asistentes, String tipo, dto.DTOLocalEvento local, JFrameSeleccionarEspacio seleccion) {
        this();
        txtIdLocal.setText(String.valueOf(local.getIdLocalEvento()));
        txtNombreLocal.setText(local.getNombreLocal());
        txtTipoLocal.setText(local.getTipoLocal());
        txtCapacidad.setText(String.valueOf(local.getCapacidad()));
        txtFecha.setText(fecha.toString());
        txtAsistentes.setText(String.valueOf(asistentes));
        txtHoraInicio.setText(inicio.toString());
        txtHoraFin.setText(fin.toString());
        btnRegresar.addActionListener(e -> dispose());
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (seleccion.isDisplayable()) seleccion.setVisible(true);
            }
        });
        btnRegistrarReserva.addActionListener(e -> {
            try {
                gestor.registrar(local.getIdLocalEvento(), fecha, inicio, fin, asistentes, tipo);
                javax.swing.JOptionPane.showMessageDialog(this, "Reserva registrada correctamente.");
                seleccion.finalizarReserva();
                dispose();
            } catch (RuntimeException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblTitulo.setText("Confirmar reserva");
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 2, 24));
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblDatosLocal = new javax.swing.JLabel();
        lblDatosLocal.setText("Datos del espacio seleccionado");
        lblIdLocal = new javax.swing.JLabel();
        lblIdLocal.setText("ID del local");
        lblNombreLocal = new javax.swing.JLabel();
        lblNombreLocal.setText("Nombre del local");
        txtIdLocal = new javax.swing.JTextField();
        txtIdLocal.setEditable(false);
        txtNombreLocal = new javax.swing.JTextField();
        txtNombreLocal.setEditable(false);
        lblTipo = new javax.swing.JLabel();
        lblTipo.setText("Tipo de espacio");
        lblCapacidad = new javax.swing.JLabel();
        lblCapacidad.setText("Capacidad");
        txtTipoLocal = new javax.swing.JTextField();
        txtTipoLocal.setEditable(false);
        txtCapacidad = new javax.swing.JTextField();
        txtCapacidad.setEditable(false);
        lblFecha = new javax.swing.JLabel();
        lblFecha.setText("Fecha");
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
        btnRegresar = new javax.swing.JButton();
        btnRegresar.setText("Regresar");
        btnRegistrarReserva = new javax.swing.JButton();
        btnRegistrarReserva.setText("Registrar reserva");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Confirmar reserva");
        setResizable(false);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(30).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblDatosLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblIdLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(lblNombreLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(txtIdLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(txtNombreLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(lblCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(txtTipoLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(txtCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(lblAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(txtAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(lblInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(lblFin, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(txtHoraInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(txtHoraFin, javax.swing.GroupLayout.PREFERRED_SIZE, 310, javax.swing.GroupLayout.PREFERRED_SIZE)).addGroup(layout.createSequentialGroup().addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(30).addComponent(btnRegistrarReserva, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))).addGap(30)));
        layout.setVerticalGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addGap(22).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblDatosLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblIdLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblNombreLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(txtIdLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtNombreLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(txtTipoLocal, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtCapacidad, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtAsistentes, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(lblInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(lblFin, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(txtHoraInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(txtHoraFin, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(btnRegistrarReserva, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)).addGap(12).addGap(10)));
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblDatosLocal;
    private javax.swing.JLabel lblIdLocal;
    private javax.swing.JLabel lblNombreLocal;
    private javax.swing.JTextField txtIdLocal;
    private javax.swing.JTextField txtNombreLocal;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblCapacidad;
    private javax.swing.JTextField txtTipoLocal;
    private javax.swing.JTextField txtCapacidad;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblAsistentes;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtAsistentes;
    private javax.swing.JLabel lblInicio;
    private javax.swing.JLabel lblFin;
    private javax.swing.JTextField txtHoraInicio;
    private javax.swing.JTextField txtHoraFin;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JButton btnRegistrarReserva;
    // End of variables declaration//GEN-END:variables
}

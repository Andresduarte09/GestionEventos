package presentacion.vistas;

public class JFrameSeleccionarEspacio extends javax.swing.JFrame {

    public JFrameSeleccionarEspacio() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private boolean registrada;

    public JFrameSeleccionarEspacio(negocioEvento.gestor.GestorEspacios gestor,
            java.time.LocalDate fecha, java.time.LocalTime inicio, java.time.LocalTime fin,
            int asistentes, String tipo, java.util.List<dto.DTOLocalEvento> locales,
            JFrameConsultarEspacios consulta) {
        this();
        lblFechaHorario.setText(fecha + " | " + inicio + " - " + fin);
        lblCriterios.setText("Asistentes: " + asistentes + " | Tipo: " + (tipo.isBlank() ? "Todos" : tipo));
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblEspacios.getModel();
        modelo.setRowCount(0);
        for (dto.DTOLocalEvento local : locales) {
            modelo.addRow(new Object[]{local.getIdLocalEvento(), local.getNombreLocal(), local.getTipoLocal(), local.getCapacidad()});
        }
        tblEspacios.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        btnDetalles.setEnabled(false);
        btnSeleccionar.setEnabled(false);
        tblEspacios.getSelectionModel().addListSelectionListener(e -> {
            boolean seleccion = tblEspacios.getSelectedRow() >= 0;
            btnDetalles.setEnabled(seleccion);
            btnSeleccionar.setEnabled(seleccion);
        });
        btnDetalles.addActionListener(e -> {
            dto.DTOLocalEvento local = locales.get(tblEspacios.convertRowIndexToModel(tblEspacios.getSelectedRow()));
            javax.swing.JOptionPane.showMessageDialog(this, local.getNombreLocal() + "\nCapacidad: " + local.getCapacidad()
                    + "\nDimensiones: " + local.getDimensionesLugar() + "\nDistribucion: " + local.getDistribucionEspacios()
                    + "\nAcceso: " + local.getCondicionesAcceso() + "\nRestricciones: " + local.getRestriccionesLocal());
        });
        btnSeleccionar.addActionListener(e -> {
            dto.DTOLocalEvento local = locales.get(tblEspacios.convertRowIndexToModel(tblEspacios.getSelectedRow()));
            new JFrameRegistrarReserva(gestor, fecha, inicio, fin, asistentes, tipo, local, this).setVisible(true);
            setVisible(false);
        });
        btnRegresar.addActionListener(e -> dispose());
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (registrada) consulta.dispose();
                else consulta.setVisible(true);
            }
        });
    }

    public void finalizarReserva() {
        registrada = true;
        dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblFechaHorario = new javax.swing.JLabel();
        lblCriterios = new javax.swing.JLabel();
        scrollEspacios = new javax.swing.JScrollPane();
        tblEspacios = new javax.swing.JTable();
        btnRegresar = new javax.swing.JButton();
        btnDetalles = new javax.swing.JButton();
        btnSeleccionar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Espacios disponibles");
        setResizable(false);

        lblTitulo.setText("Espacios disponibles");
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 2, 24)); // NOI18N
        lblTitulo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblFechaHorario.setText("Fecha y horario del evento");

        lblCriterios.setText("Asistentes y tipo de espacio");

        tblEspacios.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nombre", "Tipo", "Capacidad"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollEspacios.setViewportView(tblEspacios);

        btnRegresar.setText("Regresar");
        btnRegresar.addActionListener(this::btnRegresarActionPerformed);

        btnDetalles.setText("Detalles");

        btnSeleccionar.setText("Seleccionar");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFechaHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCriterios, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(scrollEspacios, javax.swing.GroupLayout.PREFERRED_SIZE, 650, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(btnDetalles, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(btnSeleccionar, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(30, 30, 30))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblFechaHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblCriterios, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(scrollEspacios, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDetalles, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSeleccionar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegresarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnRegresarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDetalles;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JButton btnSeleccionar;
    private javax.swing.JLabel lblCriterios;
    private javax.swing.JLabel lblFechaHorario;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JScrollPane scrollEspacios;
    private javax.swing.JTable tblEspacios;
    // End of variables declaration//GEN-END:variables
}

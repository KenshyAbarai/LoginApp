/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package loginapp;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/*
Ventana principal de la aplicacion 
Permite gestionar empleados mediante operaciones CRUD (Crear, Leer, Actualizar, Eliminar) sobre la tabla "empleados" de la base de datos
Tambien permite exportar la lista de empleados a un archivo PDF y acceder a la ventana de Consultas
*/
public class Principal extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Principal.class.getName());
   
    /*
    Constructor de la ventana Principal
    Inicializa los componentes graficos, centra la ventana, carga los empleados desde la base de datos en la tabla 
    y configura el comportamiento al cerrar
    */
    public Principal() {
        initComponents();
        setLocationRelativeTo(null);
        cargarEmpleados();
        CerrarVentana.configurar(this);
        setIconImage(new javax.swing.ImageIcon(getClass().getResource("/loginapp/server.png")).getImage());
    }
    
    /*
    CRUD 
    Agrega un nuevo empleado a la base de datos
    Primero valida que los campos no esten vacios, luego verifica que no exista ya un empleado con el mismo correo o numero de empleado
    Si no hay duplicados, inserta el nuevo registro y recarga la tabla.
     */
    private void agregarEmpleado() {
        String nombre = txtNombre.getText().trim();
        String correo = txtCorreo.getText().trim();
        String numero = txtNumeroEmpleado.getText().trim();

        //Valida que ningun campo este vacio
        if (nombre.isEmpty() || correo.isEmpty() || numero.isEmpty()) {
            mostrarMensaje("Todos los campos son obligatorios", true);
            return;
        }
        try (Connection con = Conexion.getConnection()) {

            //Verifica si ya existe el correo o numero de empleado
            PreparedStatement psVerificar = con.prepareStatement("SELECT * FROM empleados WHERE correo=? OR numero_empleado=?");
            psVerificar.setString(1, correo);
            psVerificar.setString(2, numero);
            ResultSet rs = psVerificar.executeQuery();
            if (rs.next()) {
                mostrarMensaje("El correo o número de empleado ya existe", true);
                return;
            }

            //Insertar un nuevo empleado
            PreparedStatement ps = con.prepareStatement("INSERT INTO empleados (nombre_completo, correo, numero_empleado) VALUES (?, ?, ?)");
            ps.setString(1, nombre);
            ps.setString(2, correo);
            ps.setString(3, numero);
            ps.executeUpdate();
            mostrarMensaje("Empleado agregado correctamente", false);
            cargarEmpleados();
            limpiarCampos();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarMensaje("Error al agregar empleado", true);
        }
    }
    
    
    /*
    Muestra un mensaje de exito o error
    El mensaje desaparece automaticamente despues de 5 segundos
    */
    private void mostrarMensaje(String mensaje, boolean esError) {
        if (esError) {
            jLabel4.setForeground(java.awt.Color.RED);
        } else {
            jLabel4.setForeground(new java.awt.Color(0, 153, 0));
        }
        jLabel4.setText(mensaje);

        //Borra el mensaje automaticamente despues de 5 segundos
        javax.swing.Timer timer = new javax.swing.Timer(5000, e -> jLabel4.setText(""));
        timer.setRepeats(false);
        timer.start();
    }
    
    /*
    Exporta la lista de empleados visible en la tabla a un archivo PDF
    Abre el archivo para que el usuario elija la ubicacion y nombre del archivo del archivo pdf
    Muestra un mensaje de confirmacion o error al finalizar.
    */
    private void exportarPDF() {
    try {
        //Abre el archivo para elegir donde guardar el pdf
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setDialogTitle("Guardar PDF");
        fileChooser.setSelectedFile(new java.io.File("empleados.pdf"));

        int opcion = fileChooser.showSaveDialog(this);
        if (opcion != javax.swing.JFileChooser.APPROVE_OPTION) return;

        String ruta = fileChooser.getSelectedFile().getAbsolutePath();
        if (!ruta.endsWith(".pdf")) ruta += ".pdf";

        //Crear documento pdf
        com.itextpdf.kernel.pdf.PdfWriter writer = new com.itextpdf.kernel.pdf.PdfWriter(ruta);
        com.itextpdf.kernel.pdf.PdfDocument pdfDoc = new com.itextpdf.kernel.pdf.PdfDocument(writer);
        com.itextpdf.layout.Document documento = new com.itextpdf.layout.Document(pdfDoc);

        //Titulo del documento 
        com.itextpdf.layout.element.Paragraph titulo = new com.itextpdf.layout.element.Paragraph("Lista de Empleados");
        titulo.setFontSize(18);
        titulo.setBold();
        titulo.setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER);
        titulo.setMarginBottom(20);
        documento.add(titulo);

        //Color
        com.itextpdf.kernel.colors.DeviceRgb azul = new com.itextpdf.kernel.colors.DeviceRgb(0, 102, 204);
        com.itextpdf.kernel.colors.DeviceRgb gris = new com.itextpdf.kernel.colors.DeviceRgb(240, 240, 240);

        //Tabla
        float[] anchos = {3, 4, 2};
        com.itextpdf.layout.element.Table tabla = new com.itextpdf.layout.element.Table(anchos);
        tabla.useAllAvailableWidth();

        //Encabezados
        String[] columnas = {"Nombre completo", "Correo electronico", "Numero de empleado"};
        for (String col : columnas) {
            com.itextpdf.layout.element.Paragraph pCol = new com.itextpdf.layout.element.Paragraph(col);
            pCol.setFontSize(11);
            pCol.setBold();
            pCol.setFontColor(com.itextpdf.kernel.colors.ColorConstants.WHITE);
            
            com.itextpdf.layout.element.Cell celda = new com.itextpdf.layout.element.Cell();
            celda.add(pCol);
            celda.setBackgroundColor(azul);
            celda.setPadding(8);
            celda.setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER);
            tabla.addHeaderCell(celda);
        }

        //Filas de datos
        javax.swing.table.DefaultTableModel model =
            (javax.swing.table.DefaultTableModel) tablaEmpleados.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            for (int j = 0; j < model.getColumnCount(); j++) {
                Object valor = model.getValueAt(i, j);
                String texto = valor != null ? valor.toString() : "";

                com.itextpdf.layout.element.Paragraph pTexto = new com.itextpdf.layout.element.Paragraph(texto);
                pTexto.setFontSize(10);

                com.itextpdf.layout.element.Cell celda = new com.itextpdf.layout.element.Cell();
                celda.add(pTexto);
                celda.setPadding(6);
                if (i % 2 == 0) {
                    celda.setBackgroundColor(gris);
                }
                tabla.addCell(celda);
            }
        }

        documento.add(tabla);
        documento.close();
        JOptionPane.showMessageDialog(this,
            "PDF exportado correctamente en:\n" + ruta,
            "Exito",
            JOptionPane.INFORMATION_MESSAGE);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error al exportar PDF: " + e.getMessage());
    }
}

    /*
    Modifica los datos de un empleado existente en la base de datos
    Requiere que el usuario haya seleccionado una fila en la tabla
    Usa el número de empleado original como referencia para identificar el registro a actualizar.
    */
    private void modificarEmpleado() {
        int fila = tablaEmpleados.getSelectedRow();
        if (fila == -1) {
            jLabel4.setText("Debes seleccionar un empleado de la tabla");
            jLabel4.setForeground(java.awt.Color.RED);
            return;
        }

        String sql = "UPDATE empleados SET nombre_completo=?, correo=?, numero_empleado=? WHERE numero_empleado=?";
        try (Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtNombre.getText());
            ps.setString(2, txtCorreo.getText());
            ps.setString(3, txtNumeroEmpleado.getText());
            ps.setString(4, numeroEmpleadoOriginal);
            ps.executeUpdate();

            jLabel4.setForeground(new java.awt.Color(0,153,0));
            jLabel4.setText("Empleado modificado correctamente");

            cargarEmpleados();
            limpiarCampos();
        } catch (Exception e) {
            e.printStackTrace();
            jLabel4.setText("Error al modificar empleado");
        }
    }
    
    /*
    Elimina el empleado seleccionado de la base de datos
    Requiere que el usuario haya seleccionado una fila en la tabla
    Usa el numero de empleado del campo de texto como clave de eliminacion
    */
    private void eliminarEmpleado() {
        int fila = tablaEmpleados.getSelectedRow();
        if (fila == -1) {
            jLabel4.setText("Selecciona un empleado para eliminar");
            jLabel4.setForeground(java.awt.Color.RED);
            return;
        }

        String sql = "DELETE FROM empleados WHERE numero_empleado=?";
        try (Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txtNumeroEmpleado.getText());
            ps.executeUpdate();

            jLabel4.setForeground(new java.awt.Color(0,153,0));
            jLabel4.setText("Empleado eliminado correctamente");

            cargarEmpleados();
            limpiarCampos();
        } catch (Exception e) {
            e.printStackTrace();
            jLabel4.setText("Error al eliminar empleado");
        }
    }

    /*
    Carga todos los empleados desde la base de datos y los muestra en la tabla de la interfaz 
    Limpia las filas existentes antes de cargar para evitar duplicados
    */
    private void cargarEmpleados() {
        String sql = "SELECT nombre_completo, correo, numero_empleado FROM empleados";
        try (Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            DefaultTableModel model = (DefaultTableModel) tablaEmpleados.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("nombre_completo"),
                    rs.getString("correo"),
                    rs.getString("numero_empleado")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        } 
    }

    /*
    Limpia los campos del formulario (nombre, correo, numero de empleado) y borra el mensaje de estado 
    Se llama despues de agregar, modificar o eliminar un empleado.
    */
    private void limpiarCampos() {
        txtNombre.setText("");
        txtCorreo.setText("");
        txtNumeroEmpleado.setText("");
        jLabel4.setText("");
    }
    private String numeroEmpleadoOriginal;

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtCorreo = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtNumeroEmpleado = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaEmpleados = new javax.swing.JTable();
        btnEliminar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnAgregar = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel1.setText("Nombre completo:");

        txtNombre.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N

        jLabel2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel2.setText("Correo electronico: ");

        txtCorreo.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N

        jLabel3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel3.setText("Numero de empleado:");

        txtNumeroEmpleado.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        txtNumeroEmpleado.addActionListener(this::txtNumeroEmpleadoActionPerformed);

        jScrollPane1.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jScrollPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane1MouseClicked(evt);
            }
        });

        tablaEmpleados.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Nombre completo", "Correo electrónico", "Numero empleado"
            }
        ));
        tablaEmpleados.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablaEmpleadosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tablaEmpleados);

        btnEliminar.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        btnModificar.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        btnModificar.setText("Modificar");
        btnModificar.addActionListener(this::btnModificarActionPerformed);

        btnAgregar.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        btnAgregar.setText("Agregar");
        btnAgregar.addActionListener(this::btnAgregarActionPerformed);

        jButton1.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        jButton1.setText("Cerrar sesion");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        jButton2.setText("Consultas");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setFont(new java.awt.Font("Arial", 0, 15)); // NOI18N
        jButton3.setText("Exportar");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jLabel4.setFont(new java.awt.Font("Arial", 0, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(204, 0, 51));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNombre, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                    .addComponent(txtCorreo)
                    .addComponent(txtNumeroEmpleado)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(btnEliminar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnAgregar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnModificar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jButton1))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 570, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNumeroEmpleado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnAgregar)
                            .addComponent(jButton2))
                        .addGap(18, 18, 18)
                        .addComponent(btnModificar)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnEliminar)
                            .addComponent(jButton3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton1))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 488, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
    /*
    Maneja el clic en el boton "Agregar"
    Delega la operacion al metodo agregarEmpleado()
    */
    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        agregarEmpleado();
    }//GEN-LAST:event_btnAgregarActionPerformed
    /*
    Maneja el clic en el boton "Modificar"
    Delega la operacion al metodo modificarEmpleado()
    */
    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        modificarEmpleado();
    }//GEN-LAST:event_btnModificarActionPerformed
    /*
    Maneja el clic en el boton "Eliminar"
    Delega la operacion al metodo eliminarEmpleado()
    */
    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminarEmpleado();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void jScrollPane1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane1MouseClicked
        
    }//GEN-LAST:event_jScrollPane1MouseClicked
    /*
    Maneja el clic en una fila de la tabla de empleados
    Carga los datos del empleado seleccionado en los campos del formulario y guarda el numero de empleado original 
    para usarlo en modificarEmpleado()
     */
    private void tablaEmpleadosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablaEmpleadosMouseClicked
        int fila = tablaEmpleados.getSelectedRow();
        if (fila >= 0) {
            txtNombre.setText(tablaEmpleados.getValueAt(fila, 0).toString());
            txtCorreo.setText(tablaEmpleados.getValueAt(fila, 1).toString());
            txtNumeroEmpleado.setText(tablaEmpleados.getValueAt(fila, 2).toString());
        
            numeroEmpleadoOriginal = tablaEmpleados.getValueAt(fila, 2).toString();
        }
    }//GEN-LAST:event_tablaEmpleadosMouseClicked

    private void txtNumeroEmpleadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNumeroEmpleadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNumeroEmpleadoActionPerformed
    /*
    Maneja el clic en el boton "Cerrar sesión".
    Muestra un dialogo de confirmacion 
    Si el usuario acepta, cierra la ventana Principal y regresa a la ventana de bienvenida (Inicio)
    */
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        int confirmacion = JOptionPane.showConfirmDialog(this, 
                "¿Seguro que deseas cerrar sesion?", 
                "Cerrar sesion", 
                JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
        this.dispose();                //Cierra Principal
        new Inicio().setVisible(true); //Abre ventana de Inicio
        }
    }//GEN-LAST:event_jButton1ActionPerformed
    /*
    Maneja el clic en el boton "Consultas".
    Abre la ventana de Consultas sin cerrar la ventana actual
    */
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        Consultas ventana = new Consultas();
        ventana.setVisible(true);
    }//GEN-LAST:event_jButton2ActionPerformed
    /*
    Maneja el clic en el boton "Exportar".
    Delega la operacion de exportacion pdf al metodo exportarPDF()
    */
    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        exportarPDF();
    }//GEN-LAST:event_jButton3ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Principal().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tablaEmpleados;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtNumeroEmpleado;
    // End of variables declaration//GEN-END:variables
}
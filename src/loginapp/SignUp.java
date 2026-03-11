/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package loginapp;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
/*
 Registro de nuevos usuarios
 Permite al usuario crear una cuenta ingresando su nombre, correo electronico o numero de telefono, y una contraseña segura
 Incluye validaciones en tiempo real para cada campo y requiere aceptar los terminos y condiciones antes de registrarse
 Al registrarse exitosamente dirije al splash y despues al principal
*/
public class SignUp extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(SignUp.class.getName());
    
    //Constructor
    public SignUp() {
        initComponents();
        setLocationRelativeTo(null);
        CerrarVentana.configurar(this);
        
        //Valida el nombre mientras el usuario escribe
        jTextField1.addKeyListener(new java.awt.event.KeyAdapter() {
        @Override
        public void keyReleased(java.awt.event.KeyEvent evt) {
            validarNombre();
        }
    });

        //Valida el correo o telefono mientras el usuario escribe
        jTextField2.addKeyListener(new java.awt.event.KeyAdapter() {
        @Override
        public void keyReleased(java.awt.event.KeyEvent evt) {
            validarCorreo();
        }
    });

        //Valida la contraseña mientras el usuario escribe
        jPasswordField1.addKeyListener(new java.awt.event.KeyAdapter() {
        @Override
        public void keyReleased(java.awt.event.KeyEvent evt) {
            validarPassword();
        }
    });
    
        //Muestra la contraseña
        togglePassword.addActionListener(e -> {
            if (togglePassword.isSelected()) {
                jPasswordField1.setEchoChar((char) 0);
            } else {
                jPasswordField1.setEchoChar('•');
            }
        });
    }
    
    /*
    Metodos
    Marca el checkbox de terminos y condiciones como aceptado
    */
    public void aceptarTerminos() {
        jCheckBox1.setSelected(true);
    }

    /*
    Valida el campo de nombre en tiempo real
    Solo acepta letras y espacios, con un minimo de 3 y maximo de 40 caracteres
    Muestra un mensaje de error en rojo o de exito en verde
    */
    private void validarNombre() {
        String nombre = jTextField1.getText().trim();

        //Letras y espacios, minimo 3 caracteres
        if (!nombre.matches("^[a-zA-Z ]{3,40}$")) {
            lblNombreMsg.setText("Solo letras");
            lblNombreMsg.setForeground(java.awt.Color.RED);
        } else {
            lblNombreMsg.setText("Nombre valido");
            lblNombreMsg.setForeground(new java.awt.Color(0, 153, 0));
        }
    }
    
    /*
    Valida el campo de correo electronico o numero de telefono en tiempo real
    Si contiene "@" se valida como correo (max. 30 caracteres, formato válido)
    Si no contiene "@" se valida como telefono (exactamente 10 digitos)
    */
    private boolean validarCorreo() {
        String dato = jTextField2.getText().trim();
        if (dato.isEmpty()) {
            lblCorreoMsg.setText("Campo obligatorio");
            lblCorreoMsg.setForeground(java.awt.Color.RED);
            return false;
        }

        //Valida como correo electronico
        if (dato.contains("@")) {
            if (dato.length() > 30) {
                lblCorreoMsg.setText("Maximo 30 caracteres");
                lblCorreoMsg.setForeground(java.awt.Color.RED);
                return false;
            }
            if (!dato.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                lblCorreoMsg.setText("Formato de correo invalido");
                lblCorreoMsg.setForeground(java.awt.Color.RED);
                return false;
            }
            lblCorreoMsg.setText("Correo valido");
            lblCorreoMsg.setForeground(new java.awt.Color(0, 153, 0));
            return true;
        }

        //Valida como numero de telefono
        if (!dato.matches("^[0-9]{10}$")) {
            lblCorreoMsg.setText("Telefono debe tener 10 digitos");
            lblCorreoMsg.setForeground(java.awt.Color.RED);
            return false;
        }
        lblCorreoMsg.setText("Teléfono valido");
        lblCorreoMsg.setForeground(new java.awt.Color(0, 153, 0));
        return true;
    }

    /*
    Valida la contraseña en tiempo real
    Debe tener minimo 8 caracteres, al menos una mayuscula, una minuscula, un numero y un simbolo especial (#@$!%*?&)
    */
    private void validarPassword() {
        String password = new String(jPasswordField1.getPassword());
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[#@$!%*?&]).{8,}$";
        if (!password.matches(regex)) {
            lblPasswordMsg.setText("Min 8 caracteres, mayuscula, minuscula numero y simbolo");
            lblPasswordMsg.setForeground(java.awt.Color.RED);
        } else {
            lblPasswordMsg.setText("Contraseña segura");
            lblPasswordMsg.setForeground(new java.awt.Color(0, 153, 0));
        }
    }
    
    //Valida que la contraseña y su confirmación sean iguales
    private boolean validarRePassword() {
        String password = new String(jPasswordField1.getPassword());
        String rePassword = new String(jPasswordField2.getPassword());
        if (!password.equals(rePassword)) {
            lblRePasswordMsg.setText("Las contraseñas no coinciden");
            lblRePasswordMsg.setForeground(java.awt.Color.RED);
            return false;
        } else {
            lblRePasswordMsg.setText("Coinciden");
            lblRePasswordMsg.setForeground(new java.awt.Color(0,153,0));
            return true;
        }
    }
    
    /*
    Registra al nuevo usuario en la base de datos
    Primero valida que todos los campos esten completos y sean correctos, que el usuario haya aceptado los terminos y condiciones
    Si todo es valido, inserta el usuario en la tabla "usuarios" y dirije al splash y despues al principal
    Si el correo ya esta registrado, muestra un mensaje de error
    */
    private void registrarUsuario() {
        String nombre = jTextField1.getText().trim();
        String correo = jTextField2.getText().trim();
        String password = new String(jPasswordField1.getPassword());
        String rePassword = new String(jPasswordField2.getPassword());
        boolean valido = true;

        //Validar que ningun campo este vacio
        if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty() || rePassword.isEmpty()) {
            lblGeneralMsg.setText("Todos los campos son obligatorios");
            valido = false;
        } else {
            lblGeneralMsg.setText("");
        }
        if (!validarCorreo()) valido = false;
        if (!validarRePassword()) valido = false;

        //Valida que los terminos fueran aceptados
        if (!jCheckBox1.isSelected()) {
            lblGeneralMsg.setText("Debes aceptar los terminos");
            valido = false;
        }
        if (!valido) return;
        String sql = "INSERT INTO usuarios (nombre, correo, password) VALUES (?, ?, ?)";
        try (Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, correo); //Puede ser correo o numero de telefono
            ps.setString(3, password);
            ps.executeUpdate();

            //Registro exitoso manda al splash y despues al principal
            this.dispose();
            PantallaCarga splash = new PantallaCarga(correo); //pasa el correo al splash
            splash.setVisible(true);
        } catch (SQLException e) {
            lblCorreoMsg.setText("Ese correo ya esta registrado");
        }
    }
        
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel2 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jCheckBox1 = new javax.swing.JCheckBox();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jPasswordField1 = new javax.swing.JPasswordField();
        jPasswordField2 = new javax.swing.JPasswordField();
        togglePassword = new javax.swing.JToggleButton();
        lblNombreMsg = new javax.swing.JLabel();
        lblPasswordMsg = new javax.swing.JLabel();
        lblCorreoMsg = new javax.swing.JLabel();
        lblRePasswordMsg = new javax.swing.JLabel();
        lblGeneralMsg = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        setType(java.awt.Window.Type.UTILITY);

        jLabel1.setFont(new java.awt.Font("Arial", 0, 24)); // NOI18N
        jLabel1.setText("Registro");

        jLabel2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel2.setText("Nombre completo:");

        jTextField1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        jLabel3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel3.setText("Correo / Telefono:");

        jTextField2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N

        jLabel4.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel4.setText("Contraseña");

        jLabel5.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel5.setText("Vuelva a escribir la contraseña:");

        jCheckBox1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jCheckBox1.setText("Estoy de acuerdo con el");
        jCheckBox1.addActionListener(this::jCheckBox1ActionPerformed);

        jLabel6.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 102, 255));
        jLabel6.setText("Condiciones de Uso");
        jLabel6.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jLabel6.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel6MouseClicked(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel7.setText("y");

        jLabel8.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 102, 255));
        jLabel8.setText("Política de Privacidad");
        jLabel8.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jLabel8.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel8MouseClicked(evt);
            }
        });

        jButton1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jButton1.setText("Registrarse");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jPasswordField2.setToolTipText("");

        togglePassword.setIcon(new javax.swing.ImageIcon(getClass().getResource("/loginapp/eye_15114615 (1).png"))); // NOI18N
        togglePassword.addActionListener(this::togglePasswordActionPerformed);

        lblNombreMsg.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lblNombreMsg.setForeground(new java.awt.Color(204, 0, 51));

        lblPasswordMsg.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lblPasswordMsg.setForeground(new java.awt.Color(204, 0, 0));

        lblCorreoMsg.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lblCorreoMsg.setForeground(new java.awt.Color(204, 0, 51));

        lblRePasswordMsg.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lblRePasswordMsg.setForeground(new java.awt.Color(204, 0, 51));

        lblGeneralMsg.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        lblGeneralMsg.setForeground(new java.awt.Color(204, 0, 51));

        jButton3.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jButton3.setText("Atras");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1)
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel5)
                            .addComponent(jLabel4)
                            .addComponent(jButton3)
                            .addComponent(jLabel2))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblCorreoMsg, javax.swing.GroupLayout.DEFAULT_SIZE, 348, Short.MAX_VALUE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(lblNombreMsg, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton1, javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(lblRePasswordMsg, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(lblPasswordMsg, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jPasswordField2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 312, Short.MAX_VALUE)
                                        .addComponent(jPasswordField1, javax.swing.GroupLayout.Alignment.LEADING))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(togglePassword, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(lblGeneralMsg, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 313, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jTextField2, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jTextField1, javax.swing.GroupLayout.Alignment.LEADING))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(128, 128, 128)
                        .addComponent(jCheckBox1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel8)))
                .addGap(0, 45, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(56, 56, 56))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(lblNombreMsg, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel2)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblCorreoMsg, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jPasswordField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(togglePassword, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(1, 1, 1)
                .addComponent(lblPasswordMsg, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jPasswordField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addComponent(lblRePasswordMsg, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jCheckBox1)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblGeneralMsg, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        registrarUsuario();
    }//GEN-LAST:event_jButton1ActionPerformed
    /*
    Maneja el clic en el enlace "Terms Of Use"
    Abre una ventana con los terminos y condiciones
    Si el usuario los acepta, el checkbox se marca automaticamente
    */
    private void jLabel6MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel6MouseClicked
        String termsText = "TERMINOS Y CONDICIONES\n\n"
        + "1. El usuario es responsable de su cuenta.\n\n"
        + "2. Toda la informacion debe ser precisa.\n\n"
        + "3. El mal uso puede resultar en suspension.\n\n"
        + "Ultima actualizacion: 2026";

    TérminosYcondiciones terms = new TérminosYcondiciones(this, "Terminos y Condiciones", termsText, true);
    terms.setVisible(true);
    }//GEN-LAST:event_jLabel6MouseClicked
    /*
    Maneja el clic en el enlace "Privacy Policy"
    Abre una ventana con la política de privacidad
    */
    private void jLabel8MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel8MouseClicked
        String privacyText = "POLITICA DE PRIVACIDAD\n\n"
        + "1. Recopilamos informacion basica.\n\n"
        + "2. No compartimos datos con terceros.\n\n"
        + "3. Protegemos su informacion.\n\n"
        + "Ultima actualizacion: 2026";

    TérminosYcondiciones privacy = new TérminosYcondiciones(this, "Politica de Privacidad", privacyText, false);
    privacy.setVisible(true);
    }//GEN-LAST:event_jLabel8MouseClicked
    /**
    Maneja el clic en el boton "Atrás"
    Regresa a la ventana de bienvenida (Inicio) y cierra la ventana actual
    */
    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        Inicio inicio = new Inicio();
        inicio.setVisible(true);
        this.dispose();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void togglePasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_togglePasswordActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_togglePasswordActionPerformed

    private void jCheckBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCheckBox1ActionPerformed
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
        java.awt.EventQueue.invokeLater(() -> new SignUp().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton3;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JPasswordField jPasswordField2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JLabel lblCorreoMsg;
    private javax.swing.JLabel lblGeneralMsg;
    private javax.swing.JLabel lblNombreMsg;
    private javax.swing.JLabel lblPasswordMsg;
    private javax.swing.JLabel lblRePasswordMsg;
    private javax.swing.JToggleButton togglePassword;
    // End of variables declaration//GEN-END:variables
}
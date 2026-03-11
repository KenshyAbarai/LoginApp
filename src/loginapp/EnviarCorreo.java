/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package loginapp;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.*;

/*
Clase utilitaria para el envio de correos electronicos
Utiliza el protocolo SMTP de Gmail con autenticación TLS para enviar la contraseña al usuario cuando solicita recuperarla
El correo remitente esta configurado con una cuenta de Gmail y una contraseña de aplicacion generada desde Google
*/
public class EnviarCorreo {

    
    //Envia un correo electronico con la contraseña del usuario a la direccion de destino indicada
    public static void enviar(String destino, String password) throws Exception {

        //Correo remitente desde el que se envian los mensajes
        //Cambia "TU_CORREO@gmail.com" por tu correo de Gmail desde el que se enviaran los mensajes
        final String remitente = "TU_CORREO@gmail.com";
        
        /*
        Contraseña de aplicacion generada en Google (no es la contraseña normal de Gmail)
        Cambia "TU_CLAVE_DE_APP" por la generada por Google (Ejemplo: abcdwxyzabcdwxyz)
        
        IMPORTANTE: No uses tu contraseña normal de Gmail.
        Debes generar una "Contraseña de aplicacion" en: Google - Cuenta - Seguridad - Verificacion en 2 pasos - Contraseñas de aplicacion
        */
        final String clave = "TU_CLAVE_DE_APP";

        //Configuracion del servidor SMTP de Gmail
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.starttls.required", "true");

        //Crear sesion con autenticacion mediante las credenciales del remitente
        Session session = Session.getInstance(props,
                new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(remitente, clave);
                    }
                });

        //Construir el mensaje de correo
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(remitente));
        message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(destino)
        );

        message.setSubject("Recuperación de contraseña");
        message.setText(
                "Hola,\n\n"
                + "Recibimos una solicitud para recuperar tu contraseña.\n\n"
                + "Tu contraseña es:\n"
                + password + "\n\n"
                + "Si no solicitaste esto, ignora este mensaje.\n\n"
                + "Atentamente,\n"
                + "Equipo de soporte.");
        //Enviar el mensaje
        Transport.send(message);
    }
}


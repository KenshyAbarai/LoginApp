/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package loginapp;
import javax.swing.*;
import java.awt.event.*;

/*
Clase utilitaria para gestionar el cierre controlado de ventanas
Intercepta el evento de cierre de cualquier JFrame de la aplicacion y muestra un dialogo de confirmacion antes de cerrar
Si el usuario confirma, termina completamente la aplicacion
Si cancela, la ventana permanece abierta
*/
public class CerrarVentana {

    /*
    Configura el comportamiento de cierre controlado en un JFrame
    Deshabilita el cierre directo de la ventana (DO_NOTHING_ON_CLOSE)
    y muestra un dialogo de confirmacion, al intentar cerrar 
    Si el usuario acepta, se llama a System.exit(0) para terminar toda la aplicación
     */
    public static void configurar(JFrame frame) {

        //Evitar que la ventana se cierre automaticamente al presionar la X
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        //Agregar listener que intercepta el evento de cierre
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {

                int confirmacion = JOptionPane.showConfirmDialog(
                        frame,
                        "¿Deseas cerrar la aplicacion?",
                        "Salir",
                        JOptionPane.YES_NO_OPTION
                );

                //Solo cerrar si el usuario confirma
                if (confirmacion == JOptionPane.YES_OPTION) {
                    System.exit(0); //Termina completamente la aplicacion
                }
            }
        });
    }
}

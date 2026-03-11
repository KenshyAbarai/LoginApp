/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package loginapp;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
Clase utilitaria para gestionar la conexión a la base de datos MySQL
La base de datos utilizada es "empleado" alojada en localhost.
*/
public class Conexion {

    //URL de conexion a la base de datos MySQL 
    //Solo cambia "TU_BASE_DE_DATOS" por el nombre de tu BD
    private static final String URL = "jdbc:mysql://localhost:3306/TU_BASE_DE_DATOS?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    //Usuario de la base de datos
    //Solo cambia "Tu_USUARIO" por el usuario de tu BD (normalmente es "root")
    private static final String USER = "TU_USUARIO";
    //Contraseña de la base de datos 
    //Solo cambia "TU_CONTRASEÑA" por la que pusiste al instalar MySQL
    private static final String PASSWORD = "TU_CONTRASEÑA";

    //Obtiene una conexion activa a la base de datos MySQL
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /*
    Metodo principal para verificar que la conexion a la base de datos funciona correctamente
    Imprime "Conexion exitosa" si todo esta bien o el mensaje de error en caso contrario
    Solo se usa con fines de prueba durante el desarrollo
    */
    public static void main(String[] args) {
        try {
            Connection con = getConnection();
            System.out.println("Conexion exitosa");
            con.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}


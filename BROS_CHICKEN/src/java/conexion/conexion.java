/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class conexion {

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:sqlserver://localhost;databaseName=brasas_chicken;encrypt=false;";
        String usuario = "sa";
        String contrasena = "dba";

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encuentra el driver JDBC de SQL Server", e);
        }

        return DriverManager.getConnection(url, usuario, contrasena);
    }
}

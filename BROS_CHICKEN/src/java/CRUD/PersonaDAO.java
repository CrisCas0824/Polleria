
package CRUD;

import conexion.conexion;
import entidades.persona;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PersonaDAO {

    public persona iniciarSesion(String correo, String clave) {

        String sql = "SELECT p.idPersona, p.nombre, p.apellido, "
                + "p.correo, p.contrasena, r.codigo AS rolCodigo, "
                + "r.nombre AS rolNombre "
                + "FROM persona p "
                + "INNER JOIN rol r ON p.idRol = r.idRol "
                + "WHERE p.correo = ? AND p.estado = 1";

        try (Connection con = conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String claveGuardada = rs.getString("contrasena");

                    System.out.println("USUARIO ENCONTRADO");
                    System.out.println("CLAVE BD: [" + claveGuardada + "]");
                    System.out.println("CLAVE INGRESADA: [" + clave + "]");

                    if (clave != null && clave.equals(claveGuardada)) {

                        persona per = new persona();
                        per.setIdPersona(rs.getInt("idPersona"));
                        per.setNombre(rs.getString("nombre"));
                        per.setApellido(rs.getString("apellido"));
                        per.setCorreo(rs.getString("correo"));
                        per.setRolCodigo(rs.getString("rolCodigo"));
                        per.setRolNombre(rs.getString("rolNombre"));

                        return per;
                    }

                    System.out.println("LA CONTRASEÑA NO COINCIDE");

                } else {
                    System.out.println("NO SE ENCONTRO EL CORREO");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}

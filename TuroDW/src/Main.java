import javax.swing.*;
import java.sql.Connection;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            Tema.aplicar();

            JPasswordField campo = new JPasswordField(20);

            int opcion = JOptionPane.showConfirmDialog(
                    null,
                    campo,
                    "proyecto_db2 | Contraseña de PostgreSQL",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (opcion != JOptionPane.OK_OPTION) {
                return;
            }

            String clave = new String(campo.getPassword());

            campo.setText("");

            Connection conexion = null;

            try {

                conexion = Conexion.conectar(clave);

                VentanaPrincipal ventana =
                        new VentanaPrincipal(conexion);

                ventana.setVisible(true);

            } catch (Exception e) {

                if (conexion != null) {
                    try {
                        conexion.close();
                    } catch (Exception ex) {
                        System.err.println(ex.getMessage());
                    }
                }

                JOptionPane.showMessageDialog(
                        null,
                        e.getMessage(),
                        "TuroDW | Error de conexión o carga",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Tema {

    public static final Color FONDO = Color.decode("#100B20");
    public static final Color LATERAL = Color.decode("#18102B");
    public static final Color TARJETA = Color.decode("#211735");
    public static final Color SUPERFICIE = Color.decode("#302043");
    public static final Color BORDE = Color.decode("#49365F");

    public static final Color TEXTO = Color.decode("#FAF7FF");
    public static final Color SECUNDARIO = Color.decode("#B5A6CE");

    public static final Color MORADO = Color.decode("#8150D5");
    public static final Color LAVANDA = Color.decode("#C4A5FF");
    public static final Color TURQUESA = Color.decode("#75DDD4");
    public static final Color ROSA = Color.decode("#EFA4CE");
    public static final Color DORADO = Color.decode("#F5C98B");
    public static final Color AZUL = Color.decode("#91B5F5");
    public static final Color LILA = Color.decode("#D5B2F7");
    public static final Color VERDE = Color.decode("#6EE7B7");

    public static final Color[] PALETA = {
            LAVANDA, TURQUESA, ROSA,
            DORADO, AZUL, LILA, VERDE
    };

    public static void aplicar() {

        FlatDarkLaf.setup();

        UIManager.put("defaultFont",
                new Font("Segoe UI", Font.PLAIN, 13));

        UIManager.put("Panel.background", FONDO);
        UIManager.put("Label.foreground", TEXTO);

        UIManager.put("Button.arc", 16);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);

        UIManager.put("Button.background", SUPERFICIE);
        UIManager.put("Button.foreground", TEXTO);

        UIManager.put("ComboBox.background", SUPERFICIE);
        UIManager.put("ComboBox.foreground", TEXTO);

        UIManager.put("TextField.background", SUPERFICIE);
        UIManager.put("TextField.foreground", TEXTO);

        UIManager.put("Table.background", TARJETA);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("Table.selectionBackground", MORADO);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("Table.gridColor", BORDE);
        UIManager.put("Table.rowHeight", 34);

        UIManager.put("TableHeader.background", SUPERFICIE);
        UIManager.put("TableHeader.foreground", LAVANDA);

        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);

        UIManager.put("Component.focusColor", MORADO);
        UIManager.put("Component.borderColor", BORDE);
    }

    public static JLabel etiqueta(
            String texto,
            int tamano,
            Color color,
            int estilo
    ) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(
                new Font("Segoe UI", estilo, tamano)
        );

        etiqueta.setForeground(color);

        return etiqueta;
    }

    public static JButton boton(
            String texto,
            Color fondo,
            Color color
    ) {

        JButton boton = new JButton(texto);

        boton.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        boton.setBackground(fondo);
        boton.setForeground(color);
        boton.setFocusPainted(false);

        boton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        boton.setBorder(
                new EmptyBorder(12, 18, 12, 18)
        );

        return boton;
    }

    public static JPanel panel(Color color) {

        JPanel panel = new JPanel();

        panel.setBackground(color);

        return panel;
    }

    public static JPanel tarjeta() {

        JPanel panel = new PanelRedondeado(TARJETA, 22);

        panel.setBorder(
                new EmptyBorder(18, 18, 18, 18)
        );

        return panel;
    }

    public static class PanelRedondeado extends JPanel {

        private final int radio;

        public PanelRedondeado(Color color, int radio) {

            this.radio = radio;

            setBackground(color);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(getBackground());

            g2.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    radio, radio
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }
}
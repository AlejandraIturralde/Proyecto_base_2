import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.text.Normalizer;
import java.util.Locale;

public class IconosKPI implements Icon {

    private final String tipo;
    private final Color color;

    public IconosKPI(String titulo, Color color) {

        this.tipo = Normalizer.normalize(
                titulo.toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD
        ).replaceAll("\\p{M}", "");

        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return 38;
    }

    @Override
    public int getIconHeight() {
        return 38;
    }

    @Override
    public void paintIcon(
            Component c, Graphics g, int x, int y
    ) {

        Graphics2D p = (Graphics2D) g.create();

        p.translate(x, y);

        p.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        p.setColor(new Color(
                color.getRed(),
                color.getGreen(),
                color.getBlue(),
                35
        ));

        p.fillRoundRect(0, 0, 38, 38, 12, 12);

        p.setColor(color);

        p.setStroke(new BasicStroke(
                1.8f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        p.translate(7, 7);

        if (tipo.contains("calificacion")) {

            Path2D estrella = new Path2D.Double();

            for (int i = 0; i < 10; i++) {

                double angulo = Math.PI * i / 5 - Math.PI / 2;
                double radio = i % 2 == 0 ? 10 : 4.5;

                double px = 12 + Math.cos(angulo) * radio;
                double py = 12 + Math.sin(angulo) * radio;

                if (i == 0) {
                    estrella.moveTo(px, py);
                } else {
                    estrella.lineTo(px, py);
                }
            }

            estrella.closePath();
            p.draw(estrella);

        } else if (tipo.contains("ingreso")
                || tipo.contains("impuesto")
                || tipo.contains("importe")) {

            p.drawRoundRect(2, 5, 20, 15, 5, 5);
            p.drawRoundRect(15, 10, 8, 6, 3, 3);
            p.fillOval(18, 12, 2, 2);

        } else if (tipo.contains("vehiculo")
                || tipo.contains("modelo")
                || tipo.contains("inventario")
                || tipo.contains("marca")) {

            p.drawRoundRect(2, 10, 20, 9, 4, 4);
            p.drawLine(5, 10, 8, 4);
            p.drawLine(8, 4, 16, 4);
            p.drawLine(16, 4, 19, 10);
            p.drawLine(5, 19, 5, 22);
            p.drawLine(19, 19, 19, 22);
            p.fillOval(5, 13, 3, 3);
            p.fillOval(16, 13, 3, 3);

        } else if (tipo.contains("viajero")
                || tipo.contains("anfitrion")
                || tipo.contains("usuario")) {

            p.drawOval(8, 2, 8, 8);
            p.drawArc(3, 11, 18, 15, 0, 180);
            p.drawLine(3, 19, 21, 19);

        } else if (tipo.contains("finalizado")) {

            p.drawOval(2, 2, 20, 20);
            p.drawLine(7, 12, 11, 16);
            p.drawLine(11, 16, 18, 8);

        } else if (tipo.contains("cancelacion")
                || tipo.contains("reclamo")) {

            p.drawOval(2, 2, 20, 20);
            p.drawLine(12, 6, 12, 13);
            p.fillOval(11, 16, 2, 2);

        } else if (tipo.contains("duracion")
                || tipo.contains("anticipacion")) {

            p.drawOval(2, 2, 20, 20);
            p.drawLine(12, 6, 12, 12);
            p.drawLine(12, 12, 17, 15);

        } else if (tipo.contains("resena")) {

            p.drawRoundRect(2, 3, 20, 15, 5, 5);
            p.drawLine(7, 18, 7, 22);
            p.drawLine(7, 22, 12, 18);
            p.drawLine(6, 8, 18, 8);
            p.drawLine(6, 12, 15, 12);

        } else if (tipo.contains("extra")) {

            p.drawRoundRect(3, 3, 18, 18, 5, 5);
            p.drawLine(7, 12, 17, 12);
            p.drawLine(12, 7, 12, 17);

        } else {

            p.drawRoundRect(2, 5, 20, 17, 4, 4);
            p.drawLine(2, 10, 22, 10);
            p.drawLine(7, 2, 7, 8);
            p.drawLine(17, 2, 17, 8);
            p.drawLine(7, 15, 10, 18);
            p.drawLine(10, 18, 17, 13);
        }

        p.dispose();
    }
}
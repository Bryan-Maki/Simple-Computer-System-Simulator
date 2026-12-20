package simulator;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.Icon;
import javax.swing.ImageIcon;

public final class AeroIcons {

    private interface VectorPainter {
        void paint(Graphics2D g2);
    }

    private AeroIcons() {
    }

    public static Image createAppWindowImage(int size) {
        final int s = Math.max(12, size);
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        configureGraphics(g2);
        g2.scale(s / 24.0, s / 24.0);

        g2.setColor(new Color(0x00, 0x00, 0x00, 45));
        g2.fillRoundRect(2, 4, 20, 17, 4, 4);

        g2.setColor(new Color(0xB8, 0x8A, 0x1E));
        for (int i = 0; i < 4; i++) {
            int px = 6 + i * 3;
            g2.fillRect(px, 1, 2, 3);
            g2.fillRect(px, 20, 2, 3);
        }
        for (int i = 0; i < 3; i++) {
            int py = 7 + i * 4;
            g2.fillRect(1, py, 3, 2);
            g2.fillRect(20, py, 3, 2);
        }

        RoundRectangle2D.Float frame = new RoundRectangle2D.Float(3f, 3f, 18f, 18f, 4f, 4f);
        g2.setPaint(new GradientPaint(3, 3, new Color(0xEA, 0xF1, 0xF8), 3, 21, new Color(0x8E, 0xA6, 0xBF)));
        g2.fill(frame);
        g2.setColor(new Color(0x2D, 0x4B, 0x6D));
        g2.setStroke(new BasicStroke(1.1f));
        g2.draw(frame);

        RoundRectangle2D.Float screen = new RoundRectangle2D.Float(5.2f, 5.2f, 13.6f, 13.6f, 2.5f, 2.5f);
        g2.setPaint(new GradientPaint(5, 5, new Color(0x3B, 0xA6, 0xF5), 19, 19, new Color(0x0D, 0x46, 0x89)));
        g2.fill(screen);

        g2.setColor(new Color(0xFF, 0xFF, 0xFF, 90));
        Polygon glass = new Polygon();
        glass.addPoint(5, 5);
        glass.addPoint(19, 5);
        glass.addPoint(19, 10);
        glass.addPoint(5, 13);
        g2.setClip(screen);
        g2.fillPolygon(glass);
        g2.setClip(null);

        RoundRectangle2D.Float core = new RoundRectangle2D.Float(8.5f, 8.5f, 7f, 7f, 2f, 2f);
        g2.setPaint(new GradientPaint(8, 8, new Color(0xB6, 0xF7, 0xC1), 15, 15, new Color(0x1D, 0x9C, 0x46)));
        g2.fill(core);
        g2.setColor(new Color(0xFF, 0xFF, 0xFF, 190));
        g2.setStroke(new BasicStroke(0.9f));
        g2.draw(core);

        g2.setColor(new Color(0x18, 0x3A, 0x5E));
        g2.draw(screen);
        g2.dispose();
        return img;
    }

    public static Icon createAppIcon(int size) {
        return new ImageIcon(createAppWindowImage(size));
    }

    public static Icon createPlayIcon(int size) {
        return buildIcon(size, new VectorPainter() {
            @Override
            public void paint(Graphics2D g2) {
                GeneralPath shadow = new GeneralPath();
                shadow.moveTo(6.0f, 4.2f);
                shadow.lineTo(19.8f, 12.6f);
                shadow.lineTo(6.0f, 21.0f);
                shadow.closePath();
                g2.setColor(new Color(0x00, 0x00, 0x00, 45));
                g2.fill(shadow);

                GeneralPath tri = new GeneralPath();
                tri.moveTo(5.5f, 3.3f);
                tri.lineTo(19.5f, 12.0f);
                tri.lineTo(5.5f, 20.7f);
                tri.closePath();

                g2.setPaint(new GradientPaint(5, 3, new Color(0x9A, 0xFA, 0xA6), 5, 21, new Color(0x12, 0x83, 0x31)));
                g2.fill(tri);

                g2.setClip(tri);
                g2.setPaint(new GradientPaint(5, 3, new Color(0xFF, 0xFF, 0xFF, 175), 5, 12, new Color(0xFF, 0xFF, 0xFF, 20)));
                g2.fillRect(5, 3, 15, 9);
                g2.setClip(null);

                g2.setColor(new Color(0x14, 0x62, 0x28));
                g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(tri);
            }
        });
    }

    public static Icon createStepIcon(int size) {
        return buildIcon(size, new VectorPainter() {
            @Override
            public void paint(Graphics2D g2) {
                GeneralPath arrow = new GeneralPath();
                arrow.moveTo(3.5f, 9.0f);
                arrow.lineTo(10.5f, 9.0f);
                arrow.lineTo(10.5f, 5.0f);
                arrow.lineTo(17.5f, 12.0f);
                arrow.lineTo(10.5f, 19.0f);
                arrow.lineTo(10.5f, 15.0f);
                arrow.lineTo(3.5f, 15.0f);
                arrow.closePath();

                g2.setPaint(new GradientPaint(3, 5, new Color(0xB4, 0xE6, 0xFF), 3, 19, new Color(0x1A, 0x6F, 0xB8)));
                g2.fill(arrow);
                g2.setClip(arrow);
                g2.setPaint(new GradientPaint(3, 5, new Color(0xFF, 0xFF, 0xFF, 180), 3, 12, new Color(0xFF, 0xFF, 0xFF, 25)));
                g2.fillRect(3, 5, 15, 7);
                g2.setClip(null);
                g2.setColor(new Color(0x15, 0x4D, 0x85));
                g2.setStroke(new BasicStroke(1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(arrow);

                RoundRectangle2D.Float bar = new RoundRectangle2D.Float(17.8f, 5.0f, 3.2f, 14.0f, 1.5f, 1.5f);
                g2.setPaint(new GradientPaint(18, 5, new Color(0xC2, 0xEC, 0xFF), 18, 19, new Color(0x1A, 0x6F, 0xB8)));
                g2.fill(bar);
                g2.setColor(new Color(0x15, 0x4D, 0x85));
                g2.draw(bar);
            }
        });
    }

    public static Icon createPauseIcon(int size) {
        return buildIcon(size, new VectorPainter() {
            @Override
            public void paint(Graphics2D g2) {
                RoundRectangle2D.Float left = new RoundRectangle2D.Float(4.5f, 4.0f, 5.5f, 16.0f, 2.2f, 2.2f);
                RoundRectangle2D.Float right = new RoundRectangle2D.Float(14.0f, 4.0f, 5.5f, 16.0f, 2.2f, 2.2f);
                RoundRectangle2D.Float[] bars = new RoundRectangle2D.Float[] { left, right };
                for (int i = 0; i < bars.length; i++) {
                    RoundRectangle2D.Float b = bars[i];
                    g2.setColor(new Color(0x00, 0x00, 0x00, 35));
                    g2.fillRoundRect((int) b.x, (int) b.y + 1, (int) b.width, (int) b.height, 2, 2);
                    g2.setPaint(new GradientPaint(0, 4, new Color(0xFF, 0xDF, 0x7A), 0, 20, new Color(0xCC, 0x78, 0x0C)));
                    g2.fill(b);
                    g2.setClip(b);
                    g2.setPaint(new GradientPaint(0, 4, new Color(0xFF, 0xFF, 0xFF, 165), 0, 12, new Color(0xFF, 0xFF, 0xFF, 15)));
                    g2.fillRect((int) b.x, 4, 6, 8);
                    g2.setClip(null);
                    g2.setColor(new Color(0x8E, 0x4E, 0x04));
                    g2.setStroke(new BasicStroke(1.1f));
                    g2.draw(b);
                }
            }
        });
    }

    public static Icon createResetIcon(int size) {
        return buildIcon(size, new VectorPainter() {
            @Override
            public void paint(Graphics2D g2) {
                Arc2D.Float outer = new Arc2D.Float(4.5f, 4.5f, 15.0f, 15.0f, 125, -295, Arc2D.OPEN);
                g2.setColor(new Color(0x13, 0x49, 0x82));
                g2.setStroke(new BasicStroke(4.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(outer);

                g2.setPaint(new GradientPaint(4, 4, new Color(0x8C, 0xDB, 0xFF), 19, 19, new Color(0x1C, 0x72, 0xC4)));
                g2.setStroke(new BasicStroke(2.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(outer);

                GeneralPath head = new GeneralPath();
                head.moveTo(4.0f, 11.2f);
                head.lineTo(4.2f, 4.2f);
                head.lineTo(10.8f, 6.2f);
                head.closePath();
                g2.setPaint(new GradientPaint(4, 4, new Color(0x9E, 0xE2, 0xFF), 11, 11, new Color(0x1E, 0x76, 0xC8)));
                g2.fill(head);
                g2.setColor(new Color(0x13, 0x49, 0x82));
                g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(head);
            }
        });
    }

    public static Icon createLoadIcon(int size) {
        return buildIcon(size, new VectorPainter() {
            @Override
            public void paint(Graphics2D g2) {
                GeneralPath back = new GeneralPath();
                back.moveTo(2.5f, 5.0f);
                back.lineTo(9.0f, 5.0f);
                back.lineTo(11.0f, 7.2f);
                back.lineTo(20.5f, 7.2f);
                back.lineTo(20.5f, 19.2f);
                back.lineTo(2.5f, 19.2f);
                back.closePath();
                g2.setPaint(new GradientPaint(2, 5, new Color(0xFF, 0xE8, 0x8C), 2, 19, new Color(0xD5, 0x94, 0x16)));
                g2.fill(back);
                g2.setColor(new Color(0x99, 0x67, 0x0A));
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(back);

                RoundRectangle2D.Float doc = new RoundRectangle2D.Float(6.0f, 3.5f, 11.5f, 12.0f, 1.5f, 1.5f);
                g2.setPaint(new GradientPaint(6, 3, Color.WHITE, 6, 15, new Color(0xDC, 0xE7, 0xF4)));
                g2.fill(doc);
                g2.setColor(new Color(0x88, 0x9D, 0xB5));
                g2.draw(doc);
                g2.setColor(new Color(0x52, 0x80, 0xB2));
                g2.drawLine(8, 6, 15, 6);
                g2.drawLine(8, 8, 14, 8);

                GeneralPath front = new GeneralPath();
                front.moveTo(2.5f, 19.2f);
                front.lineTo(4.6f, 10.6f);
                front.lineTo(22.0f, 10.6f);
                front.lineTo(20.0f, 19.2f);
                front.closePath();
                g2.setPaint(new GradientPaint(4, 10, new Color(0xFF, 0xF1, 0xA8), 4, 19, new Color(0xE0, 0x9D, 0x1C)));
                g2.fill(front);
                g2.setClip(front);
                g2.setPaint(new GradientPaint(4, 10, new Color(0xFF, 0xFF, 0xFF, 130), 4, 15, new Color(0xFF, 0xFF, 0xFF, 0)));
                g2.fillRect(2, 10, 20, 5);
                g2.setClip(null);
                g2.setColor(new Color(0x99, 0x67, 0x0A));
                g2.draw(front);
            }
        });
    }

    public static Icon createClearIcon(int size) {
        return buildIcon(size, new VectorPainter() {
            @Override
            public void paint(Graphics2D g2) {
                GeneralPath handle = new GeneralPath();
                handle.moveTo(18.5f, 3.0f);
                handle.lineTo(21.0f, 5.5f);
                handle.lineTo(13.5f, 13.0f);
                handle.lineTo(11.0f, 10.5f);
                handle.closePath();
                g2.setPaint(new GradientPaint(11, 3, new Color(0x8E, 0xC8, 0xF5), 21, 13, new Color(0x2B, 0x6E, 0xAE)));
                g2.fill(handle);
                g2.setColor(new Color(0x1B, 0x4A, 0x7A));
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(handle);

                GeneralPath band = new GeneralPath();
                band.moveTo(10.5f, 9.8f);
                band.lineTo(14.2f, 13.5f);
                band.lineTo(12.6f, 15.1f);
                band.lineTo(8.9f, 11.4f);
                band.closePath();
                g2.setPaint(new GradientPaint(9, 10, new Color(0xF5, 0xF8, 0xFC), 14, 15, new Color(0x95, 0xA6, 0xB8)));
                g2.fill(band);
                g2.setColor(new Color(0x55, 0x66, 0x78));
                g2.draw(band);

                GeneralPath brush = new GeneralPath();
                brush.moveTo(8.8f, 11.4f);
                brush.lineTo(12.7f, 15.2f);
                brush.lineTo(8.5f, 20.5f);
                brush.lineTo(3.2f, 16.2f);
                brush.closePath();
                g2.setPaint(new GradientPaint(4, 11, new Color(0xFF, 0xEA, 0x99), 11, 20, new Color(0xD4, 0x8F, 0x1D)));
                g2.fill(brush);
                g2.setColor(new Color(0x91, 0x5E, 0x0C));
                g2.draw(brush);
            }
        });
    }

    public static Icon createErrorIcon(int size) {
        return buildIcon(size, new VectorPainter() {
            @Override
            public void paint(Graphics2D g2) {
                Ellipse2D.Float orb = new Ellipse2D.Float(2.0f, 2.0f, 20.0f, 20.0f);
                g2.setColor(new Color(0x00, 0x00, 0x00, 40));
                g2.fillOval(2, 3, 20, 20);
                g2.setPaint(new GradientPaint(2, 2, new Color(0xFF, 0x7B, 0x7B), 2, 22, new Color(0xAD, 0x10, 0x10)));
                g2.fill(orb);

                Ellipse2D.Float gloss = new Ellipse2D.Float(4.5f, 3.0f, 15.0f, 8.5f);
                g2.setPaint(new GradientPaint(12, 3, new Color(0xFF, 0xFF, 0xFF, 185), 12, 11, new Color(0xFF, 0xFF, 0xFF, 15)));
                g2.fill(gloss);

                g2.setColor(new Color(0x74, 0x09, 0x09));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(orb);

                g2.setColor(new Color(0x60, 0x08, 0x08, 120));
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(8, 9, 16, 17);
                g2.drawLine(16, 9, 8, 17);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(8, 8, 16, 16);
                g2.drawLine(16, 8, 8, 16);
            }
        });
    }

    public static Icon createOkIcon(int size) {
        return buildIcon(size, new VectorPainter() {
            @Override
            public void paint(Graphics2D g2) {
                Ellipse2D.Float orb = new Ellipse2D.Float(2.0f, 2.0f, 20.0f, 20.0f);
                g2.setColor(new Color(0x00, 0x00, 0x00, 40));
                g2.fillOval(2, 3, 20, 20);
                g2.setPaint(new GradientPaint(2, 2, new Color(0x93, 0xF5, 0xA0), 2, 22, new Color(0x16, 0x82, 0x2F)));
                g2.fill(orb);

                Ellipse2D.Float gloss = new Ellipse2D.Float(4.5f, 3.0f, 15.0f, 8.5f);
                g2.setPaint(new GradientPaint(12, 3, new Color(0xFF, 0xFF, 0xFF, 185), 12, 11, new Color(0xFF, 0xFF, 0xFF, 15)));
                g2.fill(gloss);

                g2.setColor(new Color(0x10, 0x5E, 0x21));
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(orb);

                GeneralPath check = new GeneralPath();
                check.moveTo(7.0f, 12.4f);
                check.lineTo(10.5f, 16.0f);
                check.lineTo(17.2f, 8.5f);

                g2.setColor(new Color(0x0C, 0x4E, 0x1A, 120));
                g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.translate(0, 0.8);
                g2.draw(check);
                g2.translate(0, -0.8);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(check);
            }
        });
    }

    public static Icon createStatusLed(final Color color, int size) {
        final Color base = color != null ? color : new Color(0x70, 0x84, 0x99);
        return buildIcon(size, new VectorPainter() {
            @Override
            public void paint(Graphics2D g2) {
                Ellipse2D.Float bezel = new Ellipse2D.Float(1.5f, 1.5f, 21.0f, 21.0f);
                g2.setPaint(new GradientPaint(2, 2, new Color(0x88, 0x9A, 0xAD), 22, 22, new Color(0xDF, 0xE7, 0xF0)));
                g2.fill(bezel);

                Ellipse2D.Float orb = new Ellipse2D.Float(3.2f, 3.2f, 17.6f, 17.6f);
                Color bright = blend(base, Color.WHITE, 0.55f);
                Color dark = blend(base, Color.BLACK, 0.45f);
                RadialGradientPaint rgp = new RadialGradientPaint(
                        new Point2D.Float(9.5f, 8.5f),
                        12.0f,
                        new float[] { 0.0f, 0.55f, 1.0f },
                        new Color[] { bright, base, dark });
                g2.setPaint(rgp);
                g2.fill(orb);

                Ellipse2D.Float gloss = new Ellipse2D.Float(5.8f, 4.2f, 12.2f, 6.8f);
                g2.setPaint(new GradientPaint(12, 4, new Color(0xFF, 0xFF, 0xFF, 200), 12, 11, new Color(0xFF, 0xFF, 0xFF, 10)));
                g2.fill(gloss);

                g2.setColor(blend(base, Color.BLACK, 0.55f));
                g2.setStroke(new BasicStroke(1.0f));
                g2.draw(orb);
            }
        });
    }

    private static Icon buildIcon(int size, VectorPainter painter) {
        int s = Math.max(8, size);
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        configureGraphics(g2);
        g2.scale(s / 24.0, s / 24.0);
        painter.paint(g2);
        g2.dispose();
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D ig = (Graphics2D) g.create();
                ig.setComposite(AlphaComposite.SrcOver);
                ig.drawImage(img, x, y, null);
                ig.dispose();
            }

            @Override
            public int getIconWidth() {
                return s;
            }

            @Override
            public int getIconHeight() {
                return s;
            }
        };
    }

    private static void configureGraphics(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private static Color blend(Color a, Color b, float ratio) {
        float inv = 1.0f - ratio;
        int r = Math.min(255, Math.max(0, Math.round(a.getRed() * inv + b.getRed() * ratio)));
        int g = Math.min(255, Math.max(0, Math.round(a.getGreen() * inv + b.getGreen() * ratio)));
        int bl = Math.min(255, Math.max(0, Math.round(a.getBlue() * inv + b.getBlue() * ratio)));
        return new Color(r, g, bl);
    }
}

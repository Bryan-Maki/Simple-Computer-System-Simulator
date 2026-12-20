package simulator;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.Timer;

public class AeroProgressBar extends JComponent {

    private static final long serialVersionUID = 1L;
    private int current;
    private int total;
    private boolean running;
    private boolean faulted;
    private String statusText;
    private float sheenOffset;
    private final Timer animationTimer;

    public AeroProgressBar() {
        this.statusText = "0 / 0";
        setPreferredSize(new Dimension(170, 22));
        setMinimumSize(new Dimension(110, 20));
        setOpaque(false);
        this.animationTimer = new Timer(35, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sheenOffset += 0.045f;
                if (sheenOffset > 1.4f) {
                    sheenOffset = -0.4f;
                }
                repaint();
            }
        });
    }

    public void setProgress(int current, int total) {
        this.current = Math.max(0, current);
        this.total = Math.max(0, total);
        repaint();
    }

    public void setRunning(boolean running) {
        this.running = running;
        if (running) {
            if (!animationTimer.isRunning()) {
                sheenOffset = -0.35f;
                animationTimer.start();
            }
        } else {
            animationTimer.stop();
        }
        repaint();
    }

    public void setFaulted(boolean faulted) {
        this.faulted = faulted;
        if (faulted) {
            this.running = false;
            animationTimer.stop();
        }
        repaint();
    }

    public void setStatusText(String text) {
        this.statusText = text != null ? text : "";
        repaint();
    }

    public void stopAnimation() {
        this.running = false;
        animationTimer.stop();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int split = Math.max(1, h / 2);

        RoundRectangle2D.Float track = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1.0f, h - 1.0f, 6.0f, 6.0f);
        g2.setClip(track);
        g2.setPaint(new GradientPaint(0, 0, new Color(0xDC, 0xE2, 0xEA), 0, h, new Color(0xF6, 0xF8, 0xFB)));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(0xC2, 0xCB, 0xD6));
        g2.drawLine(1, 1, w - 2, 1);

        double ratio = 0.0;
        if (total > 0) {
            ratio = Math.min(1.0, Math.max(0.0, (double) current / (double) total));
        } else if (running || faulted) {
            ratio = 1.0;
        }

        int fillWidth = (int) Math.round((w - 2) * ratio);
        if (fillWidth > 0) {
            g2.setClip(new RoundRectangle2D.Float(1.0f, 1.0f, fillWidth, h - 2.0f, 5.0f, 5.0f));
            if (faulted) {
                g2.setPaint(new GradientPaint(0, 1, new Color(0xFF, 0xB3, 0xB3), 0, split, new Color(0xE8, 0x4E, 0x4E)));
                g2.fillRect(1, 1, fillWidth, split - 1);
                g2.setPaint(new GradientPaint(0, split, new Color(0xC4, 0x1E, 0x1E), 0, h - 1, new Color(0xDE, 0x38, 0x38)));
                g2.fillRect(1, split, fillWidth, h - split - 1);
                g2.setColor(new Color(0xFF, 0xA8, 0xA8, 120));
                g2.drawRect(1, 1, fillWidth - 1, h - 3);
            } else {
                g2.setPaint(new GradientPaint(0, 1, new Color(0xAC, 0xF5, 0xB8), 0, split, new Color(0x52, 0xDF, 0x67)));
                g2.fillRect(1, 1, fillWidth, split - 1);
                g2.setPaint(new GradientPaint(0, split, new Color(0x0E, 0xB7, 0x32), 0, h - 1, new Color(0x28, 0xCD, 0x4A)));
                g2.fillRect(1, split, fillWidth, h - split - 1);
                g2.setColor(new Color(0x8E, 0xF7, 0x9F, 130));
                g2.drawRect(1, 1, fillWidth - 1, h - 3);

                if (running) {
                    int bandWidth = Math.max(28, fillWidth / 2);
                    int bandCenter = (int) (sheenOffset * fillWidth);
                    int bandStart = bandCenter - bandWidth / 2;
                    g2.setPaint(new GradientPaint(
                            bandStart, 0, new Color(0xFF, 0xFF, 0xFF, 0),
                            bandCenter, 0, new Color(0xFF, 0xFF, 0xFF, 165)));
                    g2.fillRect(bandStart, 1, bandWidth / 2, h - 2);
                    g2.setPaint(new GradientPaint(
                            bandCenter, 0, new Color(0xFF, 0xFF, 0xFF, 165),
                            bandStart + bandWidth, 0, new Color(0xFF, 0xFF, 0xFF, 0)));
                    g2.fillRect(bandCenter, 1, bandWidth - bandWidth / 2, h - 2);
                }
            }
        }

        g2.setClip(null);
        g2.setColor(new Color(0xFF, 0xFF, 0xFF, 150));
        g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3.0f, h - 3.0f, 4.0f, 4.0f));
        g2.setColor(faulted ? new Color(0xA6, 0x30, 0x30) : new Color(0x8E, 0x9E, 0xB0));
        g2.draw(track);

        if (statusText != null && !statusText.isEmpty()) {
            Font textFont = AeroStyle.UI_FONT_BOLD.deriveFont(11.0f);
            g2.setFont(textFont);
            FontMetrics fm = g2.getFontMetrics();
            String drawText = statusText;
            int maxW = Math.max(12, w - 12);
            if (fm.stringWidth(drawText) > maxW) {
                while (drawText.length() > 3 && fm.stringWidth(drawText + "...") > maxW) {
                    drawText = drawText.substring(0, drawText.length() - 1);
                }
                drawText = drawText + "...";
            }
            int tx = (w - fm.stringWidth(drawText)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 195));
            g2.drawString(drawText, tx - 1, ty);
            g2.drawString(drawText, tx + 1, ty);
            g2.drawString(drawText, tx, ty - 1);
            g2.drawString(drawText, tx, ty + 1);
            g2.setColor(faulted ? new Color(0x5B, 0x0B, 0x0B) : new Color(0x16, 0x26, 0x38));
            g2.drawString(drawText, tx, ty);
        }
        g2.dispose();
    }
}

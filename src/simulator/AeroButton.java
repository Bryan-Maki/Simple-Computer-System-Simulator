package simulator;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.JButton;

public class AeroButton extends JButton {

    private static final long serialVersionUID = 1L;
    private Color accentColor;
    private boolean hovered;

    public AeroButton(String text) {
        this(text, null);
    }

    public AeroButton(String text, Icon icon) {
        super(text, icon);
        setFont(AeroStyle.UI_FONT);
        setForeground(AeroStyle.TEXT_PRIMARY);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setIconTextGap(6);
        setMargin(new Insets(4, 11, 4, 11));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setAccentColor(Color accent) {
        this.accentColor = accent;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int split = Math.max(1, h / 2);
        ButtonModel model = getModel();
        boolean pressed = isEnabled() && model.isArmed() && model.isPressed();
        boolean over = isEnabled() && (hovered || model.isRollover());

        Color topStart;
        Color topEnd;
        Color botStart;
        Color botEnd;
        Color borderColor;
        Color innerHighlight;

        if (!isEnabled()) {
            topStart = new Color(0xF6, 0xF8, 0xFA);
            topEnd = new Color(0xED, 0xF0, 0xF4);
            botStart = new Color(0xE4, 0xE8, 0xED);
            botEnd = new Color(0xEA, 0xEE, 0xF2);
            borderColor = new Color(0xC2, 0xCB, 0xD6);
            innerHighlight = new Color(0xFF, 0xFF, 0xFF, 140);
        } else if (pressed) {
            topStart = new Color(0xCC, 0xE4, 0xF7);
            topEnd = new Color(0xB3, 0xD8, 0xF4);
            botStart = new Color(0x95, 0xC6, 0xEE);
            botEnd = new Color(0xAE, 0xD5, 0xF5);
            borderColor = new Color(0x2C, 0x62, 0x8B);
            innerHighlight = new Color(0x7C, 0xAE, 0xD4, 150);
        } else if (over) {
            topStart = new Color(0xEE, 0xF8, 0xFF);
            topEnd = new Color(0xD8, 0xEE, 0xFC);
            botStart = new Color(0xBC, 0xE1, 0xFA);
            botEnd = new Color(0xD4, 0xEC, 0xFC);
            borderColor = new Color(0x3C, 0x7F, 0xB1);
            innerHighlight = new Color(0xFF, 0xFF, 0xFF, 230);
        } else {
            topStart = new Color(0xF8, 0xFA, 0xFD);
            topEnd = new Color(0xEA, 0xEF, 0xF6);
            botStart = new Color(0xDB, 0xE2, 0xEC);
            botEnd = new Color(0xE8, 0xEE, 0xF5);
            borderColor = new Color(0x8E, 0x9C, 0xAE);
            innerHighlight = new Color(0xFF, 0xFF, 0xFF, 215);
        }

        if (isEnabled() && accentColor != null) {
            float fillMix = pressed ? 0.28f : (over ? 0.24f : 0.14f);
            float borderMix = over || pressed ? 0.45f : 0.35f;
            topStart = blend(topStart, accentColor, fillMix * 0.7f);
            topEnd = blend(topEnd, accentColor, fillMix);
            botStart = blend(botStart, accentColor, fillMix * 1.1f);
            botEnd = blend(botEnd, accentColor, fillMix * 0.85f);
            borderColor = blend(borderColor, accentColor, borderMix);
        }

        RoundRectangle2D.Float outerShape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1.0f, h - 1.0f, 6.0f, 6.0f);
        g2.setClip(outerShape);
        g2.setPaint(new GradientPaint(0, 0, topStart, 0, split, topEnd));
        g2.fillRect(0, 0, w, split);
        g2.setPaint(new GradientPaint(0, split, botStart, 0, h, botEnd));
        g2.fillRect(0, split, w, h - split);

        if (over && !pressed) {
            Color glow = accentColor != null
                    ? new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 45)
                    : new Color(0x70, 0xC6, 0xFF, 55);
            g2.setColor(glow);
            g2.fillRect(1, 1, w - 2, h - 2);
        }

        g2.setClip(null);
        g2.setColor(innerHighlight);
        g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3.0f, h - 3.0f, 4.0f, 4.0f));
        g2.setColor(borderColor);
        g2.draw(outerShape);

        g2.dispose();

        setForeground(isEnabled() ? AeroStyle.TEXT_PRIMARY : new Color(0x88, 0x94, 0xA2));
        if (pressed) {
            Graphics2D pg = (Graphics2D) g.create();
            pg.translate(0, 1);
            super.paintComponent(pg);
            pg.dispose();
        } else {
            super.paintComponent(g);
        }
    }

    private static Color blend(Color base, Color tint, float ratio) {
        float clamped = Math.max(0.0f, Math.min(1.0f, ratio));
        float inv = 1.0f - clamped;
        int r = Math.min(255, Math.max(0, Math.round(base.getRed() * inv + tint.getRed() * clamped)));
        int g = Math.min(255, Math.max(0, Math.round(base.getGreen() * inv + tint.getGreen() * clamped)));
        int b = Math.min(255, Math.max(0, Math.round(base.getBlue() * inv + tint.getBlue() * clamped)));
        return new Color(r, g, b);
    }
}

package simulator;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class AeroWindowFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final int BORDER_INSET = 7;
    private static final int TITLE_HEIGHT = 30;
    private static final int MIN_BTN_W = 28;
    private static final int MAX_BTN_W = 28;
    private static final int CLOSE_BTN_W = 46;
    private static final int CAPTION_H = 21;
    private static final int CAPTION_RIGHT_PAD = 8;

    private final AeroGlassPane glassPane;
    private final JPanel clientPanel;
    private Runnable closeHandler;
    private boolean translucentSupported;
    private boolean maximizedState;
    private Rectangle restoredBounds;
    private int hoveredButton;
    private int pressedButton;

    public AeroWindowFrame(String title, Image windowIcon) {
        super(title != null ? title : "");
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        if (windowIcon != null) {
            setIconImage(windowIcon);
        }

        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        translucentSupported = gd != null && gd.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
        if (translucentSupported) {
            try {
                setBackground(new Color(0, 0, 0, 0));
            } catch (Exception ex) {
                translucentSupported = false;
            }
        }

        clientPanel = new JPanel(new BorderLayout());
        clientPanel.setBackground(AeroStyle.CLIENT_BG);
        clientPanel.setOpaque(true);

        glassPane = new AeroGlassPane();
        glassPane.setLayout(new BorderLayout());
        glassPane.setBorder(BorderFactory.createEmptyBorder(TITLE_HEIGHT, BORDER_INSET, BORDER_INSET, BORDER_INSET));
        glassPane.add(clientPanel, BorderLayout.CENTER);
        setContentPane(glassPane);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                glassPane.repaint();
            }

            @Override
            public void windowDeactivated(WindowEvent e) {
                glassPane.repaint();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                triggerClose();
            }
        });

        FrameMouseController controller = new FrameMouseController();
        glassPane.addMouseListener(controller);
        glassPane.addMouseMotionListener(controller);
    }

    public JPanel getClientPanel() {
        return clientPanel;
    }

    public void setCloseHandler(Runnable onClose) {
        this.closeHandler = onClose;
    }

    @Override
    public void setTitle(String title) {
        super.setTitle(title);
        if (glassPane != null) {
            glassPane.repaint();
        }
    }

    @Override
    public void setIconImage(Image image) {
        super.setIconImage(image);
        if (glassPane != null) {
            glassPane.repaint();
        }
    }

    private void triggerClose() {
        if (closeHandler != null) {
            closeHandler.run();
        } else {
            dispose();
        }
    }

    private void toggleMaximize() {
        if (maximizedState) {
            maximizedState = false;
            if (restoredBounds != null) {
                setBounds(restoredBounds);
            }
        } else {
            restoredBounds = getBounds();
            Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            maximizedState = true;
            setBounds(maxBounds);
        }
        glassPane.repaint();
    }

    private Rectangle getCloseRect(int w) {
        int x = w - CAPTION_RIGHT_PAD - CLOSE_BTN_W;
        return new Rectangle(x, 1, CLOSE_BTN_W, CAPTION_H);
    }

    private Rectangle getMaxRect(int w) {
        int x = w - CAPTION_RIGHT_PAD - CLOSE_BTN_W - MAX_BTN_W;
        return new Rectangle(x, 1, MAX_BTN_W, CAPTION_H);
    }

    private Rectangle getMinRect(int w) {
        int x = w - CAPTION_RIGHT_PAD - CLOSE_BTN_W - MAX_BTN_W - MIN_BTN_W;
        return new Rectangle(x, 1, MIN_BTN_W, CAPTION_H);
    }

    private int hitTestButton(Point p) {
        int w = glassPane.getWidth();
        if (getMinRect(w).contains(p)) {
            return 1;
        }
        if (getMaxRect(w).contains(p)) {
            return 2;
        }
        if (getCloseRect(w).contains(p)) {
            return 3;
        }
        return 0;
    }

    private final class AeroGlassPane extends JPanel {
        private static final long serialVersionUID = 1L;

        AeroGlassPane() {
            setOpaque(!translucentSupported);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            boolean active = isActive();

            if (!translucentSupported) {
                g2.setColor(new Color(0xC2, 0xD4, 0xE7));
                g2.fillRect(0, 0, w, h);
            }

            RoundRectangle2D.Float outerFrame = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1.0f, h - 1.0f, 14.0f, 14.0f);
            g2.setClip(outerFrame);

            Color glassTop = active
                    ? new Color(0xA6, 0xCB, 0xEE, translucentSupported ? 226 : 255)
                    : new Color(0xD3, 0xE1, 0xEE, translucentSupported ? 215 : 255);
            Color glassMid = active
                    ? new Color(0xD5, 0xE7, 0xF8, translucentSupported ? 218 : 255)
                    : new Color(0xE6, 0xEE, 0xF6, translucentSupported ? 208 : 255);
            Color glassBot = active
                    ? new Color(0x9C, 0xC2, 0xE7, translucentSupported ? 224 : 255)
                    : new Color(0xCC, 0xDB, 0xEA, translucentSupported ? 214 : 255);

            int midY = Math.min(h / 2, 160);
            g2.setPaint(new GradientPaint(0, 0, glassTop, 0, midY, glassMid));
            g2.fillRect(0, 0, w, midY);
            g2.setPaint(new GradientPaint(0, midY, glassMid, 0, h, glassBot));
            g2.fillRect(0, midY, w, h - midY);

            g2.setPaint(new GradientPaint(0, 0, new Color(0xFF, 0xFF, 0xFF, active ? 130 : 85), 0, 14, new Color(0xFF, 0xFF, 0xFF, 12)));
            g2.fillRect(0, 0, w, 14);

            g2.setClip(null);

            g2.setColor(new Color(0xFF, 0xFF, 0xFF, active ? 200 : 150));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3.0f, h - 3.0f, 12.0f, 12.0f));
            g2.setColor(active ? new Color(0x2D, 0x4E, 0x70, 225) : new Color(0x6D, 0x82, 0x99, 200));
            g2.draw(outerFrame);

            int cx = BORDER_INSET - 1;
            int cy = TITLE_HEIGHT - 1;
            int cw = w - BORDER_INSET * 2 + 1;
            int ch = h - TITLE_HEIGHT - BORDER_INSET + 1;
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 190));
            g2.drawRect(cx - 1, cy - 1, cw + 2, ch + 2);
            g2.setColor(new Color(0x66, 0x82, 0x9E, 215));
            g2.drawRect(cx, cy, cw, ch);

            int titleX = 10;
            Image icon = getIconImage();
            if (icon != null) {
                g2.drawImage(icon, titleX, 6, 18, 18, null);
                titleX += 24;
            }

            String title = getTitle();
            if (title != null && !title.isEmpty()) {
                g2.setFont(AeroStyle.TITLE_FONT);
                FontMetrics fm = g2.getFontMetrics();
                int minBtnLeft = getMinRect(w).x - 10;
                int maxTitleW = Math.max(20, minBtnLeft - titleX);
                String displayTitle = title;
                if (fm.stringWidth(displayTitle) > maxTitleW) {
                    while (displayTitle.length() > 3 && fm.stringWidth(displayTitle + "...") > maxTitleW) {
                        displayTitle = displayTitle.substring(0, displayTitle.length() - 1);
                    }
                    displayTitle = displayTitle + "...";
                }
                int textY = (TITLE_HEIGHT - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(new Color(0xFF, 0xFF, 0xFF, 115));
                g2.drawString(displayTitle, titleX - 1, textY - 1);
                g2.drawString(displayTitle, titleX + 1, textY - 1);
                g2.drawString(displayTitle, titleX - 1, textY + 1);
                g2.drawString(displayTitle, titleX + 1, textY + 1);
                g2.setColor(new Color(0xFF, 0xFF, 0xFF, 200));
                g2.drawString(displayTitle, titleX - 1, textY);
                g2.drawString(displayTitle, titleX + 1, textY);
                g2.drawString(displayTitle, titleX, textY - 1);
                g2.drawString(displayTitle, titleX, textY + 1);
                g2.setColor(active ? new Color(0x0B, 0x1B, 0x2B) : new Color(0x47, 0x5A, 0x6E));
                g2.drawString(displayTitle, titleX, textY);
            }

            paintCaptionCapsule(g2, w, active);
            g2.dispose();
        }

        private void paintCaptionCapsule(Graphics2D g2, int frameWidth, boolean active) {
            Rectangle minR = getMinRect(frameWidth);
            Rectangle maxR = getMaxRect(frameWidth);
            Rectangle closeR = getCloseRect(frameWidth);

            int capX = minR.x;
            int capY = 1;
            int capW = MIN_BTN_W + MAX_BTN_W + CLOSE_BTN_W;
            int capH = CAPTION_H;

            if (hoveredButton == 3 || pressedButton == 3) {
                float cx = closeR.x + closeR.width / 2.0f;
                float cy = closeR.y + closeR.height / 2.0f;
                RadialGradientPaint aura = new RadialGradientPaint(
                        new Point2D.Float(cx, cy),
                        34.0f,
                        new float[] { 0.0f, 0.55f, 1.0f },
                        new Color[] {
                            new Color(0xFF, 0x45, 0x30, 145),
                            new Color(0xF0, 0x20, 0x10, 60),
                            new Color(0xE0, 0x10, 0x00, 0)
                        });
                g2.setPaint(aura);
                g2.fillRect(closeR.x - 18, 0, closeR.width + 36, capH + 14);
            } else if (hoveredButton == 1 || hoveredButton == 2 || pressedButton == 1 || pressedButton == 2) {
                Rectangle targetR = (hoveredButton == 1 || pressedButton == 1) ? minR : maxR;
                float cx = targetR.x + targetR.width / 2.0f;
                float cy = targetR.y + targetR.height / 2.0f;
                RadialGradientPaint iceAura = new RadialGradientPaint(
                        new Point2D.Float(cx, cy),
                        24.0f,
                        new float[] { 0.0f, 1.0f },
                        new Color[] {
                            new Color(0x70, 0xCE, 0xFF, 115),
                            new Color(0x70, 0xCE, 0xFF, 0)
                        });
                g2.setPaint(iceAura);
                g2.fillRect(targetR.x - 12, 0, targetR.width + 24, capH + 10);
            }

            RoundRectangle2D.Float capsuleShape = new RoundRectangle2D.Float(capX, capY - 4, capW, capH + 4, 6.0f, 6.0f);
            g2.setClip(capsuleShape);
            g2.clipRect(capX, capY, capW, capH);

            paintCaptionSegment(g2, minR, 1, active);
            paintCaptionSegment(g2, maxR, 2, active);
            paintCaptionSegment(g2, closeR, 3, active);

            g2.setColor(new Color(0x4A, 0x62, 0x7A, 195));
            g2.drawLine(maxR.x, capY, maxR.x, capY + capH);
            g2.drawLine(closeR.x, capY, closeR.x, capY + capH);
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 120));
            g2.drawLine(maxR.x + 1, capY, maxR.x + 1, capY + capH - 2);
            g2.drawLine(closeR.x + 1, capY, closeR.x + 1, capY + capH - 2);

            g2.setClip(null);
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 140));
            g2.draw(new RoundRectangle2D.Float(capX + 1, capY - 4, capW - 2, capH + 3, 5.0f, 5.0f));
            g2.setColor(new Color(0x3B, 0x52, 0x6B, 210));
            g2.draw(new RoundRectangle2D.Float(capX, capY - 4, capW, capH + 4, 6.0f, 6.0f));

            paintMinGlyph(g2, minR);
            paintMaxGlyph(g2, maxR);
            paintCloseGlyph(g2, closeR);
        }

        private void paintCaptionSegment(Graphics2D g2, Rectangle r, int buttonId, boolean active) {
            boolean isClose = (buttonId == 3);
            boolean isHovered = (hoveredButton == buttonId);
            boolean isPressed = (pressedButton == buttonId);
            int split = r.y + r.height / 2;

            Color c1;
            Color c2;
            Color c3;
            Color c4;

            if (isClose) {
                if (isPressed) {
                    c1 = new Color(0xE0, 0x6C, 0x60);
                    c2 = new Color(0xC2, 0x35, 0x28);
                    c3 = new Color(0x94, 0x11, 0x06);
                    c4 = new Color(0xAD, 0x22, 0x14);
                } else if (isHovered) {
                    c1 = new Color(0xFF, 0xA8, 0x9C);
                    c2 = new Color(0xF6, 0x64, 0x52);
                    c3 = new Color(0xD8, 0x1F, 0x0E);
                    c4 = new Color(0xED, 0x45, 0x32);
                } else if (active) {
                    c1 = new Color(0xF3, 0xAA, 0xA0, 225);
                    c2 = new Color(0xE2, 0x7A, 0x6E, 225);
                    c3 = new Color(0xC4, 0x42, 0x34, 225);
                    c4 = new Color(0xD4, 0x5C, 0x4E, 225);
                } else {
                    c1 = new Color(0xD8, 0xE2, 0xEC, 170);
                    c2 = new Color(0xC5, 0xD2, 0xE0, 170);
                    c3 = new Color(0xB4, 0xC4, 0xD5, 170);
                    c4 = new Color(0xC2, 0xD0, 0xDF, 170);
                }
            } else {
                if (isPressed) {
                    c1 = new Color(0x9D, 0xCF, 0xF2);
                    c2 = new Color(0x75, 0xB8, 0xE8);
                    c3 = new Color(0x3D, 0x8E, 0xCA);
                    c4 = new Color(0x5E, 0xAA, 0xE0);
                } else if (isHovered) {
                    c1 = new Color(0xE8, 0xF6, 0xFF);
                    c2 = new Color(0xB8, 0xE2, 0xFC);
                    c3 = new Color(0x5E, 0xB9, 0xF2);
                    c4 = new Color(0x8E, 0xD2, 0xFA);
                } else if (active) {
                    c1 = new Color(0xE8, 0xF1, 0xFA, 185);
                    c2 = new Color(0xCB, 0xDD, 0xEE, 185);
                    c3 = new Color(0xA6, 0xC1, 0xDC, 185);
                    c4 = new Color(0xBD, 0xD3, 0xE8, 185);
                } else {
                    c1 = new Color(0xDF, 0xE7, 0xF0, 145);
                    c2 = new Color(0xCD, 0xD8, 0xE4, 145);
                    c3 = new Color(0xBC, 0xC9, 0xD8, 145);
                    c4 = new Color(0xCA, 0xD5, 0xE2, 145);
                }
            }

            g2.setPaint(new GradientPaint(0, r.y, c1, 0, split, c2));
            g2.fillRect(r.x, r.y, r.width, split - r.y);
            g2.setPaint(new GradientPaint(0, split, c3, 0, r.y + r.height, c4));
            g2.fillRect(r.x, split, r.width, r.y + r.height - split);
        }

        private void paintMinGlyph(Graphics2D g2, Rectangle r) {
            int gx = r.x + (r.width - 10) / 2;
            int gy = r.y + r.height - 7;
            g2.setColor(new Color(0x28, 0x3C, 0x50, 185));
            g2.fillRect(gx - 1, gy - 1, 12, 5);
            g2.setColor(Color.WHITE);
            g2.fillRect(gx, gy, 10, 3);
        }

        private void paintMaxGlyph(Graphics2D g2, Rectangle r) {
            int gx = r.x + (r.width - 10) / 2;
            int gy = r.y + (r.height - 9) / 2;
            if (maximizedState) {
                g2.setColor(new Color(0x28, 0x3C, 0x50, 185));
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRect(gx + 3, gy, 7, 6);
                g2.drawRect(gx, gy + 3, 7, 6);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawRect(gx + 3, gy, 7, 6);
                g2.drawRect(gx, gy + 3, 7, 6);
            } else {
                g2.setColor(new Color(0x28, 0x3C, 0x50, 185));
                g2.setStroke(new BasicStroke(2.6f));
                g2.drawRect(gx, gy, 10, 8);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRect(gx, gy, 10, 8);
                g2.drawLine(gx, gy + 1, gx + 10, gy + 1);
            }
        }

        private void paintCloseGlyph(Graphics2D g2, Rectangle r) {
            int cx = r.x + r.width / 2;
            int cy = r.y + r.height / 2;
            g2.setColor(new Color(0x36, 0x16, 0x14, 195));
            g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - 4, cy - 3, cx + 4, cy + 4);
            g2.drawLine(cx + 4, cy - 3, cx - 4, cy + 4);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - 4, cy - 4, cx + 4, cy + 3);
            g2.drawLine(cx + 4, cy - 4, cx - 4, cy + 3);
        }
    }

    private final class FrameMouseController extends MouseAdapter {
        private static final int EDGE_NONE = 0;
        private static final int EDGE_N = 1;
        private static final int EDGE_S = 2;
        private static final int EDGE_W = 4;
        private static final int EDGE_E = 8;

        private Point dragStartScreen;
        private Rectangle startBounds;
        private int resizeMask;
        private boolean draggingTitle;

        private int computeResizeMask(Point p) {
            if (maximizedState) {
                return EDGE_NONE;
            }
            int w = glassPane.getWidth();
            int h = glassPane.getHeight();
            int margin = 6;
            int mask = EDGE_NONE;
            if (p.y < margin) {
                mask |= EDGE_N;
            } else if (p.y >= h - margin) {
                mask |= EDGE_S;
            }
            if (p.x < margin) {
                mask |= EDGE_W;
            } else if (p.x >= w - margin) {
                mask |= EDGE_E;
            }
            return mask;
        }

        private Cursor cursorForMask(int mask) {
            switch (mask) {
                case EDGE_N:
                    return Cursor.getPredefinedCursor(Cursor.N_RESIZE_CURSOR);
                case EDGE_S:
                    return Cursor.getPredefinedCursor(Cursor.S_RESIZE_CURSOR);
                case EDGE_W:
                    return Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR);
                case EDGE_E:
                    return Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR);
                case EDGE_N | EDGE_W:
                    return Cursor.getPredefinedCursor(Cursor.NW_RESIZE_CURSOR);
                case EDGE_N | EDGE_E:
                    return Cursor.getPredefinedCursor(Cursor.NE_RESIZE_CURSOR);
                case EDGE_S | EDGE_W:
                    return Cursor.getPredefinedCursor(Cursor.SW_RESIZE_CURSOR);
                case EDGE_S | EDGE_E:
                    return Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR);
                default:
                    return Cursor.getDefaultCursor();
            }
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            Point p = e.getPoint();
            int hit = hitTestButton(p);
            if (hit != hoveredButton) {
                hoveredButton = hit;
                glassPane.repaint();
            }
            if (hit != 0) {
                glassPane.setCursor(Cursor.getDefaultCursor());
            } else {
                glassPane.setCursor(cursorForMask(computeResizeMask(p)));
            }
        }

        @Override
        public void mouseExited(MouseEvent e) {
            if (hoveredButton != 0) {
                hoveredButton = 0;
                glassPane.repaint();
            }
            glassPane.setCursor(Cursor.getDefaultCursor());
        }

        @Override
        public void mousePressed(MouseEvent e) {
            if (e.getButton() != MouseEvent.BUTTON1) {
                return;
            }
            Point p = e.getPoint();
            int hit = hitTestButton(p);
            if (hit != 0) {
                pressedButton = hit;
                glassPane.repaint();
                return;
            }
            resizeMask = computeResizeMask(p);
            dragStartScreen = e.getLocationOnScreen();
            startBounds = getBounds();
            draggingTitle = (resizeMask == EDGE_NONE && p.y < TITLE_HEIGHT);
            if (draggingTitle && e.getClickCount() == 2) {
                draggingTitle = false;
                toggleMaximize();
            }
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            if (dragStartScreen == null || startBounds == null) {
                return;
            }
            Point now = e.getLocationOnScreen();
            int dx = now.x - dragStartScreen.x;
            int dy = now.y - dragStartScreen.y;

            if (draggingTitle) {
                if (maximizedState && (Math.abs(dx) > 4 || Math.abs(dy) > 4)) {
                    maximizedState = false;
                    if (restoredBounds != null) {
                        int rw = restoredBounds.width;
                        int rh = restoredBounds.height;
                        int newX = now.x - rw / 2;
                        int newY = now.y - 14;
                        startBounds = new Rectangle(newX, newY, rw, rh);
                        dragStartScreen = now;
                        setBounds(startBounds);
                    }
                    return;
                }
                if (!maximizedState) {
                    setLocation(startBounds.x + dx, startBounds.y + dy);
                }
                return;
            }

            if (resizeMask != EDGE_NONE) {
                Dimension minSize = getMinimumSize();
                int minW = Math.max(320, minSize.width);
                int minH = Math.max(240, minSize.height);
                int x = startBounds.x;
                int y = startBounds.y;
                int w = startBounds.width;
                int h = startBounds.height;

                if ((resizeMask & EDGE_E) != 0) {
                    w = Math.max(minW, startBounds.width + dx);
                }
                if ((resizeMask & EDGE_S) != 0) {
                    h = Math.max(minH, startBounds.height + dy);
                }
                if ((resizeMask & EDGE_W) != 0) {
                    int newW = Math.max(minW, startBounds.width - dx);
                    x = startBounds.x + (startBounds.width - newW);
                    w = newW;
                }
                if ((resizeMask & EDGE_N) != 0) {
                    int newH = Math.max(minH, startBounds.height - dy);
                    y = startBounds.y + (startBounds.height - newH);
                    h = newH;
                }
                setBounds(x, y, w, h);
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            if (pressedButton != 0) {
                int releasedOn = hitTestButton(e.getPoint());
                int activeBtn = pressedButton;
                pressedButton = 0;
                glassPane.repaint();
                if (releasedOn == activeBtn) {
                    if (activeBtn == 1) {
                        setExtendedState(getExtendedState() | Frame.ICONIFIED);
                    } else if (activeBtn == 2) {
                        toggleMaximize();
                    } else if (activeBtn == 3) {
                        triggerClose();
                    }
                }
            }
            dragStartScreen = null;
            startBounds = null;
            resizeMask = EDGE_NONE;
            draggingTitle = false;
        }
    }
}

package simulator;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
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
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

public class AeroDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final int BORDER_INSET = 7;
    private static final int TITLE_HEIGHT = 28;
    private static final int CLOSE_BTN_W = 42;
    private static final int CLOSE_BTN_H = 19;
    private static final int CAPTION_RIGHT_PAD = 8;

    private final AeroDialogPane glassPane;
    private final JPanel clientPanel;
    private boolean translucentSupported;
    private boolean closeHovered;
    private boolean closePressed;
    private String inputResult;
    private JTextField inputField;
    private Runnable cancelAction;

    private AeroDialog(Window owner, String title) {
        super(owner, title != null ? title : "", ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        setResizable(false);

        Image icon = AeroIcons.createAppWindowImage(18);
        if (icon != null) {
            setIconImage(icon);
        }

        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        translucentSupported = gd != null
                && gd.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
        if (translucentSupported) {
            try {
                setBackground(new Color(0, 0, 0, 0));
            } catch (Exception ex) {
                translucentSupported = false;
            }
        }

        clientPanel = new JPanel(new BorderLayout());
        clientPanel.setBackground(AeroStyle.PANEL_BG);
        clientPanel.setOpaque(true);

        glassPane = new AeroDialogPane();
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
                triggerCancel();
            }
        });

        DialogMouseController controller = new DialogMouseController();
        glassPane.addMouseListener(controller);
        glassPane.addMouseMotionListener(controller);

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                "aeroDialogCancel");
        getRootPane().getActionMap().put("aeroDialogCancel", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                triggerCancel();
            }
        });
    }

    public static AeroDialog createErrorDialog(Window owner, String title, String message) {
        final AeroDialog dialog = new AeroDialog(owner, title);
        JPanel body = new JPanel(new BorderLayout(12, 0));
        body.setBackground(AeroStyle.PANEL_BG);
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 18));

        JLabel iconLabel = new JLabel(AeroIcons.createErrorIcon(28));
        iconLabel.setVerticalAlignment(SwingConstants.TOP);

        JTextArea msgArea = new JTextArea(message != null ? message : "");
        msgArea.setEditable(false);
        msgArea.setFocusable(false);
        msgArea.setOpaque(false);
        msgArea.setFont(AeroStyle.UI_FONT);
        msgArea.setForeground(AeroStyle.TEXT_PRIMARY);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        msgArea.setBorder(null);
        msgArea.setPreferredSize(new Dimension(320, 44));

        body.add(iconLabel, BorderLayout.WEST);
        body.add(msgArea, BorderLayout.CENTER);

        AeroButton okButton = new AeroButton("OK");
        okButton.setPreferredSize(new Dimension(76, 24));
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        dialog.cancelAction = new Runnable() {
            @Override
            public void run() {
                dialog.dispose();
            }
        };

        JPanel footer = createFooterPanel();
        footer.add(okButton);

        dialog.clientPanel.add(body, BorderLayout.CENTER);
        dialog.clientPanel.add(footer, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        return dialog;
    }

    public static void showError(Window owner, String title, String message) {
        AeroDialog dialog = createErrorDialog(owner, title, message);
        dialog.setVisible(true);
    }

    public static AeroDialog createInputDialog(Window owner, String title, String prompt) {
        final AeroDialog dialog = new AeroDialog(owner, title);
        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setBackground(AeroStyle.PANEL_BG);
        body.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JLabel promptLabel = new JLabel(prompt != null ? prompt : "Enter value:");
        promptLabel.setFont(AeroStyle.UI_FONT);
        promptLabel.setForeground(AeroStyle.TEXT_PRIMARY);

        final JTextField field = new JTextField();
        AeroStyle.styleTextField(field);
        field.setPreferredSize(new Dimension(280, 24));
        dialog.inputField = field;

        body.add(promptLabel, BorderLayout.NORTH);
        body.add(field, BorderLayout.CENTER);

        AeroButton okButton = new AeroButton("OK");
        okButton.setPreferredSize(new Dimension(76, 24));
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.inputResult = field.getText();
                dialog.dispose();
            }
        });

        AeroButton cancelButton = new AeroButton("Cancel");
        cancelButton.setPreferredSize(new Dimension(76, 24));
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.inputResult = null;
                dialog.dispose();
            }
        });

        dialog.cancelAction = new Runnable() {
            @Override
            public void run() {
                dialog.inputResult = null;
                dialog.dispose();
            }
        };

        JPanel footer = createFooterPanel();
        footer.add(okButton);
        footer.add(cancelButton);

        dialog.clientPanel.add(body, BorderLayout.CENTER);
        dialog.clientPanel.add(footer, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(okButton);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                field.requestFocusInWindow();
            }
        });
        return dialog;
    }

    public static String showInput(Window owner, String title, String prompt) {
        AeroDialog dialog = createInputDialog(owner, title, prompt);
        dialog.setVisible(true);
        return dialog.inputResult;
    }

    public String getInputResult() {
        return inputResult;
    }

    public JTextField getInputField() {
        return inputField;
    }

    private static JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        footer.setBackground(AeroStyle.CLIENT_BG);
        footer.setOpaque(true);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xD5, 0xDF, 0xE9)));
        return footer;
    }

    private void triggerCancel() {
        if (cancelAction != null) {
            cancelAction.run();
        } else {
            dispose();
        }
    }

    private Rectangle getCloseRect(int frameWidth) {
        return new Rectangle(frameWidth - CAPTION_RIGHT_PAD - CLOSE_BTN_W, 1, CLOSE_BTN_W, CLOSE_BTN_H);
    }

    private final class AeroDialogPane extends JPanel {
        private static final long serialVersionUID = 1L;

        AeroDialogPane() {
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

            int midY = Math.min(h / 2, 120);
            g2.setPaint(new GradientPaint(0, 0, glassTop, 0, midY, glassMid));
            g2.fillRect(0, 0, w, midY);
            g2.setPaint(new GradientPaint(0, midY, glassMid, 0, h, glassBot));
            g2.fillRect(0, midY, w, h - midY);

            g2.setPaint(new GradientPaint(0, 0, new Color(0xFF, 0xFF, 0xFF, active ? 130 : 85), 0, 13, new Color(0xFF, 0xFF, 0xFF, 12)));
            g2.fillRect(0, 0, w, 13);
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
            String title = getTitle();
            if (title != null && !title.isEmpty()) {
                g2.setFont(AeroStyle.TITLE_FONT);
                FontMetrics fm = g2.getFontMetrics();
                int maxTitleW = Math.max(20, getCloseRect(w).x - 10 - titleX);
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

            paintCloseButton(g2, w, active);
            g2.dispose();
        }

        private void paintCloseButton(Graphics2D g2, int frameWidth, boolean active) {
            Rectangle r = getCloseRect(frameWidth);
            if (closeHovered || closePressed) {
                float cx = r.x + r.width / 2.0f;
                float cy = r.y + r.height / 2.0f;
                RadialGradientPaint aura = new RadialGradientPaint(
                        new Point2D.Float(cx, cy),
                        30.0f,
                        new float[] { 0.0f, 0.55f, 1.0f },
                        new Color[] {
                            new Color(0xFF, 0x45, 0x30, 145),
                            new Color(0xF0, 0x20, 0x10, 60),
                            new Color(0xE0, 0x10, 0x00, 0)
                        });
                g2.setPaint(aura);
                g2.fillRect(r.x - 16, 0, r.width + 32, r.height + 12);
            }

            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(r.x, r.y - 4, r.width, r.height + 4, 6.0f, 6.0f);
            g2.setClip(shape);
            g2.clipRect(r.x, r.y, r.width, r.height);

            Color c1;
            Color c2;
            Color c3;
            Color c4;
            if (closePressed) {
                c1 = new Color(0xE0, 0x6C, 0x60);
                c2 = new Color(0xC2, 0x35, 0x28);
                c3 = new Color(0x94, 0x11, 0x06);
                c4 = new Color(0xAD, 0x22, 0x14);
            } else if (closeHovered) {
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

            int split = r.y + r.height / 2;
            g2.setPaint(new GradientPaint(0, r.y, c1, 0, split, c2));
            g2.fillRect(r.x, r.y, r.width, split - r.y);
            g2.setPaint(new GradientPaint(0, split, c3, 0, r.y + r.height, c4));
            g2.fillRect(r.x, split, r.width, r.y + r.height - split);

            g2.setClip(null);
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 140));
            g2.draw(new RoundRectangle2D.Float(r.x + 1, r.y - 4, r.width - 2, r.height + 3, 5.0f, 5.0f));
            g2.setColor(new Color(0x3B, 0x52, 0x6B, 210));
            g2.draw(shape);

            int cx = r.x + r.width / 2;
            int cy = r.y + r.height / 2;
            g2.setColor(new Color(0x36, 0x16, 0x14, 195));
            g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - 4, cy - 3, cx + 4, cy + 4);
            g2.drawLine(cx + 4, cy - 3, cx - 4, cy + 4);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - 4, cy - 4, cx + 4, cy + 3);
            g2.drawLine(cx + 4, cy - 4, cx - 4, cy + 3);
        }
    }

    private final class DialogMouseController extends MouseAdapter {
        private Point dragStartScreen;
        private Point startLocation;
        private boolean draggingTitle;

        @Override
        public void mouseMoved(MouseEvent e) {
            boolean hitClose = getCloseRect(glassPane.getWidth()).contains(e.getPoint());
            if (hitClose != closeHovered) {
                closeHovered = hitClose;
                glassPane.repaint();
            }
            glassPane.setCursor(Cursor.getDefaultCursor());
        }

        @Override
        public void mouseExited(MouseEvent e) {
            if (closeHovered) {
                closeHovered = false;
                glassPane.repaint();
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            if (e.getButton() != MouseEvent.BUTTON1) {
                return;
            }
            Point p = e.getPoint();
            if (getCloseRect(glassPane.getWidth()).contains(p)) {
                closePressed = true;
                glassPane.repaint();
                return;
            }
            if (p.y < TITLE_HEIGHT) {
                draggingTitle = true;
                dragStartScreen = e.getLocationOnScreen();
                startLocation = getLocation();
            }
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            if (draggingTitle && dragStartScreen != null && startLocation != null) {
                Point now = e.getLocationOnScreen();
                setLocation(startLocation.x + (now.x - dragStartScreen.x),
                        startLocation.y + (now.y - dragStartScreen.y));
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            if (closePressed) {
                boolean releasedInside = getCloseRect(glassPane.getWidth()).contains(e.getPoint());
                closePressed = false;
                glassPane.repaint();
                if (releasedInside) {
                    triggerCancel();
                }
            }
            draggingTitle = false;
            dragStartScreen = null;
            startLocation = null;
        }
    }
}

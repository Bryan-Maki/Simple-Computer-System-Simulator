package simulator;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public final class AeroStyle {

    public static final Font UI_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font UI_FONT_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font SECTION_FONT = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font MONO_FONT = new Font("Consolas", Font.PLAIN, 12);
    public static final Font MONO_FONT_BOLD = new Font("Consolas", Font.BOLD, 12);
    public static final Font CODE_FONT = new Font("Consolas", Font.PLAIN, 13);

    public static final Color CLIENT_BG = new Color(0xF0, 0xF4, 0xF9);
    public static final Color PANEL_BG = new Color(0xFF, 0xFF, 0xFF);
    public static final Color BORDER_COLOR = new Color(0xB2, 0xC2, 0xD4);
    public static final Color HEADER_TEXT = new Color(0x1B, 0x3B, 0x5F);
    public static final Color TEXT_PRIMARY = new Color(0x1E, 0x1E, 0x1E);
    public static final Color TEXT_MUTED = new Color(0x52, 0x62, 0x75);
    public static final Color HIGHLIGHT_PC_BG = new Color(0xFF, 0xF5, 0xB8);
    public static final Color HIGHLIGHT_PC_BORDER = new Color(0xD4, 0xAE, 0x38);
    public static final Color HIGHLIGHT_FAULT_BG = new Color(0xFD, 0xE0, 0xE0);
    public static final Color HIGHLIGHT_FAULT_BORDER = new Color(0xC9, 0x3B, 0x3B);
    public static final Color HIGHLIGHT_MEM_BG = new Color(0xD9, 0xF5, 0xDF);
    public static final Color HIGHLIGHT_REG_BG = new Color(0xD8, 0xEE, 0xFD);

    private AeroStyle() {
    }

    public static void applyGlobalDefaults() {
        UIManager.put("Label.font", UI_FONT);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Button.font", UI_FONT);
        UIManager.put("ToggleButton.font", UI_FONT);
        UIManager.put("ComboBox.font", UI_FONT);
        UIManager.put("TextField.font", UI_FONT);
        UIManager.put("TextArea.font", CODE_FONT);
        UIManager.put("Table.font", UI_FONT);
        UIManager.put("TableHeader.font", UI_FONT_BOLD);
        UIManager.put("TabbedPane.font", UI_FONT_BOLD);
        UIManager.put("Panel.background", CLIENT_BG);
        UIManager.put("ScrollPane.background", PANEL_BG);
        UIManager.put("ToolTip.background", new Color(0xFF, 0xFF, 0xE1));
        UIManager.put("ToolTip.foreground", TEXT_PRIMARY);
        UIManager.put("ToolTip.font", UI_FONT);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(new Color(0x76, 0x76, 0x76)));
        UIManager.put("Table.selectionBackground", new Color(0xCE, 0xE8, 0xFC));
        UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
        UIManager.put("TextField.selectionBackground", new Color(0x33, 0x99, 0xFF));
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("TextArea.selectionBackground", new Color(0x33, 0x99, 0xFF));
        UIManager.put("TextArea.selectionForeground", Color.WHITE);
    }

    public static JTextField createReadOnlyField(String initialText) {
        JTextField field = new JTextField(initialText != null ? initialText : "");
        field.setEditable(false);
        field.setFocusable(false);
        field.setFont(MONO_FONT_BOLD);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(PANEL_BG);
        field.setOpaque(true);
        field.setPreferredSize(new Dimension(70, 21));
        field.setMinimumSize(new Dimension(48, 21));
        field.setBorder(new AeroReadOnlyFieldBorder());
        return field;
    }

    public static JPanel createCommandBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 5)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                int w = getWidth();
                int h = getHeight();
                int split = Math.max(1, (int) (h * 0.45));
                g2.setPaint(new GradientPaint(0, 0, new Color(0xF8, 0xFB, 0xFF), 0, split, new Color(0xE9, 0xF1, 0xFA)));
                g2.fillRect(0, 0, w, split);
                g2.setPaint(new GradientPaint(0, split, new Color(0xD8, 0xE6, 0xF5), 0, h - 1, new Color(0xE7, 0xF0, 0xF9)));
                g2.fillRect(0, split, w, h - split);
                g2.setColor(new Color(0xFF, 0xFF, 0xFF, 220));
                g2.drawLine(0, 0, w - 1, 0);
                g2.setColor(new Color(0xA4, 0xB8, 0xCE));
                g2.drawLine(0, h - 1, w - 1, h - 1);
                g2.dispose();
            }
        };
        bar.setOpaque(true);
        bar.setBorder(BorderFactory.createEmptyBorder(2, 6, 3, 6));
        return bar;
    }

    public static JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth();
                int h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, new Color(0xF2, 0xF6, 0xFB), 0, h, new Color(0xDF, 0xE8, 0xF3)));
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(0xB5, 0xC4, 0xD6));
                g2.drawLine(0, 0, w - 1, 0);
                g2.setColor(new Color(0xFF, 0xFF, 0xFF, 225));
                g2.drawLine(0, 1, w - 1, 1);
                g2.dispose();
            }
        };
        bar.setOpaque(true);
        bar.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return bar;
    }

    public static JPanel createSectionCard(String title, JComponent content) {
        return createSectionCard(title, content, null);
    }

    public static JPanel createSectionCard(String title, JComponent content, JComponent headerRight) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(PANEL_BG);
        card.setOpaque(true);
        card.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth();
                int h = getHeight();
                int split = Math.max(1, h / 2);
                g2.setPaint(new GradientPaint(0, 0, new Color(0xF8, 0xFB, 0xFF), 0, split, new Color(0xEA, 0xF2, 0xFA)));
                g2.fillRect(0, 0, w, split);
                g2.setPaint(new GradientPaint(0, split, new Color(0xDC, 0xE8, 0xF6), 0, h - 1, new Color(0xE6, 0xEF, 0xF8)));
                g2.fillRect(0, split, w, h - split);
                g2.setColor(new Color(0xFF, 0xFF, 0xFF, 220));
                g2.drawLine(0, 0, w - 1, 0);
                g2.setColor(new Color(0xC2, 0xD2, 0xE3));
                g2.drawLine(0, h - 1, w - 1, h - 1);
                g2.dispose();
            }
        };
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(10, 25));
        header.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 6));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(SECTION_FONT);
        titleLabel.setForeground(HEADER_TEXT);
        header.add(titleLabel, BorderLayout.WEST);

        if (headerRight != null) {
            JPanel rightWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
            rightWrap.setOpaque(false);
            rightWrap.add(headerRight);
            header.add(rightWrap, BorderLayout.EAST);
        }

        card.add(header, BorderLayout.NORTH);
        if (content != null) {
            card.add(content, BorderLayout.CENTER);
        }
        return card;
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        if (scrollPane == null) {
            return;
        }
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xA8, 0xB9, 0xCC), 1));
        scrollPane.getViewport().setBackground(PANEL_BG);

        JScrollBar vertical = scrollPane.getVerticalScrollBar();
        if (vertical != null) {
            vertical.setUI(new AeroScrollBarUI());
            vertical.setUnitIncrement(16);
            vertical.setPreferredSize(new Dimension(15, 0));
        }

        JScrollBar horizontal = scrollPane.getHorizontalScrollBar();
        if (horizontal != null) {
            horizontal.setUI(new AeroScrollBarUI());
            horizontal.setUnitIncrement(16);
            horizontal.setPreferredSize(new Dimension(0, 15));
        }

        JPanel corner = new JPanel();
        corner.setBackground(new Color(0xEA, 0xEF, 0xF5));
        scrollPane.setCorner(JScrollPane.LOWER_RIGHT_CORNER, corner);
    }

    public static void styleTable(JTable table) {
        if (table == null) {
            return;
        }
        table.setRowHeight(22);
        table.setFont(UI_FONT);
        table.setBackground(PANEL_BG);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(0xE3, 0xEA, 0xF2));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(0xCE, 0xE8, 0xFC));
        table.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setReorderingAllowed(false);
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 24));
            header.setDefaultRenderer(new AeroTableHeaderRenderer());
        }
    }

    public static void styleTabbedPane(JTabbedPane tabs) {
        if (tabs == null) {
            return;
        }
        tabs.setFont(UI_FONT_BOLD);
        tabs.setForeground(HEADER_TEXT);
        tabs.setBackground(CLIENT_BG);
        tabs.setOpaque(false);
        tabs.setUI(new AeroTabbedPaneUI());
    }

    public static void styleComboBox(JComboBox<String> comboBox) {
        if (comboBox == null) {
            return;
        }
        comboBox.setFont(UI_FONT);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBackground(PANEL_BG);
        comboBox.setUI(new AeroComboBoxUI());
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setFont(UI_FONT);
                label.setBorder(BorderFactory.createEmptyBorder(3, 7, 3, 7));
                if (isSelected) {
                    label.setBackground(new Color(0xCE, 0xE8, 0xFC));
                    label.setForeground(TEXT_PRIMARY);
                } else {
                    label.setBackground(PANEL_BG);
                    label.setForeground(TEXT_PRIMARY);
                }
                return label;
            }
        });
    }

    public static void styleTextField(JTextField field) {
        if (field == null) {
            return;
        }
        field.setFont(UI_FONT);
        field.setBackground(PANEL_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(new AeroTextFieldBorder(field));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.repaint();
            }
        });
    }

    private static final class AeroTableHeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private boolean hovered;

        AeroTableHeaderRenderer() {
            setHorizontalAlignment(SwingConstants.LEFT);
            setOpaque(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(UI_FONT_BOLD);
            setForeground(HEADER_TEXT);
            setBorder(BorderFactory.createEmptyBorder(0, 7, 0, 7));
            hovered = hasFocus;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth();
            int h = getHeight();
            int split = Math.max(1, h / 2);
            if (hovered) {
                g2.setPaint(new GradientPaint(0, 0, new Color(0xF0, 0xF8, 0xFF), 0, split, new Color(0xDB, 0xEE, 0xFC)));
                g2.fillRect(0, 0, w, split);
                g2.setPaint(new GradientPaint(0, split, new Color(0xC3, 0xE2, 0xFA), 0, h - 1, new Color(0xD7, 0xEC, 0xFC)));
                g2.fillRect(0, split, w, h - split);
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(0xFA, 0xFC, 0xFF), 0, split, new Color(0xEC, 0xF2, 0xF8)));
                g2.fillRect(0, 0, w, split);
                g2.setPaint(new GradientPaint(0, split, new Color(0xDD, 0xE6, 0xF2), 0, h - 1, new Color(0xEA, 0xF0, 0xF7)));
                g2.fillRect(0, split, w, h - split);
            }
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 220));
            g2.drawLine(0, 0, w - 1, 0);
            g2.setColor(new Color(0xB4, 0xC3, 0xD4));
            g2.drawLine(0, h - 1, w - 1, h - 1);
            g2.setColor(new Color(0xC8, 0xD5, 0xE3));
            g2.drawLine(w - 1, 2, w - 1, h - 3);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class AeroTextFieldBorder implements Border {
        private final JTextField field;

        AeroTextFieldBorder(JTextField field) {
            this.field = field;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            boolean focused = field.hasFocus();
            Color outer = focused ? new Color(0x3D, 0x7B, 0xAD) : new Color(0xAB, 0xB8, 0xC6);
            Color topOuter = focused ? new Color(0x3D, 0x7B, 0xAD) : new Color(0x8E, 0x9B, 0xAA);
            g2.setColor(outer);
            g2.drawRect(x, y, width - 1, height - 1);
            g2.setColor(topOuter);
            g2.drawLine(x, y, x + width - 1, y);
            if (focused) {
                g2.setColor(new Color(0xC4, 0xE3, 0xFA));
                g2.drawRect(x + 1, y + 1, width - 3, height - 3);
            } else {
                g2.setColor(new Color(0xE8, 0xEE, 0xF5));
                g2.drawLine(x + 1, y + 1, x + width - 2, y + 1);
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(4, 7, 4, 7);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    private static final class AeroScrollBarUI extends BasicScrollBarUI {
        private boolean thumbHovered;

        @Override
        protected void installListeners() {
            super.installListeners();
            scrollbar.addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    boolean inside = getThumbBounds().contains(e.getPoint());
                    if (inside != thumbHovered) {
                        thumbHovered = inside;
                        scrollbar.repaint();
                    }
                }
            });
            scrollbar.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (thumbHovered) {
                        thumbHovered = false;
                        scrollbar.repaint();
                    }
                }
            });
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return new AeroScrollArrowButton(orientation);
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return new AeroScrollArrowButton(orientation);
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            Graphics2D g2 = (Graphics2D) g.create();
            if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
                g2.setPaint(new GradientPaint(trackBounds.x, 0, new Color(0xEA, 0xEF, 0xF5),
                        trackBounds.x + trackBounds.width, 0, new Color(0xF6, 0xF9, 0xFC)));
            } else {
                g2.setPaint(new GradientPaint(0, trackBounds.y, new Color(0xEA, 0xEF, 0xF5),
                        0, trackBounds.y + trackBounds.height, new Color(0xF6, 0xF9, 0xFC)));
            }
            g2.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            g2.dispose();
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int x = thumbBounds.x + 1;
            int y = thumbBounds.y + 1;
            int w = Math.max(4, thumbBounds.width - 2);
            int h = Math.max(4, thumbBounds.height - 2);

            Color c1;
            Color c2;
            Color c3;
            Color c4;
            Color border;
            if (isDragging) {
                c1 = new Color(0xC9, 0xE7, 0xFC);
                c2 = new Color(0xA6, 0xD6, 0xF7);
                c3 = new Color(0x7B, 0xBE, 0xED);
                c4 = new Color(0x95, 0xCE, 0xF5);
                border = new Color(0x2C, 0x62, 0x8B);
            } else if (thumbHovered || isThumbRollover()) {
                c1 = new Color(0xE8, 0xF5, 0xFE);
                c2 = new Color(0xCE, 0xEA, 0xFC);
                c3 = new Color(0xA5, 0xD6, 0xF8);
                c4 = new Color(0xBE, 0xE3, 0xFA);
                border = new Color(0x3C, 0x7F, 0xB1);
            } else {
                c1 = new Color(0xF6, 0xF8, 0xFB);
                c2 = new Color(0xE6, 0xEC, 0xF3);
                c3 = new Color(0xD3, 0xDD, 0xE8);
                c4 = new Color(0xE2, 0xE9, 0xF1);
                border = new Color(0x97, 0xA6, 0xB8);
            }

            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(x, y, w - 1, h - 1, 4, 4);
            g2.setClip(shape);
            if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
                int mid = x + w / 2;
                g2.setPaint(new GradientPaint(x, 0, c1, mid, 0, c2));
                g2.fillRect(x, y, w / 2, h);
                g2.setPaint(new GradientPaint(mid, 0, c3, x + w, 0, c4));
                g2.fillRect(mid, y, w - w / 2, h);
            } else {
                int mid = y + h / 2;
                g2.setPaint(new GradientPaint(0, y, c1, 0, mid, c2));
                g2.fillRect(x, y, w, h / 2);
                g2.setPaint(new GradientPaint(0, mid, c3, 0, y + h, c4));
                g2.fillRect(x, mid, w, h - h / 2);
            }
            g2.setClip(null);
            g2.setColor(border);
            g2.draw(shape);

            g2.setColor(new Color(0x52, 0x67, 0x7E, 150));
            if (scrollbar.getOrientation() == JScrollBar.VERTICAL && h > 18) {
                int cy = y + h / 2;
                for (int i = -3; i <= 3; i += 3) {
                    g2.drawLine(x + 3, cy + i, x + w - 4, cy + i);
                }
            } else if (scrollbar.getOrientation() == JScrollBar.HORIZONTAL && w > 18) {
                int cx = x + w / 2;
                for (int i = -3; i <= 3; i += 3) {
                    g2.drawLine(cx + i, y + 3, cx + i, y + h - 4);
                }
            }
            g2.dispose();
        }
    }

    private static final class AeroScrollArrowButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final int direction;
        private boolean hovered;

        AeroScrollArrowButton(int direction) {
            this.direction = direction;
            setPreferredSize(new Dimension(15, 15));
            setOpaque(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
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

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (hovered || getModel().isPressed()) {
                g2.setPaint(new GradientPaint(0, 0, new Color(0xE9, 0xF6, 0xFE), 0, h, new Color(0xBD, 0xE2, 0xFA)));
                g2.fillRoundRect(1, 1, w - 2, h - 2, 3, 3);
                g2.setColor(new Color(0x3C, 0x7F, 0xB1));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 3, 3);
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(0xF6, 0xF8, 0xFB), 0, h, new Color(0xE2, 0xE8, 0xF0)));
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(0xC6, 0xD1, 0xDE));
                g2.drawRect(0, 0, w - 1, h - 1);
            }

            int cx = w / 2;
            int cy = h / 2;
            Polygon tri = new Polygon();
            if (direction == SwingConstants.NORTH) {
                tri.addPoint(cx, cy - 3);
                tri.addPoint(cx - 4, cy + 2);
                tri.addPoint(cx + 4, cy + 2);
            } else if (direction == SwingConstants.SOUTH) {
                tri.addPoint(cx, cy + 3);
                tri.addPoint(cx - 4, cy - 2);
                tri.addPoint(cx + 4, cy - 2);
            } else if (direction == SwingConstants.WEST) {
                tri.addPoint(cx - 3, cy);
                tri.addPoint(cx + 2, cy - 4);
                tri.addPoint(cx + 2, cy + 4);
            } else {
                tri.addPoint(cx + 3, cy);
                tri.addPoint(cx - 2, cy - 4);
                tri.addPoint(cx - 2, cy + 4);
            }
            g2.setColor(new Color(0x2D, 0x45, 0x60));
            g2.fillPolygon(tri);
            g2.dispose();
        }
    }

    private static final class AeroTabbedPaneUI extends BasicTabbedPaneUI {
        private int hoveredTab = -1;

        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabAreaInsets = new Insets(4, 6, 0, 6);
            tabInsets = new Insets(4, 12, 4, 12);
            selectedTabPadInsets = new Insets(2, 2, 0, 2);
            contentBorderInsets = new Insets(1, 1, 1, 1);
        }

        @Override
        protected void installListeners() {
            super.installListeners();
            tabPane.addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int idx = tabForCoordinate(tabPane, e.getX(), e.getY());
                    if (idx != hoveredTab) {
                        hoveredTab = idx;
                        tabPane.repaint();
                    }
                }
            });
            tabPane.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredTab != -1) {
                        hoveredTab = -1;
                        tabPane.repaint();
                    }
                }
            });
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int topY = isSelected ? y : y + 2;
            int tabH = isSelected ? h + 2 : h - 2;
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(x + 1, topY, w - 2, tabH + 4, 6, 6);
            g2.setClip(x, topY, w, tabH);
            if (isSelected) {
                g2.setPaint(new GradientPaint(0, topY, new Color(0xFF, 0xFF, 0xFF), 0, topY + tabH, new Color(0xF6, 0xFA, 0xFE)));
                g2.fill(shape);
                g2.setColor(new Color(0x3D, 0x8F, 0xD1));
                g2.fillRect(x + 2, topY + 1, w - 4, 2);
            } else if (tabIndex == hoveredTab) {
                int split = topY + tabH / 2;
                g2.setPaint(new GradientPaint(0, topY, new Color(0xEF, 0xF8, 0xFF), 0, split, new Color(0xDA, 0xEE, 0xFC)));
                g2.fill(shape);
                g2.setPaint(new GradientPaint(0, split, new Color(0xC2, 0xE2, 0xFA), 0, topY + tabH, new Color(0xD8, 0xEE, 0xFC)));
                g2.fillRect(x + 1, split, w - 2, tabH - tabH / 2);
            } else {
                int split = topY + tabH / 2;
                g2.setPaint(new GradientPaint(0, topY, new Color(0xF3, 0xF6, 0xFA), 0, split, new Color(0xE6, 0xEE, 0xF7)));
                g2.fill(shape);
                g2.setPaint(new GradientPaint(0, split, new Color(0xD5, 0xE1, 0xEE), 0, topY + tabH, new Color(0xE2, 0xEB, 0xF5)));
                g2.fillRect(x + 1, split, w - 2, tabH - tabH / 2);
            }
            g2.dispose();
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int topY = isSelected ? y : y + 2;
            int tabH = isSelected ? h + 1 : h - 2;
            g2.setColor(isSelected ? new Color(0x9A, 0xB0, 0xC8) : (tabIndex == hoveredTab ? new Color(0x6D, 0xA4, 0xD2) : BORDER_COLOR));
            g2.drawRoundRect(x + 1, topY, w - 3, tabH + 4, 6, 6);
            if (!isSelected) {
                g2.setColor(BORDER_COLOR);
                g2.drawLine(x, y + h - 1, x + w, y + h - 1);
            }
            g2.dispose();
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            int width = tabPane.getWidth();
            int height = tabPane.getHeight();
            Insets insets = tabPane.getInsets();
            int top = insets.top + calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(PANEL_BG);
            g2.fillRect(insets.left, top, width - insets.left - insets.right, height - top - insets.bottom);
            g2.setColor(BORDER_COLOR);
            g2.drawRect(insets.left, top, width - insets.left - insets.right - 1, height - top - insets.bottom - 1);
            if (selectedIndex >= 0) {
                Rectangle sel = getTabBounds(tabPane, selectedIndex);
                g2.setColor(PANEL_BG);
                g2.drawLine(sel.x + 2, top, sel.x + sel.width - 3, top);
            }
            g2.dispose();
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
        }
    }

    private static final class AeroComboBoxUI extends BasicComboBoxUI {
        private boolean hovered;

        @Override
        protected void installListeners() {
            super.installListeners();
            comboBox.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    comboBox.repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    comboBox.repaint();
                }
            });
        }

        @Override
        protected JButton createArrowButton() {
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int w = getWidth();
                    int h = getHeight();
                    int cx = w / 2;
                    int cy = h / 2;
                    Polygon arrow = new Polygon();
                    arrow.addPoint(cx - 4, cy - 2);
                    arrow.addPoint(cx + 4, cy - 2);
                    arrow.addPoint(cx, cy + 3);
                    g2.setColor(new Color(0x28, 0x3D, 0x55));
                    g2.fillPolygon(arrow);
                    g2.dispose();
                }
            };
            btn.setOpaque(false);
            btn.setContentAreaFilled(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setPreferredSize(new Dimension(20, 20));
            return btn;
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = (BasicComboPopup) super.createPopup();
            popup.setBorder(BorderFactory.createLineBorder(new Color(0x7B, 0x93, 0xAE), 1));
            return popup;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = c.getWidth();
            int h = c.getHeight();
            int split = Math.max(1, h / 2);

            RoundRectangle2D.Float bg = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 6f, 6f);
            g2.setClip(bg);
            if (hovered || comboBox.isPopupVisible()) {
                g2.setPaint(new GradientPaint(0, 0, new Color(0xEA, 0xF6, 0xFD), 0, split, new Color(0xD8, 0xEE, 0xFC)));
                g2.fillRect(0, 0, w, split);
                g2.setPaint(new GradientPaint(0, split, new Color(0xBC, 0xE1, 0xFA), 0, h, new Color(0xD4, 0xEB, 0xFC)));
                g2.fillRect(0, split, w, h - split);
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(0xF8, 0xFA, 0xFD), 0, split, new Color(0xEB, 0xEF, 0xF6)));
                g2.fillRect(0, 0, w, split);
                g2.setPaint(new GradientPaint(0, split, new Color(0xDC, 0xE3, 0xED), 0, h, new Color(0xEA, 0xEF, 0xF5)));
                g2.fillRect(0, split, w, h - split);
            }
            g2.setClip(null);
            g2.setColor(new Color(0xFF, 0xFF, 0xFF, 190));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3f, h - 3f, 4f, 4f));
            g2.setColor((hovered || comboBox.isPopupVisible()) ? new Color(0x3C, 0x7F, 0xB1) : new Color(0x8E, 0x9F, 0xB3));
            g2.draw(bg);

            Object selected = comboBox.getSelectedItem();
            if (selected != null) {
                g2.setFont(comboBox.getFont());
                g2.setColor(TEXT_PRIMARY);
                FontMetrics fm = g2.getFontMetrics();
                String text = selected.toString();
                int maxTextW = Math.max(10, w - 28);
                if (fm.stringWidth(text) > maxTextW) {
                    while (text.length() > 3 && fm.stringWidth(text + "...") > maxTextW) {
                        text = text.substring(0, text.length() - 1);
                    }
                    text = text + "...";
                }
                int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(text, 8, textY);
            }
            g2.dispose();
        }
    }

    private static final class AeroReadOnlyFieldBorder implements Border {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(0xAB, 0xBA, 0xC9));
            g2.drawRect(x, y, width - 1, height - 1);
            g2.setColor(new Color(0x8E, 0x9B, 0xAA));
            g2.drawLine(x, y, x + width - 1, y);
            g2.setColor(new Color(0xEC, 0xF1, 0xF6));
            g2.drawLine(x + 1, y + 1, x + width - 2, y + 1);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 5, 2, 5);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}

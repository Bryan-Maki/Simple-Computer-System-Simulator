package simulator;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.InputMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.text.BadLocationException;
import javax.swing.text.Highlighter;
import javax.swing.text.JTextComponent;

public class SimulatorGUI {
    private static final int DEFAULT_DELAY_MS = 450;
    private static final Color STATUS_FAULT_COLOR = new Color(180, 28, 28);
    private static final Color STATUS_NORMAL_COLOR = AeroStyle.TEXT_PRIMARY;

    private final AeroWindowFrame frame;
    private final SimulatorEngine engine;
    private final List<SamplePrograms.PresetProgram> presets;
    private final List<String> consoleErrorLines;
    private final Icon playIcon;
    private final Icon pauseIcon;

    private JComboBox<String> presetCombo;
    private AeroButton loadButton;
    private AeroButton stepButton;
    private AeroButton runToggleButton;
    private AeroButton resetButton;
    private JSlider delaySlider;
    private JLabel delayValueLabel;
    private AeroProgressBar progressBar;

    private JTextArea editorArea;
    private EditorLineGutter editorGutter;
    private JTextField inputQueueField;
    private AeroButton clearInputButton;

    private JTextField pcField;
    private JTextField irField;
    private JTextField marField;
    private JTextField mbrField;
    private JTextField memOpField;
    private JTextField flagsField;
    private JTextField cpuStatusField;

    private DefaultTableModel registerTableModel;
    private JTable registerTable;
    private DefaultTableModel memoryTableModel;
    private JTable memoryTable;

    private JTabbedPane rightTabbedPane;
    private JTextArea traceArea;
    private AeroButton clearTraceButton;
    private JTextArea outputArea;

    private JLabel statusMessageLabel;
    private JLabel cycleCounterLabel;

    private Timer autoRunTimer;
    private boolean updatingPresets;
    private int traceDisplayStartIndex;
    private SimulatorException uiParseException;
    private boolean suppressErrorDialogs;

    public SimulatorGUI() {
        this.engine = new SimulatorEngine();
        this.presets = SamplePrograms.getPresets();
        this.consoleErrorLines = new ArrayList<String>();
        this.playIcon = AeroIcons.createPlayIcon(16);
        this.pauseIcon = AeroIcons.createPauseIcon(16);
        this.frame = new AeroWindowFrame(
                "Computer System Simulator",
                AeroIcons.createAppWindowImage(24));
        this.frame.setSize(1280, 800);
        this.frame.setMinimumSize(new Dimension(1024, 680));
        this.frame.setLocationRelativeTo(null);
        this.frame.setCloseHandler(new Runnable() {
            @Override
            public void run() {
                handleWindowClose();
            }
        });

        buildUi();
        registerKeyboardShortcuts();
        initAutoRunTimer();
        loadInitialPreset();
    }

    public AeroWindowFrame getFrame() {
        return frame;
    }

    public SimulatorEngine getEngine() {
        return engine;
    }

    public void setVisible(boolean visible) {
        frame.setVisible(visible);
    }

    public void setSuppressErrorDialogs(boolean suppress) {
        this.suppressErrorDialogs = suppress;
    }

    public void selectTab(int index) {
        if (rightTabbedPane != null && index >= 0 && index < rightTabbedPane.getTabCount()) {
            rightTabbedPane.setSelectedIndex(index);
        }
    }

    public void executeSingleStep() {
        if (!engine.isProgramLoaded()) {
            if (!loadProgramFromEditor()) {
                return;
            }
        }
        if (engine.getCpu().isHalted() || engine.getLastError() != null) {
            stopAutoRun();
            updateControlStates();
            return;
        }
        try {
            StepRecord record = engine.step(createInputProvider());
            uiParseException = null;
            if (record.isHalted()) {
                stopAutoRun();
                setStatusMessage("Halted (" + engine.getCycleCount() + " cycles)");
            } else {
                setStatusMessage("Cycle " + record.getCycleNumber() + ": " + record.getInstructionText());
            }
            refreshAllViews();
        } catch (SimulatorException ex) {
            stopAutoRun();
            consoleErrorLines.add("[FAULT] " + ex.formatSummary());
            setStatusMessage("Fault [" + ex.getCategory() + "] at PC=" + ex.getProgramCounter());
            refreshAllViews();
            showErrorDialog("Runtime Execution Error", ex);
        }
    }

    private void buildUi() {
        JPanel client = frame.getClientPanel();
        client.setLayout(new BorderLayout());

        client.add(buildCommandBar(), BorderLayout.NORTH);
        client.add(buildMainWorkspace(), BorderLayout.CENTER);
        client.add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private void registerKeyboardShortcuts() {
        InputMap inputMap = frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = frame.getRootPane().getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK), "simLoad");
        actionMap.put("simLoad", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (loadButton != null && loadButton.isEnabled()) {
                    loadProgramFromEditor();
                }
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F10, 0), "simStep");
        actionMap.put("simStep", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (stepButton != null && stepButton.isEnabled()) {
                    executeSingleStep();
                }
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "simRunToggle");
        actionMap.put("simRunToggle", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (runToggleButton != null && runToggleButton.isEnabled()) {
                    toggleRunPause();
                }
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK), "simReset");
        actionMap.put("simReset", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (resetButton != null && resetButton.isEnabled()) {
                    resetSimulator();
                }
            }
        });
    }

    private JPanel buildCommandBar() {
        JPanel bar = AeroStyle.createCommandBar();
        bar.setLayout(new BorderLayout(8, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftGroup.setOpaque(false);

        JLabel presetLabel = new JLabel("Preset:");
        presetLabel.setFont(AeroStyle.UI_FONT_BOLD);
        presetLabel.setForeground(AeroStyle.HEADER_TEXT);

        presetCombo = new JComboBox<String>();
        for (int i = 0; i < presets.size(); i++) {
            presetCombo.addItem(presets.get(i).getName());
        }
        AeroStyle.styleComboBox(presetCombo);
        presetCombo.setPreferredSize(new Dimension(195, 25));
        presetCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!updatingPresets) {
                    applySelectedPreset();
                }
            }
        });

        Insets btnMargin = new Insets(3, 10, 3, 10);

        loadButton = new AeroButton("Load", AeroIcons.createLoadIcon(16));
        loadButton.setMargin(btnMargin);
        loadButton.setToolTipText("Load / Assemble (Ctrl+L)");
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopAutoRun();
                loadProgramFromEditor();
            }
        });

        stepButton = new AeroButton("Step", AeroIcons.createStepIcon(16));
        stepButton.setMargin(btnMargin);
        stepButton.setToolTipText("Step Instruction (F10)");
        stepButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executeSingleStep();
            }
        });

        runToggleButton = new AeroButton("Run", playIcon);
        runToggleButton.setMargin(new Insets(3, 8, 3, 8));
        runToggleButton.setPreferredSize(new Dimension(80, 25));
        runToggleButton.setToolTipText("Run / Pause (F5)");
        runToggleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleRunPause();
            }
        });

        resetButton = new AeroButton("Reset", AeroIcons.createResetIcon(16));
        resetButton.setMargin(btnMargin);
        resetButton.setToolTipText("Reset Simulator (Ctrl+R)");
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetSimulator();
            }
        });

        leftGroup.add(presetLabel);
        leftGroup.add(presetCombo);
        leftGroup.add(loadButton);
        leftGroup.add(stepButton);
        leftGroup.add(runToggleButton);
        leftGroup.add(resetButton);

        JPanel rightGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightGroup.setOpaque(false);

        delayValueLabel = new JLabel("Delay: " + DEFAULT_DELAY_MS + " ms");
        delayValueLabel.setFont(AeroStyle.UI_FONT);
        delayValueLabel.setForeground(AeroStyle.TEXT_PRIMARY);
        delayValueLabel.setPreferredSize(new Dimension(84, 22));

        delaySlider = new JSlider(100, 1200, DEFAULT_DELAY_MS);
        delaySlider.setOpaque(false);
        delaySlider.setFocusable(false);
        delaySlider.setPreferredSize(new Dimension(110, 22));
        delaySlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int delay = delaySlider.getValue();
                delayValueLabel.setText("Delay: " + delay + " ms");
                if (autoRunTimer != null) {
                    autoRunTimer.setDelay(delay);
                }
            }
        });

        progressBar = new AeroProgressBar();
        progressBar.setPreferredSize(new Dimension(150, 22));

        rightGroup.add(delayValueLabel);
        rightGroup.add(delaySlider);
        rightGroup.add(progressBar);

        bar.add(leftGroup, BorderLayout.CENTER);
        bar.add(rightGroup, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildMainWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setOpaque(false);
        workspace.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JComponent leftCard = buildEditorCard();
        JComponent centerSplit = buildCenterSplit();
        JComponent rightTabs = buildRightTabbedPane();

        JSplitPane centerRightSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, centerSplit, rightTabs);
        centerRightSplit.setDividerSize(6);
        centerRightSplit.setResizeWeight(0.46);
        centerRightSplit.setDividerLocation(425);
        centerRightSplit.setBorder(null);
        centerRightSplit.setOpaque(false);
        centerRightSplit.setContinuousLayout(true);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftCard, centerRightSplit);
        mainSplit.setDividerSize(6);
        mainSplit.setResizeWeight(0.25);
        mainSplit.setDividerLocation(315);
        mainSplit.setBorder(null);
        mainSplit.setOpaque(false);
        mainSplit.setContinuousLayout(true);

        workspace.add(mainSplit, BorderLayout.CENTER);
        return workspace;
    }

    private JComponent buildEditorCard() {
        JPanel editorBody = new JPanel(new BorderLayout(0, 6));
        editorBody.setBackground(AeroStyle.PANEL_BG);
        editorBody.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        editorArea = new JTextArea();
        editorArea.setFont(AeroStyle.CODE_FONT);
        editorArea.setForeground(AeroStyle.TEXT_PRIMARY);
        editorArea.setBackground(AeroStyle.PANEL_BG);
        editorArea.setTabSize(4);
        editorArea.setLineWrap(false);
        editorArea.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        editorGutter = new EditorLineGutter();

        editorArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                editorGutter.refreshGutter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                editorGutter.refreshGutter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                editorGutter.refreshGutter();
            }
        });

        JScrollPane editorScroll = new JScrollPane(editorArea);
        editorScroll.setRowHeaderView(editorGutter);
        AeroStyle.styleScrollPane(editorScroll);

        JPanel inputPanel = new JPanel(new BorderLayout(4, 3));
        inputPanel.setOpaque(true);
        inputPanel.setBackground(new Color(246, 249, 253));
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AeroStyle.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 6, 5, 6)));

        JPanel inputRow = new JPanel(new BorderLayout(6, 0));
        inputRow.setOpaque(false);

        JLabel inputLabel = new JLabel("Input Queue:");
        inputLabel.setFont(AeroStyle.UI_FONT_BOLD);
        inputLabel.setForeground(AeroStyle.HEADER_TEXT);

        inputQueueField = new JTextField();
        AeroStyle.styleTextField(inputQueueField);

        clearInputButton = new AeroButton("Clear", AeroIcons.createClearIcon(14));
        clearInputButton.setMargin(new Insets(2, 8, 2, 8));
        clearInputButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                inputQueueField.setText("");
                inputQueueField.requestFocusInWindow();
            }
        });

        inputRow.add(inputLabel, BorderLayout.WEST);
        inputRow.add(inputQueueField, BorderLayout.CENTER);
        inputRow.add(clearInputButton, BorderLayout.EAST);

        inputPanel.add(inputRow, BorderLayout.CENTER);

        editorBody.add(editorScroll, BorderLayout.CENTER);
        editorBody.add(inputPanel, BorderLayout.SOUTH);

        return AeroStyle.createSectionCard("Assembly Editor", editorBody);
    }

    private JComponent buildCenterSplit() {
        JComponent cpuCard = buildCpuRegistersCard();
        JComponent memCard = buildMemoryCard();

        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, cpuCard, memCard);
        centerSplit.setDividerSize(6);
        centerSplit.setResizeWeight(0.36);
        centerSplit.setDividerLocation(245);
        centerSplit.setBorder(null);
        centerSplit.setOpaque(false);
        centerSplit.setContinuousLayout(true);
        return centerSplit;
    }

    private JComponent buildCpuRegistersCard() {
        JPanel content = new JPanel(new BorderLayout(0, 6));
        content.setBackground(AeroStyle.PANEL_BG);
        content.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel regForm = new JPanel(new GridBagLayout());
        regForm.setOpaque(false);

        pcField = AeroStyle.createReadOnlyField("0");
        irField = AeroStyle.createReadOnlyField("(IDLE)");
        cpuStatusField = AeroStyle.createReadOnlyField("READY");
        marField = AeroStyle.createReadOnlyField("0");
        mbrField = AeroStyle.createReadOnlyField("0 (0x0000)");
        memOpField = AeroStyle.createReadOnlyField("IDLE");
        flagsField = AeroStyle.createReadOnlyField("Z=0  N=0");

        addFormPair(regForm, "PC:", pcField, 0, 0, 1, 0.25);
        addFormPair(regForm, "Status:", cpuStatusField, 2, 0, 1, 0.45);
        addFormPair(regForm, "Flags:", flagsField, 4, 0, 1, 0.30);
        addFormPair(regForm, "MAR:", marField, 0, 1, 1, 0.25);
        addFormPair(regForm, "MBR:", mbrField, 2, 1, 1, 0.45);
        addFormPair(regForm, "Mem Op:", memOpField, 4, 1, 1, 0.30);
        addFormPair(regForm, "IR:", irField, 0, 2, 5, 1.0);

        String[] regCols = new String[] { "Register", "Decimal", "Hexadecimal", "Binary (16-bit)" };
        registerTableModel = new DefaultTableModel(regCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (int i = 0; i < CPU.REGISTER_COUNT; i++) {
            registerTableModel.addRow(new Object[] { "R" + (i + 1), "0", "0x0000", "0000 0000 0000 0000" });
        }

        registerTable = new JTable(registerTableModel);
        AeroStyle.styleTable(registerTable);
        registerTable.setRowHeight(20);
        registerTable.setDefaultRenderer(Object.class, new RegisterTableRenderer());
        configureRegisterColumnWidths(registerTable.getColumnModel());

        JScrollPane regScroll = new JScrollPane(registerTable);
        AeroStyle.styleScrollPane(regScroll);
        regScroll.setPreferredSize(new Dimension(380, 108));

        content.add(regForm, BorderLayout.NORTH);
        content.add(regScroll, BorderLayout.CENTER);
        return AeroStyle.createSectionCard("CPU Registers", content);
    }

    private void addFormPair(
            JPanel grid, String labelText, JTextField field, int col, int row, int fieldSpan, double weightX) {
        JLabel label = new JLabel(labelText, SwingConstants.RIGHT);
        label.setFont(AeroStyle.UI_FONT);
        label.setForeground(AeroStyle.TEXT_MUTED);

        GridBagConstraints labelGbc = new GridBagConstraints();
        labelGbc.gridx = col;
        labelGbc.gridy = row;
        labelGbc.anchor = GridBagConstraints.EAST;
        labelGbc.insets = new Insets(2, col == 0 ? 2 : 8, 2, 4);
        grid.add(label, labelGbc);

        GridBagConstraints fieldGbc = new GridBagConstraints();
        fieldGbc.gridx = col + 1;
        fieldGbc.gridy = row;
        fieldGbc.gridwidth = fieldSpan;
        fieldGbc.weightx = weightX;
        fieldGbc.fill = GridBagConstraints.HORIZONTAL;
        fieldGbc.insets = new Insets(2, 0, 2, 2);
        grid.add(field, fieldGbc);
    }

    private void configureRegisterColumnWidths(TableColumnModel cols) {
        cols.getColumn(0).setPreferredWidth(62);
        cols.getColumn(1).setPreferredWidth(68);
        cols.getColumn(2).setPreferredWidth(84);
        cols.getColumn(3).setPreferredWidth(168);
    }

    private JComponent buildMemoryCard() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(AeroStyle.PANEL_BG);
        content.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        String[] memCols = new String[] { "Addr", "Decimal", "Hexadecimal", "Binary (16-bit)" };
        memoryTableModel = new DefaultTableModel(memCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (int addr = 0; addr < Memory.SIZE; addr++) {
            memoryTableModel.addRow(new Object[] {
                    String.format("%02d", addr), "0", "0x0000", "0000 0000 0000 0000"
            });
        }

        memoryTable = new JTable(memoryTableModel);
        AeroStyle.styleTable(memoryTable);
        memoryTable.setRowHeight(19);
        memoryTable.setDefaultRenderer(Object.class, new MemoryTableRenderer());
        TableColumnModel cols = memoryTable.getColumnModel();
        cols.getColumn(0).setPreferredWidth(46);
        cols.getColumn(1).setPreferredWidth(68);
        cols.getColumn(2).setPreferredWidth(84);
        cols.getColumn(3).setPreferredWidth(168);

        JScrollPane memScroll = new JScrollPane(memoryTable);
        AeroStyle.styleScrollPane(memScroll);
        content.add(memScroll, BorderLayout.CENTER);

        return AeroStyle.createSectionCard("Main Memory (00-15)", content);
    }

    private JComponent buildRightTabbedPane() {
        rightTabbedPane = new JTabbedPane();
        AeroStyle.styleTabbedPane(rightTabbedPane);
        rightTabbedPane.addTab("Execution Trace & I/O", buildTraceAndIoTab());
        rightTabbedPane.addTab("Instruction Set Reference", buildInstructionReferenceTab());
        return rightTabbedPane;
    }

    private JComponent buildTraceAndIoTab() {
        clearTraceButton = new AeroButton("Clear", AeroIcons.createClearIcon(13));
        clearTraceButton.setMargin(new Insets(1, 7, 1, 7));
        clearTraceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                traceDisplayStartIndex = engine.getTraceHistory().size();
                traceArea.setText("");
            }
        });

        traceArea = new JTextArea();
        traceArea.setEditable(false);
        traceArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        traceArea.setForeground(AeroStyle.TEXT_PRIMARY);
        traceArea.setBackground(AeroStyle.PANEL_BG);
        traceArea.setLineWrap(false);
        traceArea.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        JScrollPane traceScroll = new JScrollPane(traceArea);
        AeroStyle.styleScrollPane(traceScroll);
        JPanel traceBody = new JPanel(new BorderLayout());
        traceBody.setBackground(AeroStyle.PANEL_BG);
        traceBody.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        traceBody.add(traceScroll, BorderLayout.CENTER);
        JPanel traceCard = AeroStyle.createSectionCard("Execution Trace", traceBody, clearTraceButton);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(AeroStyle.MONO_FONT);
        outputArea.setForeground(AeroStyle.TEXT_PRIMARY);
        outputArea.setBackground(new Color(250, 252, 255));
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        JScrollPane outputScroll = new JScrollPane(outputArea);
        AeroStyle.styleScrollPane(outputScroll);
        JPanel ioBody = new JPanel(new BorderLayout());
        ioBody.setBackground(AeroStyle.PANEL_BG);
        ioBody.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        ioBody.add(outputScroll, BorderLayout.CENTER);
        JPanel ioCard = AeroStyle.createSectionCard("I/O Console", ioBody);

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, traceCard, ioCard);
        rightSplit.setDividerSize(6);
        rightSplit.setResizeWeight(0.64);
        rightSplit.setDividerLocation(390);
        rightSplit.setBorder(null);
        rightSplit.setOpaque(false);
        rightSplit.setContinuousLayout(true);

        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        container.add(rightSplit, BorderLayout.CENTER);
        return container;
    }

    private JComponent buildInstructionReferenceTab() {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(AeroStyle.CLIENT_BG);
        container.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        String[] columns = SamplePrograms.getInstructionReferenceColumns();
        String[][] rows = SamplePrograms.getInstructionReferenceRows();
        DefaultTableModel refModel = new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable refTable = new JTable(refModel);
        AeroStyle.styleTable(refTable);
        refTable.setRowHeight(24);
        refTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        refTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont((column == 0 || column == 3) ? new Font("Consolas", Font.PLAIN, 11) : new Font("Segoe UI", Font.PLAIN, 11));
                if (!isSelected) {
                    comp.setBackground(row % 2 == 0 ? AeroStyle.PANEL_BG : new Color(248, 250, 253));
                    comp.setForeground(AeroStyle.TEXT_PRIMARY);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
                return comp;
            }
        });

        TableColumnModel cols = refTable.getColumnModel();
        if (cols.getColumnCount() >= 4) {
            cols.getColumn(0).setPreferredWidth(114);
            cols.getColumn(1).setPreferredWidth(72);
            cols.getColumn(2).setPreferredWidth(174);
            cols.getColumn(3).setPreferredWidth(110);
        }

        JScrollPane refScroll = new JScrollPane(refTable);
        AeroStyle.styleScrollPane(refScroll);
        JPanel isaCard = AeroStyle.createSectionCard("Instruction Set Reference", refScroll);

        container.add(isaCard, BorderLayout.CENTER);
        return container;
    }

    private JPanel buildStatusBar() {
        JPanel statusBar = AeroStyle.createStatusBar();
        statusBar.setLayout(new BorderLayout(8, 0));
        statusBar.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));

        statusMessageLabel = new JLabel("Ready");
        statusMessageLabel.setFont(AeroStyle.UI_FONT);
        statusMessageLabel.setForeground(AeroStyle.TEXT_PRIMARY);

        cycleCounterLabel = new JLabel("Cycles: 0  |  Instructions: 0");
        cycleCounterLabel.setFont(AeroStyle.UI_FONT_BOLD);
        cycleCounterLabel.setForeground(AeroStyle.HEADER_TEXT);

        statusBar.add(statusMessageLabel, BorderLayout.CENTER);
        statusBar.add(cycleCounterLabel, BorderLayout.EAST);
        return statusBar;
    }

    private void initAutoRunTimer() {
        autoRunTimer = new Timer(DEFAULT_DELAY_MS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (engine.getCpu().isHalted() || engine.getLastError() != null || !engine.isProgramLoaded()) {
                    stopAutoRun();
                    updateControlStates();
                    return;
                }
                executeSingleStep();
            }
        });
        autoRunTimer.setCoalesce(true);
    }

    private void loadInitialPreset() {
        if (!presets.isEmpty()) {
            updatingPresets = true;
            presetCombo.setSelectedIndex(0);
            updatingPresets = false;
            applySelectedPreset();
        } else {
            refreshAllViews();
        }
    }

    private void applySelectedPreset() {
        int idx = presetCombo.getSelectedIndex();
        if (idx < 0 || idx >= presets.size()) {
            return;
        }
        stopAutoRun();

        SamplePrograms.PresetProgram preset = presets.get(idx);
        editorArea.setText(preset.getSourceCode());
        editorArea.setCaretPosition(0);
        inputQueueField.setText(preset.getDefaultInputQueue());
        loadProgramFromEditor();
    }

    private boolean loadProgramFromEditor() {
        traceDisplayStartIndex = 0;
        uiParseException = null;
        consoleErrorLines.clear();
        try {
            engine.loadProgram(editorArea.getText());
            setStatusMessage("Ready (" + engine.getInstructionCount() + " instructions loaded)");
            refreshAllViews();
            return true;
        } catch (SimulatorException ex) {
            uiParseException = ex;
            consoleErrorLines.add("[FAULT] " + ex.formatSummary());
            setStatusMessage("Parse Error [" + ex.getCategory() + "] at PC=" + ex.getProgramCounter());
            refreshAllViews();
            showErrorDialog("Assembly Syntax Error", ex);
            return false;
        }
    }

    private void showErrorDialog(String title, SimulatorException ex) {
        if (!suppressErrorDialogs && ex != null) {
            AeroDialog.showError(frame, title, ex.formatSummary());
        }
    }

    private void toggleRunPause() {
        if (autoRunTimer != null && autoRunTimer.isRunning()) {
            pauseAutoRun();
        } else {
            startAutoRun();
        }
    }

    private void startAutoRun() {
        if (!engine.isProgramLoaded()) {
            if (!loadProgramFromEditor()) {
                return;
            }
        }
        if (engine.getCpu().isHalted() || engine.getLastError() != null) {
            return;
        }
        autoRunTimer.setDelay(delaySlider.getValue());
        autoRunTimer.start();
        setStatusMessage("Running (" + delaySlider.getValue() + " ms/cycle)");
        refreshAllViews();
    }

    private void pauseAutoRun() {
        stopAutoRun();
        setStatusMessage("Paused (PC=" + engine.getCpu().getProgramCounter() + ")");
        refreshAllViews();
    }

    private void stopAutoRun() {
        if (autoRunTimer != null && autoRunTimer.isRunning()) {
            autoRunTimer.stop();
        }
    }

    private void resetSimulator() {
        stopAutoRun();
        traceDisplayStartIndex = 0;
        uiParseException = null;
        consoleErrorLines.clear();
        engine.reset();
        setStatusMessage("Reset (PC=0)");
        refreshAllViews();
    }

    private SimulatorEngine.InputProvider createInputProvider() {
        return new SimulatorEngine.InputProvider() {
            @Override
            public int readInteger(String registerName, int pc) throws SimulatorException {
                return consumeOrPromptInput(registerName, pc);
            }
        };
    }

    private int consumeOrPromptInput(String registerName, int pc) throws SimulatorException {
        String rawQueue = inputQueueField.getText();
        List<String> tokens = tokenizeInputQueue(rawQueue);
        if (!tokens.isEmpty()) {
            String first = tokens.get(0);
            StringBuilder remaining = new StringBuilder();
            for (int i = 1; i < tokens.size(); i++) {
                if (i > 1) {
                    remaining.append(", ");
                }
                remaining.append(tokens.get(i));
            }
            inputQueueField.setText(remaining.toString());
            return parseIntegerInput(first, registerName, pc);
        }

        boolean wasRunning = autoRunTimer != null && autoRunTimer.isRunning();
        if (wasRunning) {
            autoRunTimer.stop();
        }
        String prompted = AeroDialog.showInput(
                frame,
                "Program Input Required",
                "Enter integer for " + registerName + " (PC=" + pc + "):");
        if (prompted == null || prompted.trim().isEmpty()) {
            throw new SimulatorException(
                    SimulatorException.ErrorCategory.INPUT,
                    pc,
                    "Input cancelled or empty while reading into " + registerName + ".");
        }
        int parsed = parseIntegerInput(prompted.trim(), registerName, pc);
        if (wasRunning) {
            autoRunTimer.start();
        }
        return parsed;
    }

    private List<String> tokenizeInputQueue(String text) {
        List<String> tokens = new ArrayList<String>();
        if (text == null) {
            return tokens;
        }
        String[] parts = text.trim().split("[,\\s]+");
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (!part.isEmpty()) {
                tokens.add(part);
            }
        }
        return tokens;
    }

    private int parseIntegerInput(String token, String registerName, int pc) throws SimulatorException {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException ex) {
            throw new SimulatorException(
                    SimulatorException.ErrorCategory.INPUT,
                    pc,
                    "Expected integer for " + registerName + ", got '" + token + "'.");
        }
    }

    private void refreshAllViews() {
        CPU cpu = engine.getCpu();
        Memory memory = engine.getMemory();
        ALU alu = engine.getAlu();
        SimulatorException activeError = engine.getLastError() != null ? engine.getLastError() : uiParseException;
        boolean running = autoRunTimer != null && autoRunTimer.isRunning();

        pcField.setText(String.valueOf(cpu.getProgramCounter()));
        String ir = cpu.getInstructionRegister();
        irField.setText(ir == null || ir.trim().isEmpty() ? "(IDLE)" : ir);
        marField.setText(String.valueOf(memory.getMar()));
        mbrField.setText(memory.getMbr() + " (" + Memory.toHexWord(memory.getMbr()) + ")");
        memOpField.setText(memory.getLastOperation());
        flagsField.setText("Z=" + (alu.isZeroFlag() ? "1" : "0") + "  N=" + (alu.isNegativeFlag() ? "1" : "0"));

        String statusText;
        Color statusColor = STATUS_NORMAL_COLOR;
        if (activeError != null) {
            statusText = "FAULT";
            statusColor = STATUS_FAULT_COLOR;
        } else if (cpu.isHalted()) {
            statusText = "HALTED";
        } else if (running) {
            statusText = "RUNNING";
        } else if (engine.getCycleCount() > 0) {
            statusText = "PAUSED";
        } else {
            statusText = engine.isProgramLoaded() ? "READY" : "UNLOADED";
        }
        cpuStatusField.setText(statusText);
        cpuStatusField.setForeground(statusColor);

        for (int i = 0; i < CPU.REGISTER_COUNT; i++) {
            int val = cpu.getRegisterByIndex(i);
            registerTableModel.setValueAt("R" + (i + 1), i, 0);
            registerTableModel.setValueAt(String.valueOf(val), i, 1);
            registerTableModel.setValueAt(Memory.toHexWord(val), i, 2);
            registerTableModel.setValueAt(Memory.toBinaryWord(val), i, 3);
        }
        registerTable.repaint();

        for (int addr = 0; addr < Memory.SIZE; addr++) {
            int val = memory.peek(addr);
            memoryTableModel.setValueAt(String.format("%02d", addr), addr, 0);
            memoryTableModel.setValueAt(String.valueOf(val), addr, 1);
            memoryTableModel.setValueAt(Memory.toHexWord(val), addr, 2);
            memoryTableModel.setValueAt(Memory.toBinaryWord(val), addr, 3);
        }
        memoryTable.repaint();

        List<StepRecord> history = engine.getTraceHistory();
        StringBuilder traceSb = new StringBuilder();
        for (int i = traceDisplayStartIndex; i < history.size(); i++) {
            if (traceSb.length() > 0) {
                traceSb.append('\n');
            }
            traceSb.append(history.get(i).formatTraceLine());
        }
        traceArea.setText(traceSb.toString());
        if (traceSb.length() > 0) {
            int lastTraceLineStart = traceSb.lastIndexOf("\n") + 1;
            traceArea.setCaretPosition(Math.max(0, lastTraceLineStart));
        }

        List<String> outputs = engine.getOutputLog();
        StringBuilder outSb = new StringBuilder();
        for (int i = 0; i < outputs.size(); i++) {
            if (outSb.length() > 0) {
                outSb.append('\n');
            }
            outSb.append(outputs.get(i));
        }
        for (int i = 0; i < consoleErrorLines.size(); i++) {
            if (outSb.length() > 0) {
                outSb.append('\n');
            }
            outSb.append(consoleErrorLines.get(i));
        }
        outputArea.setText(outSb.toString());
        if (outSb.length() > 0) {
            int lastOutputLineStart = outSb.lastIndexOf("\n") + 1;
            outputArea.setCaretPosition(Math.max(0, lastOutputLineStart));
        }

        updateProgressBar(activeError, running, cpu.isHalted());
        updateEditorHighlights();
        cycleCounterLabel.setText(
                "Cycles: " + engine.getCycleCount() + "  |  Instructions: " + engine.getInstructionCount());
        updateControlStates();
    }

    private void updateProgressBar(SimulatorException activeError, boolean running, boolean halted) {
        int total = Math.max(1, engine.getInstructionCount());
        int pc = engine.getCpu().getProgramCounter();
        if (activeError != null) {
            progressBar.setFaulted(true);
            progressBar.setRunning(false);
            progressBar.setProgress(Math.max(1, Math.min(pc + 1, total)), total);
            progressBar.setStatusText("Fault");
        } else if (halted) {
            progressBar.setFaulted(false);
            progressBar.setRunning(false);
            progressBar.setProgress(total, total);
            progressBar.setStatusText(total + " / " + total);
        } else {
            int completed = Math.min(pc, total);
            progressBar.setFaulted(false);
            progressBar.setRunning(running);
            progressBar.setProgress(completed, total);
            progressBar.setStatusText(completed + " / " + total);
        }
    }

    private void updateEditorHighlights() {
        Highlighter highlighter = editorArea.getHighlighter();
        highlighter.removeAllHighlights();

        int faultLine = resolveFaultLineNumber();
        int pcLine = engine.getCurrentSourceLineNumber();

        if (faultLine >= 1 && faultLine <= editorArea.getLineCount()) {
            addLineHighlight(highlighter, faultLine,
                    AeroStyle.HIGHLIGHT_FAULT_BG, AeroStyle.HIGHLIGHT_FAULT_BORDER);
        }
        if (pcLine >= 1 && pcLine <= editorArea.getLineCount() && pcLine != faultLine) {
            addLineHighlight(highlighter, pcLine,
                    AeroStyle.HIGHLIGHT_PC_BG, AeroStyle.HIGHLIGHT_PC_BORDER);
        }
        editorGutter.refreshGutter();
    }

    private int resolveFaultLineNumber() {
        int faultLine = engine.getFaultSourceLineNumber();
        if (faultLine > 0) {
            return faultLine;
        }
        if (uiParseException != null) {
            String detail = uiParseException.getDetail();
            if (detail != null && detail.startsWith("Line ")) {
                int colon = detail.indexOf(':');
                if (colon > 5) {
                    try {
                        return Integer.parseInt(detail.substring(5, colon).trim());
                    } catch (NumberFormatException ex) {
                    }
                }
            }
            int pc = uiParseException.getProgramCounter();
            if (pc >= 0 && pc < editorArea.getLineCount()) {
                return pc + 1;
            }
        }
        return -1;
    }

    private void addLineHighlight(Highlighter highlighter, int oneBasedLine, Color bg, Color border) {
        try {
            int start = editorArea.getLineStartOffset(oneBasedLine - 1);
            int end = editorArea.getLineEndOffset(oneBasedLine - 1);
            highlighter.addHighlight(start, end, new FullLineHighlightPainter(bg, border));
        } catch (BadLocationException ex) {
        }
    }

    private void updateControlStates() {
        boolean running = autoRunTimer != null && autoRunTimer.isRunning();
        boolean loaded = engine.isProgramLoaded();
        boolean halted = engine.getCpu().isHalted();
        boolean hasError = engine.getLastError() != null;

        boolean canStepOrRun = !running && loaded && !halted && !hasError;
        boolean canReset = !running && loaded;

        presetCombo.setEnabled(!running);
        loadButton.setEnabled(!running);
        stepButton.setEnabled(canStepOrRun);
        if (running) {
            runToggleButton.setText("Pause");
            runToggleButton.setIcon(pauseIcon);
            runToggleButton.setEnabled(true);
        } else {
            runToggleButton.setText("Run");
            runToggleButton.setIcon(playIcon);
            runToggleButton.setEnabled(canStepOrRun);
        }
        resetButton.setEnabled(canReset);
        editorArea.setEditable(!running);
    }

    private void setStatusMessage(String msg) {
        statusMessageLabel.setText(msg);
    }

    private void handleWindowClose() {
        stopAutoRun();
        if (progressBar != null) {
            progressBar.stopAnimation();
        }
        frame.dispose();
        System.exit(0);
    }

    private static final class FullLineHighlightPainter implements Highlighter.HighlightPainter {
        private final Color fillColor;
        private final Color borderColor;

        FullLineHighlightPainter(Color fillColor, Color borderColor) {
            this.fillColor = fillColor;
            this.borderColor = borderColor;
        }

        @Override
        public void paint(Graphics g, int offs0, int offs1, Shape bounds, JTextComponent c) {
            if (!(c instanceof JTextArea)) {
                return;
            }
            try {
                JTextArea textArea = (JTextArea) c;
                int lineIndex = textArea.getLineOfOffset(offs0);
                FontMetrics fm = textArea.getFontMetrics(textArea.getFont());
                int lineHeight = fm.getHeight();
                int y = textArea.getInsets().top + lineIndex * lineHeight;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(fillColor);
                g2.fillRect(0, y, c.getWidth(), lineHeight);
                g2.setColor(borderColor);
                g2.drawLine(0, y, c.getWidth() - 1, y);
                g2.drawLine(0, y + lineHeight - 1, c.getWidth() - 1, y + lineHeight - 1);
                g2.dispose();
            } catch (BadLocationException ex) {
            }
        }
    }

    private final class EditorLineGutter extends JComponent {
        private static final int MIN_WIDTH = 48;

        EditorLineGutter() {
            setFont(AeroStyle.CODE_FONT);
            setOpaque(true);
            setBackground(new Color(242, 246, 251));
        }

        void refreshGutter() {
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            int lines = Math.max(1, editorArea.getLineCount());
            FontMetrics fm = getFontMetrics(editorArea.getFont());
            int digits = String.valueOf(lines).length();
            int width = Math.max(MIN_WIDTH, 24 + digits * fm.charWidth('9') + 8);
            int height = Math.max(editorArea.getPreferredSize().height, lines * fm.getHeight() + 12);
            return new Dimension(width, height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            g2.setColor(getBackground());
            g2.fillRect(0, 0, width, height);
            g2.setColor(AeroStyle.BORDER_COLOR);
            g2.drawLine(width - 1, 0, width - 1, height);

            FontMetrics fm = editorArea.getFontMetrics(editorArea.getFont());
            int lineHeight = fm.getHeight();
            int topInset = editorArea.getInsets().top;
            int lineCount = Math.max(1, editorArea.getLineCount());
            int pcLine = engine.getCurrentSourceLineNumber();
            int faultLine = resolveFaultLineNumber();

            g2.setFont(editorArea.getFont());
            for (int line = 1; line <= lineCount; line++) {
                int y = topInset + (line - 1) * lineHeight;
                boolean isFault = line == faultLine;
                boolean isPc = line == pcLine && !isFault;

                if (isFault) {
                    g2.setColor(AeroStyle.HIGHLIGHT_FAULT_BG);
                    g2.fillRect(0, y, width - 1, lineHeight);
                    g2.setColor(AeroStyle.HIGHLIGHT_FAULT_BORDER);
                    g2.fillOval(5, y + (lineHeight - 9) / 2, 9, 9);
                } else if (isPc) {
                    g2.setColor(AeroStyle.HIGHLIGHT_PC_BG);
                    g2.fillRect(0, y, width - 1, lineHeight);
                    int cy = y + lineHeight / 2;
                    Polygon arrow = new Polygon();
                    arrow.addPoint(5, cy - 4);
                    arrow.addPoint(13, cy);
                    arrow.addPoint(5, cy + 4);
                    g2.setColor(new Color(40, 118, 200));
                    g2.fillPolygon(arrow);
                }

                String numStr = String.valueOf(line);
                int textX = width - 8 - fm.stringWidth(numStr);
                int textY = y + fm.getAscent();
                g2.setColor(isFault ? new Color(165, 24, 24) : (isPc ? AeroStyle.HEADER_TEXT : AeroStyle.TEXT_MUTED));
                g2.drawString(numStr, textX, textY);
            }
            g2.dispose();
        }
    }

    private final class RegisterTableRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int lastReg = engine.getCpu().getLastModifiedRegister();
            setFont(column == 0 ? AeroStyle.MONO_FONT_BOLD : AeroStyle.MONO_FONT);
            setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
            if (!isSelected) {
                if (row == lastReg) {
                    comp.setBackground(AeroStyle.HIGHLIGHT_REG_BG);
                } else {
                    comp.setBackground(row % 2 == 0 ? AeroStyle.PANEL_BG : new Color(248, 250, 253));
                }
                comp.setForeground(AeroStyle.TEXT_PRIMARY);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            return comp;
        }
    }

    private final class MemoryTableRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            Memory memory = engine.getMemory();
            int lastMod = memory.getLastModifiedAddress();
            int mar = memory.getMar();
            boolean activeMar = (row == mar) && !"IDLE".equals(memory.getLastOperation());

            setFont(column == 0 ? AeroStyle.MONO_FONT_BOLD : AeroStyle.MONO_FONT);
            setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);

            if (!isSelected) {
                if (row == lastMod) {
                    comp.setBackground(AeroStyle.HIGHLIGHT_MEM_BG);
                } else if (activeMar) {
                    comp.setBackground(AeroStyle.HIGHLIGHT_PC_BG);
                } else {
                    comp.setBackground(row % 2 == 0 ? AeroStyle.PANEL_BG : new Color(248, 250, 253));
                }
                comp.setForeground(AeroStyle.TEXT_PRIMARY);
            }

            if (activeMar && column == 0) {
                Border marBorder = BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AeroStyle.HIGHLIGHT_PC_BORDER, 1),
                        BorderFactory.createEmptyBorder(0, 5, 0, 5));
                setBorder(marBorder);
            } else {
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            }
            return comp;
        }
    }
}

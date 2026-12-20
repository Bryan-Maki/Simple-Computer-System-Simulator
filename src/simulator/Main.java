package simulator;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            System.err.println("Could not set cross-platform look and feel: " + ex.getMessage());
        }
        AeroStyle.applyGlobalDefaults();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                SimulatorGUI gui = new SimulatorGUI();
                gui.setVisible(true);
            }
        });
    }
}

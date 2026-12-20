package simulator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SamplePrograms {

    public static final class PresetProgram {

        private final String name;
        private final String description;
        private final String sourceCode;
        private final String defaultInputQueue;

        public PresetProgram(String name, String description, String sourceCode, String defaultInputQueue) {
            this.name = name;
            this.description = description;
            this.sourceCode = sourceCode;
            this.defaultInputQueue = defaultInputQueue;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public String getSourceCode() {
            return sourceCode;
        }

        public String getDefaultInputQueue() {
            return defaultInputQueue;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private SamplePrograms() {
    }

    public static List<PresetProgram> getPresets() {
        List<PresetProgram> presets = new ArrayList<PresetProgram>();

        presets.add(new PresetProgram(
            "Demo 1: Arithmetic & Memory",
            "LOAD, ADD, SUB, STORE, LOADM, AND, OR, CMP, OUTPUT, HALT",
            "LOAD R1, 12\n"
                + "LOAD R2, 5\n"
                + "ADD R3, R1, R2\n"
                + "STORE 5, R3\n"
                + "SUB R4, R1, R2\n"
                + "LOADM R1, 5\n"
                + "AND R2, R1, R4\n"
                + "OR R3, R2, R4\n"
                + "CMP R4, R1, R3\n"
                + "OUTPUT R1\n"
                + "OUTPUT R4\n"
                + "HALT",
            ""
        ));

        presets.add(new PresetProgram(
            "Demo 2: Console I/O",
            "INPUT, ADD, SUB, STORE, LOADM, OUTPUT, HALT",
            "INPUT R1\n"
                + "INPUT R2\n"
                + "ADD R3, R1, R2\n"
                + "SUB R4, R1, R2\n"
                + "STORE 2, R3\n"
                + "LOADM R1, 2\n"
                + "OUTPUT R1\n"
                + "OUTPUT R4\n"
                + "HALT",
            "15, 7"
        ));

        presets.add(new PresetProgram(
            "Test 3: Address Out of Bounds",
            "STORE 20, R1",
            "LOAD R1, 42\n"
                + "STORE 20, R1\n"
                + "HALT",
            ""
        ));

        presets.add(new PresetProgram(
            "Test 4: Invalid Register",
            "LOAD R9, 99",
            "LOAD R1, 10\n"
                + "LOAD R9, 99\n"
                + "HALT",
            ""
        ));

        return Collections.unmodifiableList(presets);
    }

    public static String[] getInstructionReferenceColumns() {
        return new String[] { "Format", "Category", "Operation", "Example" };
    }

    public static String[][] getInstructionReferenceRows() {
        return new String[][] {
            { "LOAD Rd, imm", "Data", "Rd = imm", "LOAD R1, 12" },
            { "LOADM Rd, addr", "Memory", "Rd = Mem[addr] (MAR/MBR)", "LOADM R1, 5" },
            { "STORE addr, Rs", "Memory", "Mem[addr] = Rs (MAR/MBR)", "STORE 5, R3" },
            { "ADD Rd, Rs1, Rs2", "Arithmetic", "Rd = Rs1 + Rs2 (Z, N)", "ADD R3, R1, R2" },
            { "SUB Rd, Rs1, Rs2", "Arithmetic", "Rd = Rs1 - Rs2 (Z, N)", "SUB R4, R1, R2" },
            { "AND Rd, Rs1, Rs2", "Logic", "Rd = Rs1 & Rs2 (Z, N)", "AND R2, R1, R4" },
            { "OR Rd, Rs1, Rs2", "Logic", "Rd = Rs1 | Rs2 (Z, N)", "OR R3, R2, R4" },
            { "CMP Rd, Rs1, Rs2", "Compare", "Rd = cmp(Rs1, Rs2) (-1/0/1)", "CMP R4, R1, R3" },
            { "INPUT Rd", "I/O", "Rd = user integer input", "INPUT R1" },
            { "OUTPUT Rs", "I/O", "Print Rs to I/O Console", "OUTPUT R1" },
            { "HALT", "Control", "Stop execution", "HALT" }
        };
    }
}

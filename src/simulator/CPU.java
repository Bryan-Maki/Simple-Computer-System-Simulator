package simulator;

import java.util.Arrays;
import java.util.Locale;

public class CPU {

    public static final int REGISTER_COUNT = 4;

    private final int[] registers = new int[REGISTER_COUNT];
    private int programCounter;
    private String instructionRegister;
    private boolean halted;
    private int lastModifiedRegister;

    public CPU() {
        reset();
    }

    public int resolveRegisterIndex(String registerName, int currentPc) throws SimulatorException {
        if (registerName == null) {
            throw new SimulatorException(
                SimulatorException.ErrorCategory.REGISTER,
                currentPc,
                "Register name cannot be null"
            );
        }
        String normalized = registerName.trim().toUpperCase(Locale.ROOT);
        if ("R1".equals(normalized)) {
            return 0;
        }
        if ("R2".equals(normalized)) {
            return 1;
        }
        if ("R3".equals(normalized)) {
            return 2;
        }
        if ("R4".equals(normalized)) {
            return 3;
        }
        throw new SimulatorException(
            SimulatorException.ErrorCategory.REGISTER,
            currentPc,
            "Invalid register '" + registerName + "' (expected R1, R2, R3, or R4)"
        );
    }

    public int getRegister(String registerName, int currentPc) throws SimulatorException {
        return registers[resolveRegisterIndex(registerName, currentPc)];
    }

    public void setRegister(String registerName, int value, int currentPc) throws SimulatorException {
        int index = resolveRegisterIndex(registerName, currentPc);
        registers[index] = value;
        lastModifiedRegister = index;
    }

    public int getRegisterByIndex(int index) {
        if (index < 0 || index >= REGISTER_COUNT) {
            throw new IndexOutOfBoundsException("Register index out of bounds: " + index);
        }
        return registers[index];
    }

    public int[] registerSnapshot() {
        return Arrays.copyOf(registers, registers.length);
    }

    public int getProgramCounter() {
        return programCounter;
    }

    public void setProgramCounter(int pc) {
        this.programCounter = pc;
    }

    public void incrementProgramCounter() {
        this.programCounter++;
    }

    public String getInstructionRegister() {
        return instructionRegister;
    }

    public void setInstructionRegister(String ir) {
        this.instructionRegister = ir == null ? "" : ir;
    }

    public boolean isHalted() {
        return halted;
    }

    public void setHalted(boolean halted) {
        this.halted = halted;
    }

    public int getLastModifiedRegister() {
        return lastModifiedRegister;
    }

    public void clearLastModifiedRegister() {
        this.lastModifiedRegister = -1;
    }

    public void reset() {
        Arrays.fill(registers, 0);
        this.programCounter = 0;
        this.instructionRegister = "";
        this.halted = false;
        this.lastModifiedRegister = -1;
    }
}

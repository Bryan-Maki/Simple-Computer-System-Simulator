package simulator;

import java.util.Arrays;

public final class Instruction {

    private final int address;
    private final int lineNumber;
    private final String rawText;
    private final String opcode;
    private final String[] operands;

    public Instruction(int address, int lineNumber, String rawText, String opcode, String[] operands) {
        this.address = address;
        this.lineNumber = lineNumber;
        this.rawText = rawText == null ? "" : rawText;
        this.opcode = opcode == null ? "" : opcode;
        this.operands = operands == null ? new String[0] : Arrays.copyOf(operands, operands.length);
    }

    public int getAddress() {
        return address;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getRawText() {
        return rawText;
    }

    public String getOpcode() {
        return opcode;
    }

    public String[] getOperands() {
        return Arrays.copyOf(operands, operands.length);
    }

    public String getOperand(int index) {
        return operands[index];
    }

    public int getOperandCount() {
        return operands.length;
    }

    @Override
    public String toString() {
        return rawText;
    }
}

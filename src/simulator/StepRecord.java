package simulator;

import java.util.Arrays;

public final class StepRecord {

    private final int cycleNumber;
    private final int pcBefore;
    private final int pcAfter;
    private final int sourceLineNumber;
    private final String instructionText;
    private final int mar;
    private final int mbr;
    private final String memoryOperation;
    private final int[] registersAfter;
    private final boolean zeroFlag;
    private final boolean negativeFlag;
    private final Integer outputValue;
    private final boolean halted;
    private final String faultMessage;

    public StepRecord(
            int cycleNumber,
            int pcBefore,
            int pcAfter,
            int sourceLineNumber,
            String instructionText,
            int mar,
            int mbr,
            String memoryOperation,
            int[] registersAfter,
            boolean zeroFlag,
            boolean negativeFlag,
            Integer outputValue,
            boolean halted,
            String faultMessage) {
        this.cycleNumber = cycleNumber;
        this.pcBefore = pcBefore;
        this.pcAfter = pcAfter;
        this.sourceLineNumber = sourceLineNumber;
        this.instructionText = instructionText == null ? "" : instructionText;
        this.mar = mar;
        this.mbr = mbr;
        this.memoryOperation = memoryOperation == null ? "IDLE" : memoryOperation;
        this.registersAfter = registersAfter == null
                ? new int[CPU.REGISTER_COUNT]
                : Arrays.copyOf(registersAfter, registersAfter.length);
        this.zeroFlag = zeroFlag;
        this.negativeFlag = negativeFlag;
        this.outputValue = outputValue;
        this.halted = halted;
        this.faultMessage = faultMessage;
    }

    public int getCycleNumber() {
        return cycleNumber;
    }

    public int getPcBefore() {
        return pcBefore;
    }

    public int getPcAfter() {
        return pcAfter;
    }

    public int getSourceLineNumber() {
        return sourceLineNumber;
    }

    public String getInstructionText() {
        return instructionText;
    }

    public int getMar() {
        return mar;
    }

    public int getMbr() {
        return mbr;
    }

    public String getMemoryOperation() {
        return memoryOperation;
    }

    public int[] getRegistersAfter() {
        return Arrays.copyOf(registersAfter, registersAfter.length);
    }

    public boolean isZeroFlag() {
        return zeroFlag;
    }

    public boolean isNegativeFlag() {
        return negativeFlag;
    }

    public Integer getOutputValue() {
        return outputValue;
    }

    public boolean isHalted() {
        return halted;
    }

    public String getFaultMessage() {
        return faultMessage;
    }

    public String formatTraceLine() {
        int r1 = registersAfter.length > 0 ? registersAfter[0] : 0;
        int r2 = registersAfter.length > 1 ? registersAfter[1] : 0;
        int r3 = registersAfter.length > 2 ? registersAfter[2] : 0;
        int r4 = registersAfter.length > 3 ? registersAfter[3] : 0;
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(
                "C%02d %02d->%02d | %-14s | R1=%-3d R2=%-3d R3=%-3d R4=%-3d | M:%02d=%-3d Z%dN%d",
                Integer.valueOf(cycleNumber),
                Integer.valueOf(pcBefore),
                Integer.valueOf(pcAfter),
                instructionText,
                Integer.valueOf(r1),
                Integer.valueOf(r2),
                Integer.valueOf(r3),
                Integer.valueOf(r4),
                Integer.valueOf(mar),
                Integer.valueOf(mbr),
                Integer.valueOf(zeroFlag ? 1 : 0),
                Integer.valueOf(negativeFlag ? 1 : 0)));
        if (outputValue != null) {
            sb.append(" OUT=").append(outputValue);
        }
        if (faultMessage != null) {
            sb.append(" FAULT: ").append(faultMessage);
        } else if (halted) {
            sb.append(" HALT");
        }
        return sb.toString();
    }
}

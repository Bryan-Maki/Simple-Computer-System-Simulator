package simulator;

import java.util.Arrays;

public class Memory {

    public static final int SIZE = 16;

    private final int[] cells = new int[SIZE];
    private int mar;
    private int mbr;
    private int lastModifiedAddress;
    private int lastAccessedAddress;
    private String lastOperation;

    public Memory() {
        reset();
    }

    public int read(int address, int currentPc) throws SimulatorException {
        if (address < 0 || address >= SIZE) {
            throw new SimulatorException(
                SimulatorException.ErrorCategory.MEMORY,
                currentPc,
                "Memory read address out of bounds: " + address + " (valid range 0.." + (SIZE - 1) + ")"
            );
        }
        this.mar = address;
        this.mbr = cells[address];
        this.lastAccessedAddress = address;
        this.lastOperation = "READ";
        return this.mbr;
    }

    public void write(int address, int value, int currentPc) throws SimulatorException {
        if (address < 0 || address >= SIZE) {
            throw new SimulatorException(
                SimulatorException.ErrorCategory.MEMORY,
                currentPc,
                "Memory write address out of bounds: " + address + " (valid range 0.." + (SIZE - 1) + ")"
            );
        }
        this.mar = address;
        this.mbr = value;
        this.cells[address] = value;
        this.lastModifiedAddress = address;
        this.lastAccessedAddress = address;
        this.lastOperation = "WRITE";
    }

    public int peek(int address) {
        if (address < 0 || address >= SIZE) {
            throw new IndexOutOfBoundsException("Memory address out of bounds: " + address);
        }
        return cells[address];
    }

    public int[] snapshot() {
        return Arrays.copyOf(cells, cells.length);
    }

    public int getSize() {
        return SIZE;
    }

    public int getMar() {
        return mar;
    }

    public int getMbr() {
        return mbr;
    }

    public int getLastModifiedAddress() {
        return lastModifiedAddress;
    }

    public int getLastAccessedAddress() {
        return lastAccessedAddress;
    }

    public String getLastOperation() {
        return lastOperation;
    }

    public void clearStepOperation() {
        this.lastOperation = "IDLE";
    }

    public void reset() {
        Arrays.fill(cells, 0);
        this.mar = 0;
        this.mbr = 0;
        this.lastModifiedAddress = -1;
        this.lastAccessedAddress = -1;
        this.lastOperation = "IDLE";
    }

    public static String toHexWord(int value) {
        return String.format("0x%04X", Integer.valueOf(value & 0xFFFF));
    }

    public static String toBinaryWord(int value) {
        int bitCount = (value >= -32768 && value <= 32767) ? 16 : 32;
        StringBuilder sb = new StringBuilder(bitCount + (bitCount / 4) - 1);
        for (int i = bitCount - 1; i >= 0; i--) {
            sb.append(((value >>> i) & 1) == 1 ? '1' : '0');
            if (i > 0 && i % 4 == 0) {
                sb.append(' ');
            }
        }
        return sb.toString();
    }
}

package simulator;

public class ALU {

    private boolean zeroFlag;
    private boolean negativeFlag;
    private String lastOperation;
    private int lastResult;

    public ALU() {
        reset();
    }

    public int add(int left, int right) {
        int result = left + right;
        updateState("ADD", result);
        return result;
    }

    public int subtract(int left, int right) {
        int result = left - right;
        updateState("SUB", result);
        return result;
    }

    public int bitwiseAnd(int left, int right) {
        int result = left & right;
        updateState("AND", result);
        return result;
    }

    public int bitwiseOr(int left, int right) {
        int result = left | right;
        updateState("OR", result);
        return result;
    }

    public int compare(int left, int right) {
        int result;
        if (left > right) {
            result = 1;
        } else if (left < right) {
            result = -1;
        } else {
            result = 0;
        }
        updateState("CMP", result);
        return result;
    }

    private void updateState(String operation, int result) {
        this.lastOperation = operation;
        this.lastResult = result;
        this.zeroFlag = (result == 0);
        this.negativeFlag = (result < 0);
    }

    public boolean isZeroFlag() {
        return zeroFlag;
    }

    public boolean isNegativeFlag() {
        return negativeFlag;
    }

    public String getLastOperation() {
        return lastOperation;
    }

    public int getLastResult() {
        return lastResult;
    }

    public void reset() {
        this.zeroFlag = false;
        this.negativeFlag = false;
        this.lastOperation = "IDLE";
        this.lastResult = 0;
    }
}

package simulator;

public class SimulatorException extends Exception {

    public enum ErrorCategory {
        SYNTAX,
        OPCODE,
        REGISTER,
        MEMORY,
        INPUT,
        EXECUTION
    }

    private final ErrorCategory category;
    private final int programCounter;
    private final String detail;

    public SimulatorException(ErrorCategory category, int programCounter, String detail) {
        super(buildSummary(category, programCounter, detail));
        this.category = category;
        this.programCounter = programCounter;
        this.detail = detail;
    }

    private static String buildSummary(ErrorCategory category, int programCounter, String detail) {
        String catName = category == null ? "UNKNOWN" : category.name();
        String msg = detail == null ? "" : detail;
        return "[" + catName + "] PC=" + programCounter + ": " + msg;
    }

    public ErrorCategory getCategory() {
        return category;
    }

    public int getProgramCounter() {
        return programCounter;
    }

    public String getDetail() {
        return detail;
    }

    public String formatSummary() {
        return buildSummary(category, programCounter, detail);
    }
}

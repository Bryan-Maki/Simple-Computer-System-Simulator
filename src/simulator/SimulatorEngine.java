package simulator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class SimulatorEngine {

    public interface InputProvider {
        int readInteger(String registerName, int pc) throws SimulatorException;
    }

    private final CPU cpu;
    private final Memory memory;
    private final ALU alu;
    private final ProgramParser parser;
    private final List<Instruction> program;
    private final List<StepRecord> traceHistory;
    private final List<String> outputLog;

    private int cycleCount;
    private SimulatorException lastError;
    private boolean programLoaded;
    private int faultSourceLineNumber;

    public SimulatorEngine() {
        this.cpu = new CPU();
        this.memory = new Memory();
        this.alu = new ALU();
        this.parser = new ProgramParser();
        this.program = new ArrayList<Instruction>();
        this.traceHistory = new ArrayList<StepRecord>();
        this.outputLog = new ArrayList<String>();
        this.cycleCount = 0;
        this.lastError = null;
        this.programLoaded = false;
        this.faultSourceLineNumber = -1;
    }

    public void loadProgram(String sourceCode) throws SimulatorException {
        reset();
        this.program.clear();
        this.programLoaded = false;

        try {
            List<Instruction> parsed = parser.parse(sourceCode);
            if (parsed.isEmpty()) {
                throw new SimulatorException(
                    SimulatorException.ErrorCategory.SYNTAX,
                    0,
                    "Program contains no instructions"
                );
            }
            this.program.addAll(parsed);
            this.programLoaded = true;
            this.lastError = null;
            this.faultSourceLineNumber = -1;
        } catch (SimulatorException ex) {
            this.lastError = ex;
            this.faultSourceLineNumber = -1;
            throw ex;
        }
    }

    public StepRecord step(InputProvider inputProvider) throws SimulatorException {
        if (!programLoaded) {
            throw new SimulatorException(
                SimulatorException.ErrorCategory.EXECUTION,
                0,
                "No program is currently loaded"
            );
        }
        if (cpu.isHalted()) {
            throw new SimulatorException(
                SimulatorException.ErrorCategory.EXECUTION,
                cpu.getProgramCounter(),
                "CPU is halted; reset or reload program to continue"
            );
        }

        cpu.clearLastModifiedRegister();
        memory.clearStepOperation();

        int fetchPc = cpu.getProgramCounter();
        int nextCycle = cycleCount + 1;

        if (fetchPc < 0 || fetchPc >= program.size()) {
            cpu.setHalted(true);
            cpu.setInstructionRegister("END_OF_PROGRAM");
            SimulatorException fault = new SimulatorException(
                SimulatorException.ErrorCategory.EXECUTION,
                fetchPc,
                "Execution reached PC=" + fetchPc + " without HALT instruction"
            );
            lastError = fault;
            faultSourceLineNumber = -1;
            cycleCount = nextCycle;
            StepRecord faultRecord = new StepRecord(
                nextCycle,
                fetchPc,
                fetchPc,
                -1,
                "<END OF PROGRAM>",
                memory.getMar(),
                memory.getMbr(),
                memory.getLastOperation(),
                cpu.registerSnapshot(),
                alu.isZeroFlag(),
                alu.isNegativeFlag(),
                null,
                true,
                fault.formatSummary()
            );
            traceHistory.add(faultRecord);
            throw fault;
        }

        Instruction instr = program.get(fetchPc);
        cpu.setInstructionRegister(instr.getRawText());
        cpu.incrementProgramCounter();

        Integer outputValue = null;

        try {
            outputValue = executeInstruction(instr, fetchPc, inputProvider);
            cycleCount = nextCycle;
            StepRecord record = new StepRecord(
                nextCycle,
                fetchPc,
                cpu.getProgramCounter(),
                instr.getLineNumber(),
                instr.getRawText(),
                memory.getMar(),
                memory.getMbr(),
                memory.getLastOperation(),
                cpu.registerSnapshot(),
                alu.isZeroFlag(),
                alu.isNegativeFlag(),
                outputValue,
                cpu.isHalted(),
                null
            );
            traceHistory.add(record);
            return record;
        } catch (SimulatorException ex) {
            cpu.setHalted(true);
            lastError = ex;
            faultSourceLineNumber = instr.getLineNumber();
            cycleCount = nextCycle;
            StepRecord faultRecord = new StepRecord(
                nextCycle,
                fetchPc,
                cpu.getProgramCounter(),
                instr.getLineNumber(),
                instr.getRawText(),
                memory.getMar(),
                memory.getMbr(),
                memory.getLastOperation(),
                cpu.registerSnapshot(),
                alu.isZeroFlag(),
                alu.isNegativeFlag(),
                null,
                true,
                ex.formatSummary()
            );
            traceHistory.add(faultRecord);
            throw ex;
        }
    }

    private Integer executeInstruction(Instruction instr, int fetchPc, InputProvider inputProvider)
            throws SimulatorException {
        String opcode = instr.getOpcode();
        if ("LOAD".equals(opcode)) {
            int immediate = Integer.parseInt(instr.getOperand(1));
            cpu.setRegister(instr.getOperand(0), immediate, fetchPc);
            return null;
        }
        if ("LOADM".equals(opcode)) {
            cpu.resolveRegisterIndex(instr.getOperand(0), fetchPc);
            int address = Integer.parseInt(instr.getOperand(1));
            int value = memory.read(address, fetchPc);
            cpu.setRegister(instr.getOperand(0), value, fetchPc);
            return null;
        }
        if ("STORE".equals(opcode)) {
            int address = Integer.parseInt(instr.getOperand(0));
            int value = cpu.getRegister(instr.getOperand(1), fetchPc);
            memory.write(address, value, fetchPc);
            return null;
        }
        if ("ADD".equals(opcode)) {
            int left = cpu.getRegister(instr.getOperand(1), fetchPc);
            int right = cpu.getRegister(instr.getOperand(2), fetchPc);
            int result = alu.add(left, right);
            cpu.setRegister(instr.getOperand(0), result, fetchPc);
            return null;
        }
        if ("SUB".equals(opcode)) {
            int left = cpu.getRegister(instr.getOperand(1), fetchPc);
            int right = cpu.getRegister(instr.getOperand(2), fetchPc);
            int result = alu.subtract(left, right);
            cpu.setRegister(instr.getOperand(0), result, fetchPc);
            return null;
        }
        if ("AND".equals(opcode)) {
            int left = cpu.getRegister(instr.getOperand(1), fetchPc);
            int right = cpu.getRegister(instr.getOperand(2), fetchPc);
            int result = alu.bitwiseAnd(left, right);
            cpu.setRegister(instr.getOperand(0), result, fetchPc);
            return null;
        }
        if ("OR".equals(opcode)) {
            int left = cpu.getRegister(instr.getOperand(1), fetchPc);
            int right = cpu.getRegister(instr.getOperand(2), fetchPc);
            int result = alu.bitwiseOr(left, right);
            cpu.setRegister(instr.getOperand(0), result, fetchPc);
            return null;
        }
        if ("CMP".equals(opcode)) {
            int left = cpu.getRegister(instr.getOperand(1), fetchPc);
            int right = cpu.getRegister(instr.getOperand(2), fetchPc);
            int result = alu.compare(left, right);
            cpu.setRegister(instr.getOperand(0), result, fetchPc);
            return null;
        }
        if ("INPUT".equals(opcode)) {
            String regName = instr.getOperand(0);
            cpu.resolveRegisterIndex(regName, fetchPc);
            if (inputProvider == null) {
                throw new SimulatorException(
                    SimulatorException.ErrorCategory.INPUT,
                    fetchPc,
                    "No input provider supplied for INPUT " + regName
                );
            }
            int value = inputProvider.readInteger(regName, fetchPc);
            cpu.setRegister(regName, value, fetchPc);
            return null;
        }
        if ("OUTPUT".equals(opcode)) {
            String regName = instr.getOperand(0);
            int value = cpu.getRegister(regName, fetchPc);
            outputLog.add("OUT [PC=" + fetchPc + ", " + regName.toUpperCase(Locale.ROOT) + "]: " + value);
            return Integer.valueOf(value);
        }
        if ("HALT".equals(opcode)) {
            cpu.setHalted(true);
            return null;
        }
        throw new SimulatorException(
            SimulatorException.ErrorCategory.OPCODE,
            fetchPc,
            "Unsupported opcode '" + opcode + "'"
        );
    }

    public void reset() {
        cpu.reset();
        memory.reset();
        alu.reset();
        traceHistory.clear();
        outputLog.clear();
        cycleCount = 0;
        lastError = null;
        faultSourceLineNumber = -1;
    }

    public CPU getCpu() {
        return cpu;
    }

    public Memory getMemory() {
        return memory;
    }

    public ALU getAlu() {
        return alu;
    }

    public List<Instruction> getProgram() {
        return Collections.unmodifiableList(program);
    }

    public List<StepRecord> getTraceHistory() {
        return Collections.unmodifiableList(traceHistory);
    }

    public List<String> getOutputLog() {
        return Collections.unmodifiableList(outputLog);
    }

    public int getCycleCount() {
        return cycleCount;
    }

    public SimulatorException getLastError() {
        return lastError;
    }

    public boolean isProgramLoaded() {
        return programLoaded;
    }

    public int getInstructionCount() {
        return program.size();
    }

    public int getCurrentSourceLineNumber() {
        if (!programLoaded || cpu.isHalted()) {
            return -1;
        }
        int pc = cpu.getProgramCounter();
        if (pc < 0 || pc >= program.size()) {
            return -1;
        }
        return program.get(pc).getLineNumber();
    }

    public int getFaultSourceLineNumber() {
        return faultSourceLineNumber;
    }
}

package simulator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProgramParser {

    private static final Map<String, Integer> EXPECTED_OPERANDS = createOperandMap();

    private static Map<String, Integer> createOperandMap() {
        Map<String, Integer> map = new HashMap<String, Integer>();
        map.put("LOAD", Integer.valueOf(2));
        map.put("LOADM", Integer.valueOf(2));
        map.put("STORE", Integer.valueOf(2));
        map.put("ADD", Integer.valueOf(3));
        map.put("SUB", Integer.valueOf(3));
        map.put("AND", Integer.valueOf(3));
        map.put("OR", Integer.valueOf(3));
        map.put("CMP", Integer.valueOf(3));
        map.put("INPUT", Integer.valueOf(1));
        map.put("OUTPUT", Integer.valueOf(1));
        map.put("HALT", Integer.valueOf(0));
        return Collections.unmodifiableMap(map);
    }

    public List<Instruction> parse(String sourceCode) throws SimulatorException {
        if (sourceCode == null) {
            throw new SimulatorException(
                SimulatorException.ErrorCategory.SYNTAX,
                0,
                "Program source code cannot be null"
            );
        }

        String[] lines = sourceCode.split("\\r?\\n", -1);
        List<Instruction> instructions = new ArrayList<Instruction>();
        int address = 0;

        for (int i = 0; i < lines.length; i++) {
            int lineNumber = i + 1;
            String trimmed = lines[i].trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            int wsIndex = findFirstWhitespace(trimmed);
            String opcodeToken = wsIndex < 0 ? trimmed : trimmed.substring(0, wsIndex);
            String operandSection = wsIndex < 0 ? "" : trimmed.substring(wsIndex).trim();

            if (opcodeToken.indexOf(',') >= 0) {
                throw new SimulatorException(
                    SimulatorException.ErrorCategory.SYNTAX,
                    address,
                    "Line " + lineNumber + ": Unexpected comma in opcode '" + opcodeToken + "'"
                );
            }

            String opcode = opcodeToken.toUpperCase(Locale.ROOT);
            Integer expectedCount = EXPECTED_OPERANDS.get(opcode);
            if (expectedCount == null) {
                throw new SimulatorException(
                    SimulatorException.ErrorCategory.OPCODE,
                    address,
                    "Line " + lineNumber + ": Unknown opcode '" + opcodeToken + "'"
                );
            }

            String[] operands = parseOperands(operandSection, address, lineNumber);
            if (operands.length != expectedCount.intValue()) {
                throw new SimulatorException(
                    SimulatorException.ErrorCategory.SYNTAX,
                    address,
                    "Line " + lineNumber + ": " + opcode + " requires " + expectedCount + " operand(s), got " + operands.length
                );
            }

            validateIntegerOperands(opcode, operands, address, lineNumber);

            instructions.add(new Instruction(address, lineNumber, trimmed, opcode, operands));
            address++;
        }

        return Collections.unmodifiableList(instructions);
    }

    private int findFirstWhitespace(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

    private String[] parseOperands(String operandSection, int address, int lineNumber) throws SimulatorException {
        if (operandSection.isEmpty()) {
            return new String[0];
        }
        if (operandSection.startsWith(",") || operandSection.endsWith(",")) {
            throw new SimulatorException(
                SimulatorException.ErrorCategory.SYNTAX,
                address,
                "Line " + lineNumber + ": Malformed comma in operands '" + operandSection + "'"
            );
        }

        String[] rawParts = operandSection.split(",", -1);
        String[] operands = new String[rawParts.length];
        for (int i = 0; i < rawParts.length; i++) {
            String operand = rawParts[i].trim();
            if (operand.isEmpty()) {
                throw new SimulatorException(
                    SimulatorException.ErrorCategory.SYNTAX,
                    address,
                    "Line " + lineNumber + ": Empty operand in '" + operandSection + "'"
                );
            }
            if (findFirstWhitespace(operand) >= 0) {
                throw new SimulatorException(
                    SimulatorException.ErrorCategory.SYNTAX,
                    address,
                    "Line " + lineNumber + ": Missing comma between operands in '" + operand + "'"
                );
            }
            operands[i] = operand;
        }
        return operands;
    }

    private void validateIntegerOperands(String opcode, String[] operands, int address, int lineNumber)
            throws SimulatorException {
        if ("LOAD".equals(opcode)) {
            parseIntegerOrThrow(operands[1], "immediate value", address, lineNumber);
        } else if ("LOADM".equals(opcode)) {
            parseIntegerOrThrow(operands[1], "memory address", address, lineNumber);
        } else if ("STORE".equals(opcode)) {
            parseIntegerOrThrow(operands[0], "memory address", address, lineNumber);
        }
    }

    private void parseIntegerOrThrow(String token, String role, int address, int lineNumber)
            throws SimulatorException {
        try {
            Integer.parseInt(token);
        } catch (NumberFormatException ex) {
            throw new SimulatorException(
                SimulatorException.ErrorCategory.SYNTAX,
                address,
                "Line " + lineNumber + ": Invalid integer " + role + " '" + token + "'"
            );
        }
    }
}

package org.compiler.semantic.asm;

import org.compiler.semantic.entity.Quaternion;
import org.compiler.semantic.entity.SymbolTable;
import org.compiler.semantic.util.SemanticUtil;
import org.compiler.token.Word;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/** 将四元式翻译成 MASM 16 位 DOS 汇编。数值槽和数组元素均占一个字。 */
public class AsmCodeGenerator {
    private static final Map<String, String> JUMPS = Map.of(
            "<", "jl", "<=", "jle", ">", "jg", ">=", "jge", "==", "je", "!=", "jne");
    private final Map<String, String> storage = new LinkedHashMap<>();
    private final List<String> data = new ArrayList<>();
    private final List<String> body = new ArrayList<>();
    private SymbolTable symbols;
    private Map<String, Word> fields;
    private int stringIndex;
    private boolean printsNumbers;
    private boolean readsNumbers;

    public List<String> translation(List<Quaternion> codes, SymbolTable symbolTable, int codeStartIndex) {
        symbols = symbolTable;
        fields = SemanticUtil.getStructidToValue();
        storage.clear();
        data.clear();
        body.clear();
        stringIndex = 0;
        printsNumbers = readsNumbers = false;
        Map<String, Integer> sizes = new TreeMap<>();
        for (var variable : symbols.getVarSymbol().values()) {
            if (!variable.containsKey(SymbolTable.Constant.VAR_TYPE)) continue;
            List<Integer> dims = dimensions(variable);
            int size = 1;
            for (int dim : dims) size = Math.multiplyExact(size, dim);
            sizes.put((String) variable.get(SymbolTable.Constant.VAR_NAME), size);
        }
        for (String field : fields.keySet()) {
            int index = trailingIndex(field);
            sizes.merge(base(field), index + 1, Math::max);
        }
        sizes.forEach((name, size) -> {
            if (size <= 0) throw new IllegalArgumentException("数组长度必须为正 " + name);
            String label = "v" + storage.size();
            storage.put(name, label);
            data.add(label + " dw " + (size == 1 ? "0" : size + " dup (0)") + " ; " + name);
        });
        Set<Integer> targets = new HashSet<>();
        for (Quaternion q : codes) {
            if (q.getOp().startsWith("j") || Quaternion.JUMPFALSE.equals(q.getOp())) {
                int target = Integer.parseInt(q.getArg1());
                if (target < codeStartIndex || target > codeStartIndex + codes.size()) {
                    throw new IllegalArgumentException("跳转越界 " + q);
                }
                targets.add(target);
            }
        }
        int index = codeStartIndex;
        for (Quaternion q : codes) {
            if (targets.contains(index)) body.add("label" + index + ":");
            emit(q, index++);
        }
        if (targets.contains(index)) body.add("label" + index + ":");
        List<String> asm = new ArrayList<>(List.of(".model small", ".stack 100h", ".data"));
        asm.addAll(data);
        asm.addAll(List.of(".code", "main proc", "mov ax, @data", "mov ds, ax"));
        asm.addAll(body);
        asm.addAll(List.of("program_exit:", "mov ax, 4c00h", "int 21h", "main endp"));
        if (printsNumbers) asm.addAll(printNumberProc());
        if (readsNumbers) asm.addAll(readNumberProc());
        asm.add("end main");
        return asm;
    }

    @SuppressWarnings("unchecked")
    private static List<Integer> dimensions(Map<String, Object> var) {
        return (List<Integer>) var.getOrDefault(SymbolTable.Constant.NDIM_SIZE, Collections.emptyList());
    }

    private static String base(String field) {
        return field.endsWith("]") ? field.substring(0, field.lastIndexOf('[')) : field;
    }

    private static int trailingIndex(String field) {
        return field.endsWith("]") ? Integer.parseInt(field.substring(field.lastIndexOf('[') + 1, field.length() - 1)) : 0;
    }

    private String location(String name) {
        String label = storage.get(base(name));
        if (label == null) throw new IllegalArgumentException("未知变量或成员 " + name);
        int offset = 2 * trailingIndex(name);
        return offset == 0 ? label : label + "[" + offset + "]";
    }

    private String operand(String value) {
        if (storage.containsKey(base(value))) return location(value);
        try {
            int number = new BigDecimal(value).intValueExact();
            if (number < -32768 || number > 65535) throw new ArithmeticException();
            return Integer.toString(number);
        } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalArgumentException("16 位整数后端无法表示操作数 " + value, e);
        }
    }

    private void emit(Quaternion q, int index) {
        String op = q.getOp(), a = q.getArg1(), b = q.getArg2(), result = q.getRes();
        switch (op) {
            case Quaternion.ASSIGN:
            case "int2float":
                if (fields.containsKey(result) && "char*".equals(fields.get(result).getType())) {
                    body.add("lea ax, " + stringData(a, true));
                } else body.add("mov ax, " + operand(a));
                body.add("mov " + location(result) + ", ax");
                break;
            case "+": case "-": case "*": case "/": case "%":
                body.add("mov ax, " + operand(a));
                if (op.equals("-") && b.equals("/")) body.add("neg ax");
                else if (op.equals("+") || op.equals("-")) body.add((op.equals("+") ? "add" : "sub") + " ax, " + operand(b));
                else {
                    body.add("mov bx, " + operand(b));
                    if (op.equals("*")) body.add("imul bx");
                    else {
                        body.add("cwd");
                        body.add("idiv bx");
                        if (op.equals("%")) body.add("mov ax, dx");
                    }
                }
                body.add("mov " + location(result) + ", ax");
                break;
            case Quaternion.JUMP:
                body.add("jmp label" + a);
                break;
            case Quaternion.JUMPFALSE: case "jnz":
                body.addAll(List.of("mov ax, " + operand(b), "cmp ax, 0",
                        (op.equals("jnz") ? "jne" : "je") + " label" + a));
                break;
            case "j<": case "j<=": case "j>": case "j>=": case "j==": case "j!=":
                body.addAll(List.of("mov ax, " + operand(b), "cmp ax, " + operand(result),
                        JUMPS.get(op.substring(1)) + " label" + a));
                break;
            case "<": case ">": case "<=": case ">=": case "==": case "!=":
                body.addAll(List.of("mov ax, " + operand(a), "cmp ax, " + operand(b), "mov ax, 1",
                        JUMPS.get(op) + " short cmp_done" + index, "dec ax", "cmp_done" + index + ":",
                        "mov " + location(result) + ", ax"));
                break;
            case Quaternion.ADD_SELF: case Quaternion.SUB_SELF:
                body.add((op.equals("++") ? "inc " : "dec ") + (b.equals("/") ? location(result) : arrayElement(result, b)));
                break;
            case Quaternion.ASSIGN_ARR:
                body.add("mov ax, " + arrayElement(a, b));
                body.add("mov " + location(result) + ", ax");
                break;
            case Quaternion.ARR_ASSIGN:
                body.add("mov ax, " + operand(a));
                body.add("mov " + arrayElement(result, b) + ", ax");
                break;
            case Quaternion.PRINTF: case Quaternion.PRINTF_CONST:
                printsNumbers = true;
                body.addAll(List.of("mov ax, " + operand(a), "call print_number"));
                break;
            case "writeChar":
                body.addAll(List.of("mov dx, " + operand(a), "mov ah, 02h", "int 21h"));
                break;
            case "writeLiteral":
                String text = a.replace("\\n", "\r\n").replace("\\t", "\t");
                body.addAll(List.of("mov bx, 1", "lea dx, " + stringData(text, false),
                        "mov cx, " + text.getBytes(StandardCharsets.UTF_8).length, "mov ah, 40h", "int 21h"));
                break;
            case Quaternion.READ: case Quaternion.ARR_READ:
                String type = (String) symbols.lookUpVar(result).get(SymbolTable.Constant.VAR_TYPE);
                if ("char".equals(type) || "char[]".equals(type)) {
                    body.addAll(List.of("mov ah, 01h", "int 21h", "xor ah, ah"));
                } else {
                    readsNumbers = true;
                    body.add("call read_number");
                }
                body.add("mov " + (op.equals(Quaternion.READ) ? location(result) : arrayElement(result, a)) + ", ax");
                break;
            case "return": body.add("jmp program_exit"); break;
            default: throw new IllegalArgumentException("未知四元式 " + q);
        }
    }

    private String arrayElement(String name, String indices) {
        if (name.contains(".")) {
            body.add("mov si, " + operand(indices));
            body.add("shl si, 1");
            return location(name) + "[si]";
        }
        List<Integer> subscripts = Arrays.stream(indices.split(",")).map(Integer::parseInt).collect(Collectors.toList());
        var dims = dimensions(symbols.lookUpVar(name));
        int offset = ArrayOffsetCalc.calculateOffset(dims, subscripts, 2);
        return location(name) + "[" + offset + "]";
    }

    private String stringData(String text, boolean terminated) {
        String label = "str_" + stringIndex++;
        StringJoiner bytes = new StringJoiner(", ");
        for (byte b : text.getBytes(StandardCharsets.UTF_8)) bytes.add(Integer.toString(b & 255));
        if (terminated) bytes.add("0");
        data.add(label + " db " + bytes);
        return label;
    }

    private static List<String> printNumberProc() {
        return List.of("print_number proc", "test ax, ax", "jns magnitude", "neg ax", "push ax",
                "mov dl, 45", "mov ah, 02h", "int 21h", "pop ax", "magnitude:", "xor cx, cx", "mov bx, 10",
                "next_digit:", "xor dx, dx", "div bx", "push dx", "inc cx", "test ax, ax", "jnz next_digit",
                "print_loop:", "pop dx", "add dl, 48", "mov ah, 02h", "int 21h", "loop print_loop", "ret", "print_number endp");
    }

    private static List<String> readNumberProc() {
        return List.of("read_number proc", "xor bx, bx", "xor si, si",
                "read_start:", "mov ah, 01h", "int 21h", "cmp al, 32", "jbe read_start",
                "cmp al, 45", "jne read_digit", "inc si", "read_next:", "mov ah, 01h", "int 21h",
                "read_digit:", "cmp al, 48", "jb read_done", "cmp al, 57", "ja read_done", "sub al, 48",
                "xor ah, ah", "push ax", "mov ax, bx", "mov cx, 10", "mul cx", "pop bx", "add bx, ax",
                "jmp read_next", "read_done:", "mov ax, bx", "test si, si", "jz read_ret", "neg ax",
                "read_ret:", "ret", "read_number endp");
    }
}

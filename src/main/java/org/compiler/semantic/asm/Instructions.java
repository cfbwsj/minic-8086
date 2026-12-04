package org.compiler.semantic.asm;

/**
 * 8086指令集
 * @author flow
 */
public enum Instructions {
    MOV("mov"),
    XCHG("xchg"),
    XLAT("xlat"),
    INT("int"),
    ;

    private final String name;
    public String getName(){
        return name;
    }
    Instructions(String name) {
        this.name = name;
    }
}

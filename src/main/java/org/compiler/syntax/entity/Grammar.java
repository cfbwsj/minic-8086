package org.compiler.syntax.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Grammar {
    public static final String END = "<EOF>";
    public static final String START_CHAR = "E";
    public static final String NULL_CHAR = "$";
    private List<Rule> rules;//产生式集合
    private Set<String> notTerminator;//非终结符
    private Set<String> terminator;//终结符
    private Map<String,List<Rule>> notTerminatorToRules;
}

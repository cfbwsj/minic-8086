package org.compiler.syntax.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Objects;

/**
 * 规则
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Rule {
    private String left;
    private List<String> right;

    /**
     * 判断是否是空产生式
     * @param rule
     * @return
     */
    public static boolean isEmptyRule(Rule rule){
        Objects.requireNonNull(rule,"rule is null");
        if (rule.getRight().size() == 1 && rule.getRight().get(0).equals(Grammar.NULL_CHAR)){
            return true;
        }
        return false;
    }
}

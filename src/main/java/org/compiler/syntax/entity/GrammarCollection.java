package org.compiler.syntax.entity;

import lombok.Data;
import lombok.val;

import java.util.*;

/**
 **/
@Data
public class GrammarCollection {
    private Grammar grammar;
    private Set<String> emptySet; // 能推出空串的非终结符
    private Map<String,Set<String>> first;

    public GrammarCollection(Grammar grammar){
        this.grammar = grammar;
        initAllSetProperties();
        calcEmptySet();
        calcFirstSet();
    }

    /**
     * 计算文法的first集合
     */
    private void calcFirstSet() {
        boolean changed;
        do {
            changed = false;
            for (Rule rule : grammar.getRules()) {
                changed |= first.get(rule.getLeft()).addAll(getFirstOfSomeStr(rule.getRight()));
            }
        } while (changed);
    }

    /**
     * 创建集合属性对象
     */
    private void initAllSetProperties() {
        // empty
        emptySet = new HashSet<>();
        // first
        first = new HashMap<>();
        val notTerminator = grammar.getNotTerminator();
        val terminator = grammar.getTerminator();
        terminator.forEach(symbol->{
            Set<String> value = new HashSet<>();
            value.add(symbol);
            first.put(symbol,value);
        });
        val objects = new HashSet<String>();
        objects.add(Grammar.END);
        first.put(Grammar.END,objects);
        notTerminator.forEach(symbol->{
            first.put(symbol,new HashSet<>());
        });
        //
    }

    /**
     * 计算能推出空串的非终结符
     */
    private void calcEmptySet(){
        val rules = grammar.getRules();
        // step1
        rules.forEach(rule -> {
            val left = rule.getLeft();
            val right = rule.getRight();
            if (right.size() == 1 && right.get(0).equals(Grammar.NULL_CHAR)){
                emptySet.add(left);
            }
        });
        // step2
        while (true){
            int startSize = emptySet.size();
            grammar.getNotTerminatorToRules().forEach((k,innerRules)->{
                if (!emptySet.contains(k)){
                    innerRules.forEach(rule -> {
                        val right = rule.getRight();
                        boolean isShouldAdd = true;
                        for (String s : right) {
                            if (!emptySet.contains(s)){
                                isShouldAdd = false;
                                break;
                            }
                        }
                        if (isShouldAdd){
                            emptySet.add(k);
                        }
                    });
                }
            });
            int end = emptySet.size();
            if (startSize == end){
                break;
            }
        }
    }

    /**
     * 计算某一符号串的first集合
     * @param waitToCalc
     * @return
     */
    public Set<String> getFirstOfSomeStr(List<String> waitToCalc){
        Set<String> result = new HashSet<>();
        for (String symbol : waitToCalc) {
            for (String terminal : first.get(symbol)) {
                if (!Grammar.NULL_CHAR.equals(terminal)) result.add(terminal);
            }
            if (!Grammar.NULL_CHAR.equals(symbol) && !emptySet.contains(symbol)) return result;
        }
        result.add(Grammar.NULL_CHAR);
        return result;
    }
}

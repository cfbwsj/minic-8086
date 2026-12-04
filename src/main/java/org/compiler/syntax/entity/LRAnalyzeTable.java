package org.compiler.syntax.entity;

import lombok.Data;
import lombok.val;

import java.util.*;

/**
 LR分析表
 **/
@Data
public class LRAnalyzeTable {
    private GrammarCollection collection;
    private DFA dfa;
    private int statusCnt; // 状态数量
    private Map<Integer,Map<String,Action>> actions ; // k(状态编号) -> v(k(终结符) -> v(行为))
    private Map<Integer,Map<String,GoTo>> goTos; // k(状态编号) -> v(k(非终结符) -> 下一个状态)
    private Set<String> newTerminator;//终结符
    private Set<String> newNonTerminator;//非终结符
    private LRAnalyzeTable(GrammarCollection collection,DFA dfa){
        this.collection = collection;
        this.dfa = dfa;
        initProperties();
    }

    private void initProperties() {
        statusCnt = dfa.getSize();
        actions = new HashMap<>();
        goTos = new HashMap<>();
        newTerminator = new LinkedHashSet<>();
        newNonTerminator = new LinkedHashSet<>();
        fillOther();
        fillActions(actions);
        fillGoTos(goTos);
    }

    /**
     * 填充辅助集合
     */
    private void fillOther() {
        val grammar = collection.getGrammar();
        newTerminator.addAll(grammar.getTerminator());
        newTerminator.add(Grammar.END);
        newNonTerminator.addAll(grammar.getNotTerminator());
        newNonTerminator.remove(Grammar.START_CHAR); // 移除开始符
    }

    /**
     * 填充action表
     * @param actions
     */
    private void fillActions(Map<Integer, Map<String, Action>> actions) {
        // 1 create
        for (int i = 0; i < statusCnt;i++){
            actions.put(i,new HashMap<>());
        }
        // 2
        val map = dfa.getIdToItemSet();
        map.forEach((id,value)->{
            Map<String,Action> actionMap = LR1ItemSet.generateActionMap(value,collection.getGrammar());
            actions.put(id,actionMap);
        });
        // 3 finish

    }

    /**
     * 填充goto表
     * @param goTos
     */
    private void fillGoTos(Map<Integer, Map<String, GoTo>> goTos){
        // 1 create
        for (int i = 0; i < statusCnt;i++){
            goTos.put(i,new HashMap<>());
        }
        // 2
        val itemSet = dfa.getIdToItemSet();
        itemSet.forEach((id,value)->{
            Map<String,GoTo> goToMap = LR1ItemSet.generateGoTosMap(value,collection.getGrammar());
            goTos.put(id,goToMap);
        });
        // 3 finish
    }

    /**
     * 构造LR1分析表
     * @param dfa
     * @param collection
     * @return
     */
    public static LRAnalyzeTable createByDFA(DFA dfa,GrammarCollection collection){
        if (Objects.isNull(dfa)){
            dfa = DFA.getInstance();
        }
        return new LRAnalyzeTable(collection, dfa);

    }
}

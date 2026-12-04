package org.compiler.syntax.entity;

import lombok.Data;
import lombok.val;

import java.util.*;

/**
 * 项目集
 **/
@Data
public class LR1ItemSet {
    private int id; // 项目集编号
    private Set<LR1Item> itemSet;
    private Map<String,Set<LR1Item>> need; // 状态转移 String为遇到的终结符 Set<LR1Item>为遇到终结符后要转移的项目集
    private Set<String> segSet; // 存储需要转移的字符
    private Map<String,Integer> next;// 存储转移到的状态 String为遇到的终结符


    private LR1ItemSet(){
        itemSet = new LinkedHashSet<>();
        need = new LinkedHashMap<>();
        next = new LinkedHashMap<>();
        segSet = new LinkedHashSet<>();
    }

    public static DFA generateDFA(GrammarCollection set){
        DFA.startConstruction();
        generateFirstLR1ItemSet(set);
        return generateByLR1Items(set);
    }
    /**
     * 根据i0求完dfa
     * @param
     * @return
     */
    public static DFA generateByLR1Items(GrammarCollection collection){
        val grammar = collection.getGrammar();
        val allRules = grammar.getRules();
        val dfa = DFA.getInstance();
        int curId = 0; // 当前分析的项目集
        while(true){//相当于广度优先遍历
            val lr1ItemSet = dfa.getById(curId); // 当前要处理的项目集
            val segSet = lr1ItemSet.segSet;//Set<String>类型
            val need = lr1ItemSet.need;//Map<String,Set<LR1Item>>类型
            segSet.forEach(transform->{//处理每一个遇到的终结符
                val temp = new LR1ItemSet();//会产生的新状态 项目集
                val itemSet = need.get(transform);//遇到transform后会转移到的项目集合
                itemSet.forEach(one->{
                    val newItem = LR1Item.LR1ItemToLR1Item(one);//点移动一位后的新项目
                    newItem.setForward(one.getForward());//新项目的向前搜索符
                    temp.itemSet.add(newItem);
                });
                // 扩大集合 扩大temp
                while (true){
                    int startSize = temp.calcItemCnt();
                    var oldItemSet = temp.itemSet;
                    val newItemSet = new LinkedHashSet<>(oldItemSet);
                    oldItemSet.forEach(e->{
                        val after = LR1Item.getContentOfPointAfter(e);//右部点后的部分
                        if (!after.isEmpty()){
                            val first = after.get(0);
                            // 非终结符则需要扩大集合
                            if (grammar.getNotTerminator().contains(first)){
                                after.remove(0);
                                after.add(e.getForward());//加入向前搜索符
                                val firstSet = collection.getFirstOfSomeStr(after);
                                firstSet.forEach(e2->{
                                    allRules.forEach(rule1 -> {
                                        if (rule1.getLeft().equals(first)){
                                            val lr1Item = LR1Item.ruleToLR1Item(rule1);
                                            lr1Item.setForward(e2);
                                            newItemSet.add(lr1Item);
                                        }
                                    });
                                });
                            }
                        }
                    });
                    oldItemSet = newItemSet;
                    temp.itemSet = oldItemSet;
                    int endSize = temp.calcItemCnt();
                    if (startSize == endSize){
                        break;
                    }
                }
                temp.setDataAfterItemSet();
                // 存放项目集
                dfa.edit(temp,lr1ItemSet,transform);
            });
            curId++;
            if (curId + 1 > dfa.getSize()){
                break;
            }
        }
        return dfa;
    }


    /**
     * 获取I0
     * @param collection
     * @return
     */
    public static LR1ItemSet generateFirstLR1ItemSet(GrammarCollection collection){
        val grammar = collection.getGrammar();
        val notTerminatorToRules = collection.getGrammar().getNotTerminatorToRules();
        val rules = notTerminatorToRules.get(Grammar.START_CHAR); // 开始符的文法
        val allRules = grammar.getRules();
        // 开始符的产生式应该只有一个
        if (rules.size() != 1){
            return null;
        }
        else{
            // step1
            val rule = rules.get(0);
            val initLR1Item = LR1Item.ruleToLR1Item(rule);
            initLR1Item.setForward(Grammar.END);
            // step2
            val res = new LR1ItemSet();
            res.itemSet.add(initLR1Item);//res.itemSet是Set<LR1Item>类型
            while (true){
                int startSize = res.calcItemCnt();//计算当前项目集中的项目个数
                var oldItemSet = res.itemSet;
                val newItemSet = new LinkedHashSet<>(oldItemSet);
                oldItemSet.forEach((one)->{
                    val after = LR1Item.getContentOfPointAfter(one);
                    if (!after.isEmpty()){
                        val first = after.get(0);
                        // 第一个是非终结符才需要扩大
                        if (grammar.getNotTerminator().contains(first)){
                            after.remove(0);
                            after.add(one.getForward());
                            val firstSet = collection.getFirstOfSomeStr(after); // 点后的整体（after第一个为非终结符）的first集合
                            firstSet.forEach(e->{
                                allRules.forEach(rule1 -> {
                                    if (rule1.getLeft().equals(first)){
                                        val lr1Item = LR1Item.ruleToLR1Item(rule1);//点在右部最左边的项目
                                        lr1Item.setForward(e);
                                        newItemSet.add(lr1Item);
                                    }
                                });
                            });
                        }
                    }
                });
                oldItemSet = newItemSet;
                res.itemSet = oldItemSet;
                int endSize = res.calcItemCnt();
                if (startSize == endSize){
                    break;
                }
            }
            res.setDataAfterItemSet();
            // 设置DFA属性
            val instance = DFA.getInstance();
            instance.edit(res, null,null);
            return res;
        }
    }

    //创建Action表
    public static Map<String,Action> generateActionMap(LR1ItemSet itemSet,Grammar grammar) {
        Map<String,Action> res = new HashMap<>();
        val set = itemSet.itemSet;
        set.forEach((one)->{//遍历每一个项目
            if (LR1Item.isProtocol(one)){
                // is acc
                val rule = one.getRule();
                if (rule.getLeft().equals(Grammar.START_CHAR) && rule.getRight().size() == 1 && rule.getRight().get(0).equals("S")){
                    val action = new Action(Action.ActionType.ACC, null);
                    res.put(Grammar.END,action);
                }else{
                    int index = -1; // 是文法的第几个产生式
                    for (int i = 0; i < grammar.getRules().size(); i++) {
                        if (grammar.getRules().get(i) == rule){
                            index = i + 1;
                            break;
                        }
                    }
                    val action = new Action(Action.ActionType.PROTOCOL, index);
                    addAction(res, one.getForward(), action, grammar, itemSet.id);
                }
            }else{
                val next = one.getRight().get(one.getPointIndex() + 1); // 获取点后面的字符
                // next 是终结符
                if (grammar.getTerminator().contains(next)){
                    val id = itemSet.getNext().get(next);
                    // 移进项目
                    val action = new Action(Action.ActionType.SHIFT, id);
                    addAction(res, next, action, grammar, itemSet.id);
                }
            }
        });
        return res;
    }

    private static void addAction(Map<String, Action> actions, String token, Action candidate,
                                  Grammar grammar, int state) {
        Action existing = actions.putIfAbsent(token, candidate);
        if (existing == null || existing.equals(candidate)) return;
        // else 归属最近的 if。单独加括号的数值先保留数值属性，也可以随后用作条件。
        String preferred = token.equals("else") ? "N" : token.equals(")") ? "Declaration_value" : "";
        for (Action choice : List.of(existing, candidate)) {
            if (choice.getActionType() == Action.ActionType.PROTOCOL &&
                    grammar.getRules().get(choice.getActionIdentifier() - 1).getLeft().equals(preferred)) {
                actions.put(token, choice);
                return;
            }
        }
        throw new IllegalArgumentException("分析表冲突：状态 " + state + "，向前看符号 " + token
                + "，候选动作 " + existing + " / " + candidate);
    }

    /** 是否有两个不同动作竞争同一终结符，包括已有消歧规则的情况。 */
    public static boolean isHaveConflict(LR1ItemSet state) {
        Map<String, Rule> reductions = new HashMap<>();
        for (LR1Item item : state.itemSet) {
            if (!LR1Item.isProtocol(item)) continue;
            String terminal = item.getForward();
            Rule previous = reductions.putIfAbsent(terminal, item.getRule());
            if (state.next.containsKey(terminal) || previous != null && !previous.equals(item.getRule())) return true;
        }
        return false;
    }

    //创建Goto表
    public static Map<String, GoTo> generateGoTosMap(LR1ItemSet value, Grammar grammar) {
        Map<String,GoTo> res = new HashMap<>();
        val set = value.itemSet;
        set.forEach(one->{//遍历项目集的每一个项目
            if(!LR1Item.isProtocol(one)){
                val next = one.getRight().get(one.getPointIndex() + 1);
                //点后面是非终结符
                if (grammar.getNotTerminator().contains(next)){
                    val id = value.getNext().get(next);
                    res.put(next,new GoTo(id));//非终结符 项目集（状态）的id
                }
            }
        });
        return res;
    }

    /**
     * 求出项目集合的属性处理
     */
    private void setDataAfterItemSet() {
        // 遍历项目集的每一个项目
        itemSet.forEach(oneItem->{
            // 点不在最后 非规约的项目设置其segSet need
            if (!oneItem.isAtEnd()) {
                val next = oneItem.getRight().get(oneItem.getPointIndex() + 1); // 获取点后面的符号
                segSet.add(next);//点后的符号
                need.putIfAbsent(next,new LinkedHashSet<>());//如果need中没有next，则创建一个LinkedHashSet
                need.get(next).add(oneItem);//将oneItem添加到need中
            }
        });
    }

    /**
     * 项目数量
     * @return
     */
    private int calcItemCnt(){
        return itemSet.size();
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LR1ItemSet that = (LR1ItemSet) o;
        return itemSet.equals(that.itemSet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemSet);
    }
}

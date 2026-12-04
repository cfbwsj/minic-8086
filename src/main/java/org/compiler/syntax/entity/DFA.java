package org.compiler.syntax.entity;

import lombok.Data;
import lombok.val;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;


/**
 **/
@Data
public class DFA {
    private static DFA dfa = new DFA();
    private int size = 0; // 项目集合个数
    private Set<LR1ItemSet> nodes = new LinkedHashSet<>();
    private Map<Integer,LR1ItemSet> idToItemSet = new HashMap<>();
    private DFA(){

    }
    static void startConstruction() {
        dfa = new DFA();
    }

    public static DFA getInstance(){
        return dfa;
    }

    public LR1ItemSet getById(Integer id){
        return idToItemSet.get(id);
    }

    private int incrementSize(){
        return size++;
    }
    private boolean addItemSet(LR1ItemSet itemSet){
        return nodes.add(itemSet);
    }
    private void put(Integer id,LR1ItemSet itemSet){
        idToItemSet.put(id,itemSet);
    }
    public void edit(LR1ItemSet itemSet, LR1ItemSet prev,String next){//next是下一个遇到的符号
        // 没有该项目集的出现则进行处理
        if (!nodes.contains(itemSet)){
            val oldSize = incrementSize();
            addItemSet(itemSet);
            put(oldSize,itemSet);
            itemSet.setId(oldSize);
            // 说明不是I0
            if (prev != null){
                prev.getNext().put(next, itemSet.getId());
            }
        }
        // 出现重复项目集
        else{
            nodes.forEach(node->{
                if (node.equals(itemSet) && prev != null){
                    prev.getNext().put(next,node.getId());
                }
            });
        }
    }

    public int getSize() {
        return size;
    }
}

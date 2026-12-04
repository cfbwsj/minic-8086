package org.compiler.syntax.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.val;

import java.util.ArrayList;
import java.util.List;


@Setter
@Getter
@EqualsAndHashCode
public class LR1Item {
    private Rule rule;
    private int pointIndex; // ·的位置
    private String left; // 左部
    private List<String> right; // 右部 - 进行特殊处理
    private boolean isAtEnd; // ·是否已经在末尾
    private String forward; // 向前搜索符

    private LR1Item(){

    }

    /**
     * 产生式转为项目
     * @param rule
     * @return
     */
    public static LR1Item ruleToLR1Item(Rule rule){
        val right = rule.getRight();
        val left = rule.getLeft();
        val lr1Item = new LR1Item();
        // 空产生式
        if (right.size() == 1 && right.get(0).equals(Grammar.NULL_CHAR)){
            lr1Item.rule = rule;
            lr1Item.pointIndex = 0;
            lr1Item.left = left;
            val objects = new ArrayList<String>();
            objects.add("·");
            lr1Item.right = objects;
            lr1Item.isAtEnd = true;
            // 向前搜索符不是在这设置
        }else{
            lr1Item.rule = rule;
            lr1Item.pointIndex = 0;
            lr1Item.left = left;
            val newRight = new ArrayList<>(right);
            int size = newRight.size();
            for (int index = size - 1; index >= 0; index--){
                newRight.add(index,"null");
            }
            newRight.set(0,"·");
            newRight.add("null");
            lr1Item.right = newRight;
            lr1Item.isAtEnd = false;

        }

        return lr1Item;
    }

    /**
     * 项目点移动生成新的项目
     * @param old
     * @return
     */
    public static LR1Item LR1ItemToLR1Item(LR1Item old){
        // 点在最后了
        if (old.isAtEnd) {
            return old;
        }
        else{
            int oldPointIndex = old.pointIndex;
            int newPointIndex = oldPointIndex + 2;
            val lr1Item = new LR1Item();
            lr1Item.rule = old.rule;
            lr1Item.left = old.left;
            val newRight = new ArrayList<>(old.right);
            newRight.set(oldPointIndex,"null");
            newRight.set(newPointIndex,"·");
            lr1Item.right = newRight;
            lr1Item.pointIndex = newPointIndex;
            if (newPointIndex + 1 == old.right.size()){
                lr1Item.isAtEnd = true;
            }else{
                lr1Item.isAtEnd = false;
            }
            return lr1Item;
        }
    }

    /**
     * 获取点项目后面的内容
     * @param check
     * @return
     */
    public static List<String> getContentOfPointAfter(LR1Item check){
        List<String> res = new ArrayList<>();
        for (int index = check.pointIndex + 1; index < check.getRight().size();index++){
            if (!check.getRight().get(index).equals("null")){
                res.add(check.getRight().get(index));
            }
        }
        return res;
    }

    /**
     * 是否是规约项目
     * @param one
     * @return
     */
    public static boolean isProtocol(LR1Item one) {
        return one.isAtEnd;
    }


    /**
     * 输出含点的项目
     * @return
     */
    @Override
    public String toString() {
        String left = rule.getLeft();
        StringBuilder end = new StringBuilder();
        right.forEach(one->{
            if (!one.equals("null")){
                end.append(one + " ");
            }
        });
        end.append(" ".repeat(5)).append("forward = ").append(forward);
        return left + " -> " + end;
    }
}

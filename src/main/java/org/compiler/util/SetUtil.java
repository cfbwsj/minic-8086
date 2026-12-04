package org.compiler.util;

import lombok.val;

import java.security.InvalidParameterException;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;

/**
 **/
public class SetUtil {
    private SetUtil(){
        throw new InvalidParameterException();
    }

    /**
     * 求两个集合的交集
     * @param set1
     * @param set2
     * @param <T>
     * @return
     */
    public static <T> Set<T> intersection(Set<T> set1,Set<T> set2){
        val res = new HashSet<T>();
        set1.forEach(e->{
            if (set2.contains(e)) {
                res.add(e);
            }
        });
        return res;
    }

    /**
     * 遍历栈
     * @param list
     */
    public static void forEachStack(LinkedList<?> list){
        int size = list.size();
        for (int i = 0; i < size; i++){
            System.out.print(list.get(i) + " ");
        }
        System.out.println();
    }

    /**
     * 弹出栈的reCnt个元素，并返回第rIndex个元素
     * @param stack
     * @param reCnt 弹出栈的元素个数
     * @param rIndex 返回第rIndex个元素
     * @return
     */
    public static Object removeManyAndRetOne(LinkedList<?> stack, int reCnt,int rIndex){
        Object res = null;
        for (int i = 1; i <= reCnt;i++){
            if (i == rIndex){
                res = stack.removeLast();
            }
            else{
                stack.removeLast();
            }
        }
        return res;
    }
    /**
     * removeManyAndRetMany
     *
     * @param stack 栈
     * @param reCnt 弹出栈的元素个数
     * @param rbeginIndex 返回元素起始地址 从1开始
     * @param rendIndex 返回元素结束地址
     * @return java.util.LinkedList<?> 若无需要返回元素则返回 null,否则返回指定范围元素
     **/
    public static LinkedList<Object> removeManyAndRetMany(LinkedList<?> stack, int reCnt, int rbeginIndex, int rendIndex){
        LinkedList<Object> res = new LinkedList<>();
        if (rendIndex<=reCnt){
            for (int i = 1; i <=reCnt ; i++) {
                if (i>=rbeginIndex && i<=rendIndex){
                    res.addLast(stack.removeLast());
                }
                else stack.removeLast();
            }
            if (!res.isEmpty()){
                Collections.reverse(res);
                return res;
            }else return null;
        }
        else throw new RuntimeException("越界错误");
    }
}

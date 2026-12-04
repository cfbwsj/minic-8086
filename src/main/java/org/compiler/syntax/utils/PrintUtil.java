package org.compiler.syntax.utils;

import lombok.val;
import org.compiler.syntax.entity.DFA;
import org.compiler.syntax.entity.GrammarCollection;
import org.compiler.syntax.entity.LRAnalyzeTable;

import java.io.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**LR1分析法相关数据打印工具类
 **/
public class PrintUtil {
    private static PrintWriter printWriter = new PrintWriter(new BufferedOutputStream(System.out));

    /**
     * 打印Action以及Goto表
     * @param table
     */
    public static void printAnalyzeTable(LRAnalyzeTable table,boolean isSaveToFile,String fileName){
        val newNonTerminator = table.getNewNonTerminator();
        val newTerminator = table.getNewTerminator();
        List<StringBuilder> res = new ArrayList<>();
        // 计算终结符中的最大长度
        val ter_max = newTerminator.stream().map(String::length).max(Comparator.comparingInt(i -> i)).get() + 1;
        val non_max = newNonTerminator.stream().map(String::length).max(Comparator.comparingInt(i -> i)).get() + 1;
        // 填充第一行数据
        val first = new StringBuilder();
        first.append(String.format("%-5s","状")).append("action").append(" ".repeat(ter_max * newTerminator.size())).append("goto").append("\n");
        res.add(first);
        // 第二行数据
        val second = new StringBuilder();
        second.append(String.format("%-5s","态"));
        newTerminator.forEach(symbol->{
            String left = "%-" + ter_max + "s";
            second.append(String.format(left,symbol));
        });
        newNonTerminator.forEach(symbol->{
            String left = "%-" + non_max + "s";
            second.append(String.format(left,symbol));
        });
        second.append("\n");
        res.add(second);
        // 填充行为数据
        // - action
        table.getDfa().getIdToItemSet().forEach((id,itemSet)->{
            StringBuilder cur = new StringBuilder();
            cur.append(String.format("%-5d",id));
            newTerminator.forEach(symbol->{
                String left = "%-" + ter_max + "s";
                val action = table.getActions().get(id).get(symbol);
                if (Objects.isNull(action)){
                    cur.append(String.format(left," "));
                }else{
                    switch (action.getActionType()){
                        case SHIFT:{
                            cur.append(String.format(left,"s" + action.getActionIdentifier()));
                            break;
                        }
                        case PROTOCOL:{
                            cur.append(String.format(left,"r" + action.getActionIdentifier()));
                            break;
                        }
                        case ACC:{
                            cur.append(String.format(left,"ACC"));
                            break;
                        }
                    }
                }
            });
            newNonTerminator.forEach(symbol->{
                String left = "%-" + non_max + "s";
                val goTo = table.getGoTos().get(id).get(symbol);
                if (Objects.isNull(goTo)){
                    cur.append(String.format(left," "));
                }else{
                    cur.append(String.format(left,goTo.getTargetStatus()));
                }
            });
            cur.append("\n");
            res.add(cur);
        });
        // 写出数据到文件
        if (isSaveToFile && !Objects.isNull(fileName)){
            val data = res.stream().map(StringBuilder::toString).collect(Collectors.toList());
            CompletableFuture.runAsync(()->{
                writeDataToFile(data,fileName);
            });
        }
        res.forEach(System.out::println);

    }
    /**
     * 打印项目集
     * @param dfa
     */
    public static void printItemSet(DFA dfa){
        printItemSetById(dfa,null);
    }

    public static void printItemSetById(DFA dfa,Integer iid){
        if (Objects.isNull(dfa)){
            dfa = DFA.getInstance();
        }
        dfa.getIdToItemSet().forEach((id,itemSet)->{
            if (Objects.isNull(iid)){
                printWriter.println("项目集编号:" + id);
                itemSet.getItemSet().forEach(lr1Item -> {
                    printWriter.println(lr1Item);
                });
                printWriter.println();
            }
            else{
                if (id.equals(iid)){
                    printWriter.println("项目集编号:" + id);
                    itemSet.getItemSet().forEach(lr1Item -> {
                        printWriter.println(lr1Item);
                    });
                    printWriter.println();
                }
            }
        });
        printWriter.flush();
    }

    /**
     * 打印first，follow集合 =====
     * @param collection
     */
    public static void printSet(GrammarCollection collection){
        printFirst(collection);
    }

    /**
     * 写出数据到文件
     * @param fileName
     */
    public static void writeDataToFile(List<String> data, String fileName){
        if (Objects.isNull(data) || Objects.isNull(fileName)){
            return;
        }
        try {
            val bufferedWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileName)));
            data.forEach(str->{
                try {
                    bufferedWriter.write(str);
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            });
            bufferedWriter.flush();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

    }

    /**
     * 打印first集合
     * @param collection
     */
    public static void printFirst(GrammarCollection collection){
        System.err.println("first集合:");
        System.out.println("\n\n非终结符:\n\n");
        val first = collection.getFirst();
        val terminator = collection.getGrammar().getTerminator();
        first.forEach((k,v)->{
            if (!terminator.contains(k)){
                System.out.println(k + "\t->\t" + setTransformToString(v));
            }
        });
        System.out.println("\n\n终结符:\n\n");
        first.forEach((k,v)->{
            if(terminator.contains(k)){
                System.out.println(k + "\t->\t" + setTransformToString(v));
            }
        });
    }

    /**
     * 集合元素输出格式化
     * @param set
     * @return
     */
    public static String setTransformToString(Set<String> set){
        if (Objects.isNull(set)){
            return "";
        }
        StringBuilder res = new StringBuilder();
        res.append("{");
        set.forEach(one->{
            res.append(one).append(",");
        });
        res.deleteCharAt(res.length() - 1).append("}");
        return res.toString();
    }

    public static void printFirst(LRAnalyzeTable table){
        printFirst(table.getCollection());
    }
}

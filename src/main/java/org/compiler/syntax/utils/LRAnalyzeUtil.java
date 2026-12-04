package org.compiler.syntax.utils;

import lombok.val;
import org.compiler.semantic.entity.Attributions;
import org.compiler.syntax.entity.GoTo;
import org.compiler.syntax.entity.Grammar;
import org.compiler.semantic.util.SemanticUtil;
import org.compiler.syntax.entity.LRAnalyzeTable;
import org.compiler.syntax.entity.Rule;
import org.compiler.token.Word;
import org.compiler.syntax.entity.Procedure;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static org.compiler.syntax.utils.PrintUtil.writeDataToFile;

/**LR1分析工具类
 **/
public class LRAnalyzeUtil {
    /* 不涉及词法分析*/
    public static List<Procedure> procedureList;//分析过程保存，没有任何实际意义且浪费空间，仅作展示结果生产
    public static void analyze(LinkedList<String> remain , LRAnalyzeTable table){
        LinkedList<Integer> statusStack = new LinkedList<>(); // 状态栈
        LinkedList<String> symbolStack  = new LinkedList<>(); // 符号栈
        val grammar = table.getCollection().getGrammar();
        val rules = grammar.getRules();
        statusStack.addLast(0);
        symbolStack.addLast("#");
        loop: while (true){
            //remain 是待分析的字符串
            val cur = remain.size() == 1 && "#".equals(remain.peekFirst()) ? Grammar.END : remain.peekFirst();//获取现在这个输入串的第一个元素
            val curStatus = statusStack.peekLast();//获取现在这个状态栈的最后一个元素
            val action = table.getActions().get(curStatus).get(cur);
            if (Objects.isNull(action)){
                throw new RuntimeException("分析过程出错");
            }
            switch (action.getActionType()){
                case SHIFT:{
                    statusStack.addLast(action.getActionIdentifier());//状态栈
                    symbolStack.addLast(remain.removeFirst());//符号栈
                    break;
                }
                case PROTOCOL:{
                    int id = action.getActionIdentifier();
                    val rule = rules.get(id - 1); // 规约产生式，为啥要-1？？
                    val right = rule.getRight();
                    for (int i = 0; !Rule.isEmptyRule(rule) && i < right.size();i++){
                        symbolStack.removeLast();
                        statusStack.removeLast();
                    }
                    symbolStack.addLast(rule.getLeft());
                    val integer = statusStack.peekLast();
                    val goTo = table.getGoTos().get(integer).get(rule.getLeft());
                    statusStack.addLast(goTo.getTargetStatus());
                    break;
                }
                case ACC:{
                    System.out.println("分析成功!");
                    break loop;
                }
                default:{
                    throw new RuntimeException("分析异常!您的文法绝对有问题!");
                }
            }
        }
    }


    /* 基于词法分析结果进行分析*/
    public static void analyzeByBeforeStage(LRAnalyzeTable table, List<Word> words){
        // 1
        val actions = table.getActions();
//        for(int i=0;i<actions.size();i++)
//        {
//            System.out.println(i+" " +actions.get(i));
//        }
        val goTos = table.getGoTos();
        val collection = table.getCollection();
        val newWords = new LinkedList<>(words);//输入串
        val rules = collection.getGrammar().getRules();
        // 2
        val statusStack = new LinkedList<Integer>(); // 状态栈

        val symbolStack = new LinkedList<Word>(); // 符号栈
        val attrStack = new LinkedList<Attributions>(); // 语义栈
        //分析过程记录
        //procedureList = new LinkedList<>();
        // 3
        statusStack.addLast(0);
        symbolStack.addLast(new Word("#","#",Integer.MIN_VALUE));
        newWords.addLast(new Word(Grammar.END, Grammar.END, Integer.MIN_VALUE));
        // 4
        int step = 0;
        loop: while (true){
//            System.out.println(symbolStack);
            Integer curStatus = statusStack.peekLast();
            val word = newWords.peekFirst();
            assert word != null;
            System.out.println("移进");
            System.out.println("word:"+word+" "+"curStatus:"+statusStack);
            if(Objects.equals(word.getValue(), "struct"))
            {
                SemanticUtil.setIsstuect(true);
            }
            val action = actions.get(curStatus).get(word.getType());//获取这个项目集状态下遇到这个输入符号后的动作
            //System.out.println(statusStack);
            if (Objects.isNull(action)){
                throw new IllegalArgumentException("语法错误 " + (newWords.size() == 1 ? "文件末尾" : "第 " + word.getLine() + " 行 [" + word.getValue() + "]") + "，此处可接受 " + actions.get(curStatus).keySet());
            }
            switch (action.getActionType()){
                case SHIFT:{//移进

//                    //过程记录
//                    val tempStack = new Stack<Word>();//堆栈，后进先出，先进后出
//                    tempStack.addAll(symbolStack);
//                    //步骤 状态栈 符号栈 输入串 动作 产生式 ACTION  GOTO
//                    procedureList.add(new Procedure(step,new LinkedList<>(statusStack),new LinkedList<>(symbolStack),new LinkedList<>(newWords),"移进","","s"+action.getActionIdentifier(),""));
                    statusStack.addLast(action.getActionIdentifier());
                    symbolStack.addLast(newWords.removeFirst());
                    attrStack.addLast(null);
                    //System.out.println(symbolStack);//打印符号表
                    break;
                }
                case PROTOCOL:{//规约
                    int id = action.getActionIdentifier();
                    val rule = rules.get(id - 1); // 规约产生式
                    System.out.println("规约");
                    System.out.println(rule.getLeft()+"->"+rule.getRight());
                    //System.out.println("id="+id+"rule:"+rule);
                    // 语义分析
                    SemanticUtil.semanticAnalysis(rule,id,symbolStack,statusStack,attrStack,goTos,word);
                    //System.out.println(attrStack);//打印语义表
                    //System.out.println(symbolStack);//打印符号表
//                    // 规约
//                    int rule_right_size = rule.getRight().size();
//                    //过程记录
//                    val tempStack = new Stack<Word>();
//                    tempStack.addAll(symbolStack);//符号串
//                    procedureList.add(new Procedure(step,new LinkedList<>(statusStack),new LinkedList<>(symbolStack),new LinkedList<>(newWords),"规约",rule.getLeft()+" -> "+rule.getRight(),"r"+action.getActionIdentifier(),""));
//                    if (!Rule.isEmptyRule(rule)){
//                        for (int i = 0; i < rule_right_size;i++){
//                            symbolStack.removeLast();
//                            statusStack.removeLast();
//                        }
//                    }
//                    symbolStack.addLast(new Word(rule.getLeft(),rule.getLeft(),Integer.MIN_VALUE));
//                    val ii = statusStack.peekLast();
//                    val goTo = goTos.get(ii).get(rule.getLeft());
//                    statusStack.addLast(goTo.getTargetStatus());
//                    procedureList.get(procedureList.size()-1).setgo(goTo.getTargetStatus());
                    break;
                }
                case ACC:{
                    if (newWords.size() != 1) throw new IllegalArgumentException("意外的源代码结束符，第 " + word.getLine() + " 行");
                    //过程记录
//                    val tempStack = new Stack<Word>();
//                    tempStack.addAll(symbolStack);
//                    procedureList.add(new Procedure(step,new LinkedList<>(statusStack),new LinkedList<>(symbolStack),new LinkedList<>(newWords),"接受","","ACC",""));
//                    outPutProcedure(procedureList, true, "Analyresult.txt");
                    System.out.println("分析成功!" + "step:" + step);
                    break loop;
                }
                default:{
                    throw new RuntimeException("分析异常!");
                }
            }
            step++;
        }


    }

    //规约操作
    public static void semanticAnalysis(Rule rule, Integer ruleId, LinkedList<Word> symbolStack, LinkedList<Integer> statusStack,  Map<Integer, Map<String, GoTo>> goTos)
    {

        int rule_right_size = rule.getRight().size();
        if (!Rule.isEmptyRule(rule)){
            for (int i = 0; i < rule_right_size;i++){
//                symbolStack.removeLast();
                statusStack.removeLast();
            }
        }
        symbolStack.addLast(new Word(rule.getLeft(),rule.getLeft(),Integer.MIN_VALUE));
        val ii = statusStack.peekLast();
        val goTo = goTos.get(ii).get(rule.getLeft());
        statusStack.addLast(goTo.getTargetStatus());
    }

    // 计算列表中字符串的最大宽度

    public static void outPutProcedure(List<Procedure> procedures, boolean isSaveToFile, String fileName) {
        List<StringBuilder> output = new ArrayList<>();

        // 计算每列中的最大长度

        int stepMaxWidth = Math.max(30, String.valueOf(procedures.size()).length() + 1); // 最小宽度为5
        int statusMaxWidth = procedures.stream().map(proc -> String.valueOf(proc.getStatusStack().toString()).length()).max(Integer::compare).orElse(0) + 1;
        int symbolMaxWidth = procedures.stream().map(proc -> String.valueOf(proc.getCurrentAnalysisStack().toString()).length()).max(Integer::compare).orElse(0) + 1;
        int remainingSymbolMaxWidth = procedures.stream().map(proc -> String.valueOf(proc.getCurrentRemainingSymbol().toString()).length()).max(Integer::compare).orElse(0) + 1;
        int actionsMaxWidth = Math.max(20, procedures.stream().map(proc -> proc.getActions().length()).max(Integer::compare).orElse(0) + 1); // 最小宽度为10
        int produceExpressionMaxWidth = Math.max(20, procedures.stream().map(proc -> proc.getProduceExpression().length()).max(Integer::compare).orElse(0) + 1); // 最小宽度为15
        int actionMaxWidth = Math.max(20, procedures.stream().map(proc -> proc.getAction().length()).max(Integer::compare).orElse(0) + 1); // 最小宽度为10
        int goMaxWidth = Math.max(20, procedures.stream().map(proc -> proc.getGo().length()).max(Integer::compare).orElse(0) + 1); // 最小宽度为5




        // 填充表头
        StringBuilder header = new StringBuilder();
        header.append(String.format("%-" + stepMaxWidth + "s", "Step"));
        header.append(String.format("%-" + statusMaxWidth + "s", "Status Stack"));
        header.append(String.format("%-" + symbolMaxWidth + "s", "Symbol Stack"));
        header.append(String.format("%-" + remainingSymbolMaxWidth + "s", "Remaining Symbol"));
        header.append(String.format("%-" + actionMaxWidth + "s", "Actions"));
        header.append(String.format("%-" + produceExpressionMaxWidth + "s", "Production Expression"));
        header.append(String.format("%-" + actionMaxWidth + "s", "Action"));
        header.append(String.format("%-" + goMaxWidth + "s", "Go"));

        output.add(header);

        // 填充数据行
        procedures.forEach(proc -> {
            StringBuilder row = new StringBuilder();
            row.append(String.format("%-" + stepMaxWidth + "d", proc.getStep()));
            row.append(String.format("%-" + statusMaxWidth + "s", proc.getStatusStack()));
            row.append(String.format("%-" + symbolMaxWidth + "s", proc.getCurrentAnalysisStack()));
            row.append(String.format("%-" + remainingSymbolMaxWidth + "s", proc.getCurrentRemainingSymbol()));
            row.append(String.format("%-" + actionsMaxWidth + "s", proc.getActions()));
            row.append(String.format("%-" + produceExpressionMaxWidth + "s", proc.getProduceExpression()));
            row.append(String.format("%-" + actionMaxWidth + "s", proc.getAction()));
            row.append(String.format("%-" + goMaxWidth + "s", proc.getGo()));
            output.add(row);
        });

        // 输出到控制台
        output.forEach(System.out::println);

        // 写出数据到文件
        if (isSaveToFile && fileName != null && !fileName.isEmpty()) {
            writeDataToFile(output, fileName);
        }
    }

    private static void writeDataToFile(List<StringBuilder> data, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (StringBuilder line : data) {
                writer.write(line.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }





}


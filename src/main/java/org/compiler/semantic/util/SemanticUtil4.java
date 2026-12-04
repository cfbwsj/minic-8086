package org.compiler.semantic.util;


import lombok.Getter;
import lombok.val;
import org.compiler.semantic.entity.Attributions;
import org.compiler.semantic.entity.Quaternion;
import org.compiler.semantic.entity.SymbolNameChunk;
import org.compiler.semantic.entity.SymbolTable;
import org.compiler.syntax.entity.GoTo;
import org.compiler.syntax.entity.Grammar;
import org.compiler.syntax.entity.Rule;
import org.compiler.token.Word;
import org.compiler.util.IOUtil;
import org.compiler.util.ListUtil;
import org.compiler.util.SetUtil;

import java.util.*;

/**
 * @author flow
 * 语义分析core
 */
@Getter
public class SemanticUtil4 {
    private static Properties properties = IOUtil.readPropertyFile("kv.properties");//非终结符映射表
    private static SymbolTable symbolTable = new SymbolTable();

    public static List<Quaternion> temp; // 做测试用，后面会删掉
    private static String curDelType = null;//当前声明类型
    private static Integer nextQuad = 0; // 记录下一条四元式标号
    private static LinkedList<Quaternion> QuaternionList = new LinkedList<>();//四元式列表
    private static HashMap<String,Integer> idToValue = new HashMap<>();//变量名到值的映射

    public static HashMap<String, Word> getStructidToValue() {
        return structidToValue;
    }
    public static LinkedList<Quaternion> getQuaternionList() {
        return QuaternionList;
    }

    private static HashMap<String,Word> structidToValue = new HashMap<>();

    private static boolean isstuect = false;//是否处于结构体声明阶段

    public static ArrayList<Word> getStructlist() {
        return structlist;
    }

    private static ArrayList<Word> structlist=new ArrayList<>();//结构体列表
    private static String structname = null;//结构体名
    private static String structassignname=null;//结构体赋值名
    private static boolean isstructassign = false; // 是否处于结构体赋值阶段
    private static Integer structarraydim=0;//结构体数组维度
    private static Integer structarraydimptr=0;//结构体数组维度指针
    private static Integer structptr=0;//结构体指针
    private static boolean isstructarrayassign = false; // 是否处于结构体数组赋值阶段
    private static boolean isgetstructvalue = false; // 是否处于获取结构体值阶段
    public static void setIsstuect(boolean isstuect) {
        SemanticUtil4.isstuect = isstuect;
    }
//    private static LinkedList<Quaternion> OptimalList = new LinkedList<>();
//    private static Map<Integer,List<Quaternion>> placeToOldQuaternion = new HashMap<>();//旧代码对应的更换位置
//    private static boolean isAtDel = false; // 是否处于变量声明阶段
    public static SymbolTable getSymbolTable() {
        return symbolTable;
    }
    public static LinkedList<Quaternion> getCodeList(){
        return QuaternionList;
    }

    /**
     * 语义分析入口
     *
     * @param statusStack 状态栈
     * @param rule 规约产生式
     * @param symbolStack 符号栈
     * @param attrStack 语义栈
     * @param goTos goto表
     */

    public static void semanticAnalysis(Rule rule, Integer ruleId,LinkedList<Word> symbolStack, LinkedList<Integer> statusStack, LinkedList<Attributions> attrStack, Map<Integer, Map<String, GoTo>> goTos,Word word)
    {
        //参数：规则，规则id，符号栈，状态栈，语义栈，goto表，当前符号
        int rule_right_size = rule.getRight().size();
//        System.out.println(symbolTable.getVarSymbol());
//        System.out.println(symbolTable.getConstSymbol());
        //System.out.println("rule_right_size="+rule_right_size);
        Integer vId = null;
        try {
            vId = Integer.parseInt((String) properties.get(rule.getLeft()));//左部非终结符
            //System.out.println(vId+" "+rule.getLeft()+" "+rule.getRight());
        }catch (RuntimeException e){
        }
        if (Objects.nonNull(vId)){
            switch (vId){
                case 1 : {
                    //常量值
                    parseConstValue(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 2 :{
                    //操作符
                    parseOperation(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 3 : {
                    
                    parseDelValue(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 4 :{
                    //赋值
                    parseAssign(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 5 : {  
                    //赋值
                    parseAssigns(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 6 : {
                    //变量类型
                    parseVarType(rule,symbolStack,attrStack,rule_right_size,word);
                    break;
                }
                case 7 : {
                    //下一个符号
                    parseNextSmall(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 8 : {
                    //下一个符号
                    parseNext(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 9 : {
                    //声明
                    parseDeclaration(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 10:{
                    //布尔表达式
                    parseBoolExperss(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 11:{
                    //M
                    parseM(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 12:{
                    //控制
                    parseControl(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 13:{
                    //N
                    parseN(rule,symbolStack,attrStack,rule_right_size);
                }break;
                case 14:{
                    //三元式
                    parseTernary(rule,symbolStack,attrStack,rule_right_size);
                }break;
                case 15 : {
                    //数组维度
                    parseArrayDim(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 16 : {
                    //操作符比较
                    parseOperationCompare(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 17 : {
                    //thunk
                    parseThunk(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 18 : {
                    //printf
                    parsePrintf(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 19 : {
                    //格式化
                    parseFormats(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 20 : {
                    //格式化
                    parseFormat(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 21 : {
                    //句子
                    parseSentences(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 22 : {
                    //句子
                    parseSentence(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 23 : {
                    //scanf
                    parseScanf(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 24 : {
                    //ids
                    parseIds(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 25 : {
                    //id
                    parseId(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 26:{
                    //结构体声明
                    parsestructdel(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 27:{
                    //元素
                    parseelement(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 28:{
                    //结构体声明
                    parsestructdeclaration(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 29:{
                    //主函数
                    parseMain(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 30:{
                    //V
                    parseV(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 31:{
                    //结构体
                    parseStruct(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                case 32:{
                    //S
                    parseS(rule,symbolStack,attrStack,rule_right_size);
                    break;
                }
                default:{

                }
            }
        }
        nextQuad = QuaternionList.size();
        if (!Rule.isEmptyRule(rule)){
            for (int i = 0; i < rule_right_size;i++){
//                symbolStack.removeLast();
                statusStack.removeLast();//根据产生式的右部长度出栈
            }
        }
        symbolStack.addLast(new Word(rule.getLeft(),rule.getLeft(),Integer.MIN_VALUE));//产生式的左部入栈
        val ii = statusStack.peekLast();//获取当前状态栈的栈顶状态
        val goTo = goTos.get(ii).get(rule.getLeft());//找到下一个要跳转的状态
        statusStack.addLast(goTo.getTargetStatus());//将下一个状态入栈
//        if(!QuaternionList.isEmpty())
//        {
//            System.out.println(QuaternionList);
//        }
//        if(!idToValue.isEmpty())
//        {
//            System.out.println(idToValue);
//        }
    }
    /**
     * parseTernary
     * 三元式转换
     * @param rule
     * @param symbolStack
     * @param attrStack
     * @param ruleRightSize
     * @return void
     **/
    private static void parseTernary(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        //Ternary -> Bool_express ? M Thunk N : M Thunk
        val words = SetUtil.removeManyAndRetMany(symbolStack,ruleRightSize,1,ruleRightSize);//符号栈出栈ruleRightSize个元素
        val attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);//属性栈出栈ruleRightSize个元素
        if (attributions!=null && words!=null){
            //非终结符属性
            val Bool_express = (Attributions.BoolExpress)attributions.get(0);
            val M1 = (Attributions.M) attributions.get(2);
            val ID1  = (Attributions.Thunk)attributions.get(3);
            val N = (Attributions.N) attributions.get(4);
            val M2 = (Attributions.M) attributions.get(6);
            val ID2 = (Attributions.Thunk) attributions.get(7);
            Attributions.Ternary ternary = new Attributions.Ternary();
            ternary.setCodes(new ArrayList<>(Bool_express.getCodes()));
            ternary.setResList(new ArrayList<>());
            ternary.setOptimize(true);
            Integer res = null;
            if (Bool_express.isCanOptimize()){//常量表达式
                int value = idToValue.get(symbolTable.getVarNameByKey(Bool_express.getPlace()));//获取常量表达式的值
                // false
                if (value == 0){
                    if (ID2.getTypel() == 0){
                        res = Integer.parseInt(symbolTable.getConstValueByKey(ID2.getPlace()));
                    }
                    else{
                        res = idToValue.get(symbolTable.getVarNameByKey(ID2.getPlace()));
                    }
                }
                else{
                    if (ID1.getTypel() == 0){
                        res = Integer.parseInt(symbolTable.getConstValueByKey(ID1.getPlace()));
                    }
                    else{
                        res = idToValue.get(symbolTable.getVarNameByKey(ID1.getPlace()));
                    }
                }
                ternary.setValue(res);//设置三元式的值
                attrStack.addLast(ternary); 
            }
            else{
                backPatch(Bool_express.getTureList(),Bool_express.getCodes(),M1.getQuad());
                backPatch(Bool_express.getFalseList(),Bool_express.getCodes(),M2.getQuad());
                backPatch(N.getNextList(),N.getCodes(),nextQuad);
//            val quaternion1 = new Quaternion(Quaternion.ASSIGN,ID1.getValue(),"/","/");
//            val quaternion2 = new Quaternion(Quaternion.ASSIGN,ID2.getValue(),"/","/");
                val codes = new LinkedList<Quaternion>();
                codes.addAll(Bool_express.getCodes());
                codes.addAll(ID1.getCodes());
                codes.addAll(N.getCodes());
                codes.addAll(ID2.getCodes());
                val ternary_ResList = new LinkedList<Integer>();
                ternary_ResList.addAll(ID1.getResList());
                ternary_ResList.addAll(ID2.getResList());
                val terNary = new Attributions.Ternary(ternary_ResList,codes,false,null);
                attrStack.add(terNary);
            }
        }

    }

    private static void parseN(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        val N_nextList = new LinkedList<Integer>();
        N_nextList.add(nextQuad);
        val codes = new LinkedList<Quaternion>();
        codes.add(new Quaternion(Quaternion.JUMP, "/","/","/"));
        QuaternionList.addAll(codes);
        Attributions.N N = new Attributions.N(codes,N_nextList);
        attrStack.addLast(N);
    }

    private static void parseControl(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        val firstWord = rule.getRight().get(0);
        /*  Control -> if ( Bool_express ) M Sentence
            Control -> if ( Bool_express ) M Sentence N else M Sentence

            Control -> while ( M Bool_express ) M Sentence N
            Control -> do M Sentence N while ( M Bool_express )
            Control -> for ( Declaration M Bool_express ; M Assigns N ) M Sentence N 
           */
        switch (firstWord){
            case "if":{
                if (rule.getRight().contains("else")){
                    //if  else
                    if (rule.getRight().get(4).equals("{")){
                        //if () {sentences} else
                        if (rule.getRight().get(10).equals("{")){
                            //if () {sentences} else {sentences}
                            SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                            val attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
                            if (attributions != null) {
                                val E = (Attributions.BoolExpress)attributions.get(2);
                                val M1 = (Attributions.M)attributions.get(5);
                                val M2 = (Attributions.M)attributions.get(11);
                                val N = (Attributions.N)attributions.get(7);
                                val S1 = (Attributions.Sentences)attributions.get(6);
                                val S2 = (Attributions.Sentences)attributions.get(12);
                                backPatch(E.getTureList(),E.getCodes(),M1.getQuad());
                                backPatch(E.getFalseList(),E.getCodes(),M2.getQuad());
                                val S_nextList = new LinkedList<Integer>();
                                S_nextList.addAll(S2.getNextList());
                                S_nextList.addAll(N.getNextList());
                                S_nextList.addAll(S1.getNextList());
                                val codes = new LinkedList<Quaternion>();
                                codes.addAll(E.getCodes());
                                codes.addAll(S1.getCodes());
                                codes.addAll(N.getCodes());
                                codes.addAll(S2.getCodes());
                                Attributions.Control S = new Attributions.Control(codes,S_nextList);
                                attrStack.addLast(S);
                            }
                        }else {
                            //if () {sentences} else sentence
                            SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                            val attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
                            if (attributions != null) {
                                val E = (Attributions.BoolExpress)attributions.get(2);
                                val M1 = (Attributions.M)attributions.get(5);
                                val M2 = (Attributions.M)attributions.get(10);
                                val N = (Attributions.N)attributions.get(7);
                                val S1 = (Attributions.Sentences)attributions.get(6);
                                val S2 = (Attributions.Sentences)attributions.get(11);
                                backPatch(E.getTureList(),E.getCodes(),M1.getQuad());
                                backPatch(E.getFalseList(),E.getCodes(),M2.getQuad());
                                val S_nextList = new LinkedList<Integer>();
                                S_nextList.addAll(S2.getNextList());
                                S_nextList.addAll(N.getNextList());
                                S_nextList.addAll(S1.getNextList());
                                val codes = new LinkedList<Quaternion>();
                                codes.addAll(E.getCodes());
                                codes.addAll(S1.getCodes());
                                codes.addAll(N.getCodes());
                                codes.addAll(S2.getCodes());
                                Attributions.Control S = new Attributions.Control(codes,S_nextList);
                                attrStack.addLast(S);
                            }
                        }
                    }else {
                        //if () sentence else
                        if (rule.getRight().get(8).equals("{")){
                            //if () sentence else {sentences}
                            SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                            val attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
                            if (attributions != null) {
                                val E = (Attributions.BoolExpress)attributions.get(2);
                                val M1 = (Attributions.M)attributions.get(4);
                                val M2 = (Attributions.M)attributions.get(9);
                                val N = (Attributions.N)attributions.get(6);
                                val S1 = (Attributions.Sentences)attributions.get(5);
                                val S2 = (Attributions.Sentences)attributions.get(10);
                                backPatch(E.getTureList(),E.getCodes(),M1.getQuad());
                                backPatch(E.getFalseList(),E.getCodes(),M2.getQuad());
                                val S_nextList = new LinkedList<Integer>();
                                S_nextList.addAll(S2.getNextList());
                                S_nextList.addAll(N.getNextList());
                                S_nextList.addAll(S1.getNextList());
                                val codes = new LinkedList<Quaternion>();
                                codes.addAll(E.getCodes());
                                codes.addAll(S1.getCodes());
                                codes.addAll(N.getCodes());
                                codes.addAll(S2.getCodes());
                                Attributions.Control S = new Attributions.Control(codes,S_nextList);
                                attrStack.addLast(S);
                            }
                        }else {
                            //!!!
                            //if () sentence else sentence
                            SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                            val attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
                            if (attributions != null) {
                                val E = (Attributions.BoolExpress)attributions.get(2);
                                val M1 = (Attributions.M)attributions.get(4);
                                val M2 = (Attributions.M)attributions.get(8);
                                val N = (Attributions.N)attributions.get(6);
                                val S1 = (Attributions.Sentence)attributions.get(5);
                                val S2 = (Attributions.Sentence)attributions.get(9);
//                                System.out.println("M1="+M1.getQuad()+" M2="+M2.getQuad()+" N="+nextQuad);
//                                System.out.println(E.getCodes());
//                                System.out.println(E.getFalseList());
//                                System.out.println(N.getCodes());
                                //nextList回填
                                backPatch(E.getTureList(),E.getCodes(),M1.getQuad());
                                backPatch(E.getFalseList(),E.getCodes(),M2.getQuad());
                                backPatch(N.getNextList(),N.getCodes(),nextQuad);
                                val S_nextList = new LinkedList<Integer>();
                                S_nextList.addAll(S2.getNextList()==null? new ArrayList<>():S2.getNextList());
                                S_nextList.addAll(N.getNextList());
                                S_nextList.addAll(S1.getNextList()==null? new ArrayList<>():S1.getNextList());
                                val codes = new LinkedList<Quaternion>();
                                codes.addAll(E.getCodes());
                                codes.addAll(S1.getCodes());
                                codes.addAll(N.getCodes());
                                codes.addAll(S2.getCodes());
                                Attributions.Control S = new Attributions.Control(codes,S_nextList);
                                attrStack.addLast(S);
                            }
                        }
                    }
                }else {
                    //if
                    if (rule.getRight().contains(SymbolNameChunk.SENTENCES)){
                        //if(){sentences}
                        SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                        val attributions = SetUtil.removeManyAndRetMany(attrStack,ruleRightSize,1,ruleRightSize);
                        if (attributions != null) {
                            val E = (Attributions.BoolExpress)attributions.get(2);
                            val M = (Attributions.M)attributions.get(5);
                            val S1 = (Attributions.Sentences)attributions.get(6);
                            backPatch(E.getTureList(),E.getCodes(),M.getQuad());
                            val S_nextList = new LinkedList<Integer>();
                            S_nextList.addAll(S1.getNextList());
                            S_nextList.addAll(E.getFalseList());
                            val codes = new LinkedList<Quaternion>();
                            codes.addAll(E.getCodes());
                            codes.addAll(S1.getCodes());
                            Attributions.Control S = new Attributions.Control(codes,S_nextList);
                            attrStack.add(S);
                        }
                    }else {
                        //if()sentence
                        SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                        val attributions = SetUtil.removeManyAndRetMany(attrStack,ruleRightSize,1,ruleRightSize);
                        if (attributions != null) {
                            val E = (Attributions.BoolExpress)attributions.get(2);
                            val M = (Attributions.M)attributions.get(4);
                            val S1 = (Attributions.Sentence)attributions.get(5);
                            backPatch(E.getTureList(),E.getCodes(),M.getQuad());
                            val S_nextList = new LinkedList<Integer>();
                            List<Integer> nextList = S1.getNextList();
                            S_nextList.addAll(Objects.isNull(nextList)?new ArrayList<>():nextList);
                            S_nextList.addAll(E.getFalseList());
                            val codes = new LinkedList<Quaternion>();
                            codes.addAll(E.getCodes());
                            codes.addAll(S1.getCodes());
                            Attributions.Control S = new Attributions.Control(codes,S_nextList);
                            attrStack.add(S);
                        }
                    }
                }
            }break;
            case "while":{
                if (rule.getRight().contains(SymbolNameChunk.SENTENCES)){
                    SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                    val attributions = SetUtil.removeManyAndRetMany(attrStack,ruleRightSize,1,ruleRightSize);
                    if (attributions!=null){
                        val M1 = (Attributions.M) attributions.get(2);
                        val M2 = (Attributions.M) attributions.get(6);
                        val E = (Attributions.BoolExpress) attributions.get(3);
                        val S1 = (Attributions.Sentences) attributions.get(7);
                        val N = (Attributions.N) attributions.get(7);
                        backPatch(S1.getNextList(),S1.getCodes(),M1.getQuad());
                        backPatch(E.getTureList(),E.getCodes(),M2.getQuad());
                        val S_nextList = new LinkedList<Integer>();
                        S_nextList.addAll(E.getFalseList());
                        val codes = new LinkedList<Quaternion>();
                        codes.addAll(E.getCodes());
                        codes.addAll(S1.getCodes());
                        val quaternion = new Quaternion(Quaternion.JUMP, "/", "/", M1.getQuad().toString());
                        codes.add(quaternion);
                        QuaternionList.add(quaternion);
                        Attributions.Control S = new Attributions.Control(codes,S_nextList);
                        attrStack.add(S);
                    }
                }else{
                    SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                    val attributions = SetUtil.removeManyAndRetMany(attrStack,ruleRightSize,1,ruleRightSize);
                    if (attributions!=null){
                        val M1 = (Attributions.M) attributions.get(2);
                        val M2 = (Attributions.M) attributions.get(5);
                        val E = (Attributions.BoolExpress) attributions.get(3);
                        val S1 = (Attributions.Sentence) attributions.get(6);
                        val N = (Attributions.N) attributions.get(7);
                        backPatch(S1.getNextList()==null? new LinkedList<>():S1.getNextList(),
                                S1.getCodes(),M1.getQuad());
                        backPatch(E.getTureList(),E.getCodes(),M2.getQuad());
                        backPatch(N.getNextList(),N.getCodes(),M1.getQuad());
                        backPatch(E.getFalseList(),E.getCodes(),nextQuad);
                        val S_nextList = new LinkedList<>(E.getFalseList());
                        val codes = new LinkedList<Quaternion>();
                        codes.addAll(E.getCodes());
                        codes.addAll(S1.getCodes());
                        codes.addAll(N.getCodes());
                        Attributions.Control S = new Attributions.Control(codes,S_nextList);
                        attrStack.add(S);
                    }
                }
            }break;
            case "do":{
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                val attributions = SetUtil.removeManyAndRetMany(attrStack,ruleRightSize,1,ruleRightSize);
                if (attributions!=null){
                    val M1 = (Attributions.M) attributions.get(1);
                    val M2 = (Attributions.M) attributions.get(6);
                    val N = (Attributions.N) attributions.get(3);
                    val S1 = (Attributions.Sentence) attributions.get(2);
                    val E = (Attributions.BoolExpress) attributions.get(7);
                    backPatch(S1.getNextList() == null? new LinkedList<>():S1.getNextList(),S1.getCodes(),M2.getQuad());
                    backPatch(E.getTureList(),E.getCodes(),M1.getQuad());
                    backPatch(N.getNextList(),N.getCodes(),M2.getQuad());
                    backPatch(E.getFalseList(),E.getCodes(),nextQuad);
                    val S_nextList = new LinkedList<>(E.getFalseList());
                    val codes = new LinkedList<Quaternion>();
                    codes.addAll(S1.getCodes());
                    codes.addAll(N.getCodes());
                    codes.addAll(E.getCodes());
                    Attributions.Control S = new Attributions.Control(codes,S_nextList);
                    attrStack.addLast(S);
                }
            }break;
            case "for":{
                if (rule.getRight().contains(SymbolNameChunk.SENTENCES)){
                    SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                    val attributions = SetUtil.removeManyAndRetMany(attrStack,ruleRightSize,1,ruleRightSize);
                    if (attributions!=null){
                        val M1 = (Attributions.M) attributions.get(1);
                        val M2 = (Attributions.M) attributions.get(4);
                        val M3 = (Attributions.M) attributions.get(9);
                        val N1 = (Attributions.N) attributions.get(6);
                        val N2 = (Attributions.N) attributions.get(11);
                        val Declaration = (Attributions.Declaration) attributions.get(0);
                        val Bool_express = (Attributions.BoolExpress) attributions.get(2);
                        val Assisgns = (Attributions.Assigns) attributions.get(5);
                        val Sentence = (Attributions.Sentence) attributions.get(10);
                        backPatch(Sentence.getNextList(),Sentence.getCodes(),M2.getQuad());
                        backPatch(N2.getNextList(),Sentence.getCodes(),M2.getQuad());
                        backPatch(Bool_express.getTureList(),Bool_express.getCodes(),M3.getQuad());
                        backPatch(Bool_express.getFalseList(),Bool_express.getCodes(),nextQuad); // 注意
                        backPatch(N1.getNextList(),N1.getCodes(),M1.getQuad());
                        val control_nextList = new LinkedList<Integer>();
                        control_nextList.add(nextQuad);
                        val codes = new LinkedList<Quaternion>();
                        codes.addAll(Declaration.getCodes());
                        codes.addAll(Bool_express.getCodes());
                        codes.addAll(Assisgns.getCodes());
                        codes.addAll(N1.getCodes());
                        codes.addAll(Sentence.getCodes());
                        codes.addAll(N2.getCodes());
                        Attributions.Control control = new Attributions.Control(codes,control_nextList);
                        attrStack.add(control);
                    }
                }else {
                    // for
                    SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                    val attributions = SetUtil.removeManyAndRetMany(attrStack,ruleRightSize,1,ruleRightSize);
                    if (attributions!=null){
                        val M1 = (Attributions.M) attributions.get(3);
                        val M2 = (Attributions.M) attributions.get(6);
                        val M3 = (Attributions.M) attributions.get(10);
                        val N1 = (Attributions.N) attributions.get(8);
                        val N2 = (Attributions.N) attributions.get(12);
                        val Declaration = (Attributions.Declaration) attributions.get(2);
                        val Bool_express = (Attributions.BoolExpress) attributions.get(4);
                        val Assisgns = (Attributions.Assigns) attributions.get(7);
                        val Sentence = (Attributions.Sentence) attributions.get(11);
                        backPatch(Sentence.getNextList()==null?new LinkedList<>():Sentence.getNextList(),Sentence.getCodes(),M2.getQuad());
                        backPatch(N2.getNextList(),Sentence.getCodes(),M2.getQuad());
                        backPatch(Bool_express.getTureList(),Bool_express.getCodes(),M3.getQuad());
                        backPatch(Bool_express.getFalseList(),Bool_express.getCodes(),nextQuad); // 注意
                        backPatch(N1.getNextList(),N1.getCodes(),M1.getQuad());
                        val control_nextList = new LinkedList<Integer>();
                        control_nextList.addAll(Bool_express.getFalseList());
                        val codes = new LinkedList<Quaternion>();
                        codes.addAll(Declaration.getCodes());
                        codes.addAll(Bool_express.getCodes());
                        codes.addAll(Assisgns.getCodes());
                        codes.addAll(N1.getCodes());
                        codes.addAll(Sentence.getCodes());
                        codes.addAll(N2.getCodes());
                        Attributions.Control control = new Attributions.Control(codes,control_nextList);
                        attrStack.add(control);
                    }
                }
            }break;
        }
    }

    private static void parseIds(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        switch (ruleRightSize){
            case 1 : {
                symbolStack.removeLast();
                Attributions.Id id = (Attributions.Id) attrStack.removeLast();
                List<Integer> places = new ArrayList<>();
                List<Integer> types = new ArrayList<>();
                List<List<Integer>> ndimsArr = new ArrayList<>();
                places.add(id.getPlace());
                types.add(id.getType());
                ndimsArr.add(new ArrayList<>(id.getNdims()));
                Attributions.Ids ids = new Attributions.Ids(places,types,ndimsArr);
                attrStack.addLast(ids);
                break;
            }
            case 3 : {
                // 栈元素弹出
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,ruleRightSize);
                Attributions.Id id = (Attributions.Id) attrStack.removeLast();
                Attributions.Ids ids = (Attributions.Ids) SetUtil.removeManyAndRetOne(attrStack, ruleRightSize - 1, ruleRightSize - 1);
                // 构建属性
                List<Integer> places = new ArrayList<>();
                List<Integer> types = new ArrayList<>();
                List<List<Integer>> ndimsArr = new ArrayList<>();
                places.addAll(ids.getPlaces());
                places.add(id.getPlace());
                types.addAll(ids.getTypes());
                types.add(id.getType());
                ndimsArr.addAll(ids.getNdimsArr());
                ndimsArr.add(id.getNdims());
                // 属性入语义栈
                attrStack.addLast(new Attributions.Ids(places,types,ndimsArr));
                break;
            }
        }
    }

    private static void parseScanf(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        // 弹栈
        Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,5);
        Attributions.Ids ids = (Attributions.Ids) SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,3);
        // 属性
        List<Quaternion> codes = new ArrayList<>();
        // generate code
        int cnt = ids.getPlaces().size(); // 要输入元素的个数
        for (int var1 = 0; var1 < cnt; var1++){
            Integer key = ids.getPlaces().get(var1);
            List<Integer> isArrId = ids.getNdimsArr().get(var1); // 是否是普通变量
            String op = isArrId.isEmpty()?Quaternion.READ:Quaternion.ARR_READ;
            Quaternion code = new Quaternion(op,op.equals(Quaternion.READ)?"/": ListUtil.listToString(isArrId),"/", symbolTable.getVarNameByKey(key));
            codes.add(code);
            QuaternionList.add(code);
        }
        // 语义入栈 
        attrStack.addLast(new Attributions.Scanf(codes));
    }

    private static void parseId(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,2);
        Attributions.ArrayDimensions arrayDimensions = (Attributions.ArrayDimensions) SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,1);
        Map<String, Object> var = symbolTable.lookUpVar(word.getValue());
        Attributions.Id id = new Attributions.Id((Integer) var.get(SymbolTable.Constant.PLACE),1,arrayDimensions.getNdims());
        attrStack.addLast(id);
    }

    private static void parseSentence(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        String s = rule.getRight().get(0);
        /*  Sentence -> Control
            Sentence -> Declaration
            Sentence -> return ConstValue ;
            Sentence -> { Sentences }
            Sentence -> Printf
            Sentence -> Assigns ;
            Sentence -> Scanf */
        switch (s){
            case SymbolNameChunk.DECLARATION:{
                symbolStack.removeLast();
                Attributions.Declaration declaration = (Attributions.Declaration) attrStack.removeLast();
                attrStack.addLast(new Attributions.Sentence(new ArrayList<>(declaration.getCodes())));
                break;
            }
            case SymbolNameChunk.CONTROL: {
                // 弹栈
                symbolStack.removeLast();
                Attributions.Control control = (Attributions.Control) attrStack.removeLast();
                attrStack.addLast(new Attributions.Sentence(new ArrayList<>(control.getCodes()),control.getNextList()));
                System.out.println("control:" + control.getCodes());
                break;
            }
            case SymbolNameChunk.BOOL_EXPRESS:{
                symbolStack.removeLast();
                Attributions.BoolExpress boolExpress = (Attributions.BoolExpress) attrStack.removeLast();
                Attributions.Sentence express = new Attributions.Sentence(new ArrayList<>(boolExpress.getCodes()));
                attrStack.addLast(express);
                break;
            }
            case SymbolNameChunk.PRINTF:{
                symbolStack.removeLast();
                Attributions.Printf printf = (Attributions.Printf) attrStack.removeLast();
                System.out.println("code" + printf.getCodes());
                attrStack.addLast(new Attributions.Sentence(new ArrayList<>(printf.getCodes())));
                break;
            }
            case SymbolNameChunk.ASSIGNS:{
                // 出栈 Sentence -> Assigns ;
                symbolStack.removeLast();
                symbolStack.removeLast();
                attrStack.removeLast();
                // 获取属性
                Attributions.Assigns assigns = (Attributions.Assigns) attrStack.removeLast();
                //System.out.println("assigns:" + assigns.getCodes());
                attrStack.addLast(new Attributions.Sentence(new ArrayList<>(assigns.getCodes()),new ArrayList<>()));
                break;
            }
            case SymbolNameChunk.SCANF:{
                symbolStack.removeLast();
                Attributions.Scanf scanf = (Attributions.Scanf) attrStack.removeLast();
                attrStack.addLast(new Attributions.Sentence(new ArrayList<>(scanf.getCodes())));
                break;
            }
            case "{" : {
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,ruleRightSize);
                Attributions.Sentences sentences = (Attributions.Sentences) SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,2);
                attrStack.addLast(new Attributions.Sentence(new ArrayList<>(sentences.getCodes()),sentences.getNextList()));
                break;
            }
            case "return" : {
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,ruleRightSize);
                SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,ruleRightSize);
                // wait
                attrStack.addLast(new Attributions.Sentence(new ArrayList<>()));
                break;
            }
        }
    }

    private static void parseSentences(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        switch (ruleRightSize){
            case 1 : {
                attrStack.addLast(new Attributions.Sentences(new ArrayList<>()));
                break;
            }
            case 2 : {
                // 符号栈弹元素
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,ruleRightSize);
                // 获取Senteces的属性
                Attributions.Sentences sentences = (Attributions.Sentences) attrStack.removeLast();
                // 获取Sentece的属性
                Attributions.Sentence sentence = (Attributions.Sentence) attrStack.removeLast();
                List<Quaternion> codes = new ArrayList<>();
                codes.addAll(sentence.getCodes());
                codes.addAll(sentences.getCodes());
                attrStack.addLast(new Attributions.Sentences(codes,sentence.getNextList()));
                temp = codes;
                System.out.println("all codes:" + codes);
                break;
            }
        }
    }

    private static void parseFormats(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        switch (ruleRightSize){
            case 1 : {//Formats -> Format
                symbolStack.removeLast();
                Attributions.Format format = (Attributions.Format) attrStack.removeLast();
                ArrayList<Integer> places = new ArrayList<>();
                ArrayList<Integer> type = new ArrayList<>();
                places.add(format.getPlace());
                type.add(format.getType());
                Attributions.Formats formats = new Attributions.Formats(new ArrayList<>(format.getCodes()), places, type);
                attrStack.addLast(formats);
                break;
            }
            case 3 : {//Formats -> Formats , Format
                // 语义栈弹出元素
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                Attributions.Format format = (Attributions.Format) attrStack.removeLast();
                attrStack.removeLast();
                Attributions.Formats formats = (Attributions.Formats) attrStack.removeLast();
                // 组合新元素
                List<Quaternion> codes = new ArrayList<>(formats.getCodes());
                codes.addAll(format.getCodes());
                List<Integer> places = new ArrayList<>(formats.getPlaces());
                places.add(format.getPlace());
                List<Integer> type = new ArrayList<>(formats.getType());
                type.add(format.getType());
                // 语义栈压栈
                attrStack.addLast(new Attributions.Formats(codes,places,type));
                break;
            }
        }
    }

    private static void parseFormat(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        //Format -> Declaration_value
        symbolStack.removeLast();
        Attributions.DelValue delValue = (Attributions.DelValue) attrStack.removeLast();
        Attributions.Format format = new Attributions.Format(new ArrayList<>(delValue.getCodes()), delValue.getPlace(), delValue.getPlaceType());
        attrStack.addLast(format);
    }

    private static void parsePrintf(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        switch (ruleRightSize){
            case 7 : {//Printf -> printf ( <string> , Formats ) ;
                Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,5);
                Attributions.Formats formats = (Attributions.Formats) SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,3);
                List<Quaternion> codes = new ArrayList<>();
                // generate codes
                codes.addAll(formats.getCodes());
                List<Integer> places = formats.getPlaces();
                List<Integer> types = formats.getType();
                int cnt = places.size(); // 输出的变量的个数
                // 处理<string> 格式化
                String value = word.getValue();
                for (int i = 0; i < cnt; i++){
                    int place = places.get(i);
                    int type = types.get(i);
                    Quaternion writeCode = null;
                    // 格式化字符串的输出
                    int ii = value.indexOf("%");
                    String temp = value.substring(0,ii);
                    if (temp.length() != 0){
                        int place1 = symbolTable.incrementConstIndex();
                        String constName = symbolTable.getConstName();
                        HashMap<String, Object> map = new HashMap<>();
                        map.put(SymbolTable.Constant.PLACE,place1);
                        map.put(SymbolTable.Constant.VAR_TYPE,"<string>");
                        map.put(SymbolTable.Constant.VAR_NAME,constName);
                        map.put(SymbolTable.Constant.CONST_VALUE,temp);
                        symbolTable.addConst(place1,map);
                        codes.add(new Quaternion(Quaternion.PRINTF_STRING,constName,"/","/"));
                    }
                    if (ii + 2 < value.length()){
                        value = value.substring(ii + 2);
                    }
                    else{
                        value = "";
                    }
                    if (type == 1){
                        writeCode = new Quaternion(Quaternion.PRINTF,symbolTable.getVarNameByKey(place),"/","/");
                    }
                    else if (type == 0){
                        Map<String, Object> var = symbolTable.getConstSymbol().get(place);
                        Object tt = var.get(SymbolTable.Constant.VAR_TYPE);
                        if (tt.equals("<string>")){
                            writeCode = new Quaternion(Quaternion.PRINTF_STRING,var.get(SymbolTable.Constant.VAR_NAME).toString(),"/","/");
                        }
                        else {
                            writeCode = new Quaternion(Quaternion.PRINTF_CONST,var.get(SymbolTable.Constant.CONST_VALUE).toString(),"/","/");
                        }
                    }
                    codes.add(writeCode);
                    QuaternionList.add(writeCode);
                }
                if (value.length() > 0){
                    codes.add(new Quaternion(Quaternion.PRINTF_STRING,"/","/","/"));
                }
                // fill codes
                Attributions.Printf printf = new Attributions.Printf(codes);
                attrStack.addLast(printf);
                break;
            }
            case 5 : {//Printf -> printf ( <string> ) ;
                Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack,5,3);
                SetUtil.removeManyAndRetOne(attrStack,5,-1);
                // fill
                int constIndex = symbolTable.incrementConstIndex();
                HashMap<String, Object> temp = new HashMap<>();
                temp.put(SymbolTable.Constant.CONST_VALUE,word.getValue());//常量值
                temp.put(SymbolTable.Constant.VAR_TYPE,"<string>");//常量类型
                String constName = symbolTable.getConstName();//获取常量名
                temp.put(SymbolTable.Constant.VAR_NAME, constName);//常量名 
                symbolTable.addConst(constIndex,temp); // 加入常量表
                Quaternion code = new Quaternion(Quaternion.PRINTF_STRING,constName,"/","/");
                List<Quaternion> codes = new ArrayList<>();
                codes.add(code);
                QuaternionList.add(code);
                attrStack.addLast(new Attributions.Printf(codes));
                break;
            }
        }
    }

    private static void parseThunk(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        switch (ruleRightSize){
            case 1 : {
                if (rule.getRight().get(0).equals("ConstValue")){
                    Word word = (Word) symbolStack.removeLast();
                    Attributions.ConstValue constValue = (Attributions.ConstValue) attrStack.removeLast();
                    val quaternion = new Quaternion(Quaternion.ASSIGN,symbolTable.getConstValueByKey(constValue.getPlace()),"/","/");
                    val codes = new LinkedList<Quaternion>();
                    codes.addLast(quaternion);
                    QuaternionList.add(quaternion);
                    val thunk_ResList = new LinkedList<Integer>();
                    thunk_ResList.add(nextQuad);
                    Attributions.Thunk thunk = new Attributions.Thunk(constValue.getPlace(), new ArrayList<>(), 0,codes,thunk_ResList);
                    attrStack.addLast(thunk);
                }
            }break;
            case 2 : {
                // 获取标识符对应的单词
                Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack,2,2);
                // 获取数组相关的属性
                Attributions.ArrayDimensions arrayDimensions = (Attributions.ArrayDimensions) SetUtil.removeManyAndRetOne(attrStack,2,1);
                // 获取标识符对应的符号表信息
                Map<String, Object> var = symbolTable.lookUpVar(word.getValue());
                // 标识符在符号表中的地址
                Integer place = (Integer) var.get(SymbolTable.Constant.PLACE);
                // 非数组
                if (arrayDimensions.getNdims().isEmpty()){
                    //三元判断专用
                    //已修改
                    val quaternion = new Quaternion(Quaternion.ASSIGN,symbolTable.getConstValueByKey(place),"/","/");
                    val codes = new LinkedList<Quaternion>();
                    codes.addLast(quaternion);
                    QuaternionList.add(quaternion);
                    val thunk_ResList = new LinkedList<Integer>();
                    thunk_ResList.add(nextQuad);
                    Attributions.Thunk thunk = new Attributions.Thunk(place, new ArrayList<>(), 1,codes,thunk_ResList);
                    attrStack.addLast(thunk);
                }
                else {
                    Attributions.Thunk thunk = new Attributions.Thunk(place,arrayDimensions.getNdims(),1);
                    attrStack.addLast(thunk);
                }
                break;
            }
        }
    }

    /**
     * 处理比较运算符
     * @param rule
     * @param symbolStack
     * @param attrStack
     * @param ruleRightSize
     */
    private static void parseOperationCompare(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        Word word = symbolStack.removeLast();
        attrStack.removeLast();
        Attributions.OperationCompare operationCompare = new Attributions.OperationCompare(word.getValue());
        attrStack.addLast(operationCompare);
    }

    private static void parseArrayDim(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        switch (ruleRightSize){
            case 1 : {
//                System.out.println(symbolStack);
//                int numofword=symbolStack.size();
//                Word word3=symbolStack.get(1);
//                //System.out.println(word3);
//                if(Objects.equals(word3.type, "identifier"))
//                {
//                    System.out.println("这是stuct!!!!");
//                    isstuect=true;
//                    structname=symbolStack.get(numofword-1).value;
//
//                }
                attrStack.addLast(new Attributions.ArrayDimensions());
                int numofword=symbolStack.size();
                Word word=symbolStack.get(numofword-2);
                if(Objects.equals(word.getValue(), structname))
                {
                    structassignname=symbolStack.get(numofword-1).getValue();
                    isstructassign=true;
                }
                //System.out.println(structassignname);
                if(Objects.equals(symbolStack.get(numofword-1).getValue(), structname))
                {
                    isgetstructvalue=true;
                }
                break;
            }
            case 3 : {
                Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack, 3, 2);
                SetUtil.removeManyAndRetOne(attrStack,3,-1);
                // 整型常量
                Integer ndim = Integer.parseInt(word.getValue());
                Attributions.ArrayDimensions rr = new Attributions.ArrayDimensions();
                rr.addDim(ndim);
                attrStack.addLast(rr);
                break;
            }
            case 4 : {
                Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,2);
                Integer ndim = Integer.parseInt(word.getValue());
                Attributions.ArrayDimensions dimensions = (Attributions.ArrayDimensions)SetUtil.removeManyAndRetOne(attrStack,4,4);
                Attributions.ArrayDimensions rr = new Attributions.ArrayDimensions();
                rr.addAll(dimensions.getNdims());
                rr.addDim(ndim);
                attrStack.addLast(rr);
                if(isstructassign)
                {
                    isstructarrayassign=true;
                    structarraydim=ndim;
                }
                if (isgetstructvalue)
                {
                    structarraydimptr=ndim;
                }
                //System.out.println(rr.getNdims());
                break;
            }
        }
    }

    private static void parseM(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        val firstSymbol = rule.getRight().get(0);
        if (firstSymbol.equals(Grammar.NULL_CHAR)){
            // M 默认为0 后续处理跳转位置问题
            Attributions.M m = new Attributions.M(nextQuad);
            attrStack.addLast(m);
        }
    }

    private static void parseBoolExperss(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        /*# 布尔运算
            Bool_express -> Bool_express || M Bool_express
            Bool_express -> ! Bool_express
            Bool_express -> Bool_express && M Bool_express
            Bool_express -> ( Bool_express )
            Bool_express -> Bool_express Operation_compare Bool_express
            Bool_express -> ConstValue
            Bool_express -> identifier ArrayDimensions
            Bool_express -> identifier ArrayDimensions . identifier */
        val firstSymbol = rule.getRight().get(0);
        switch (firstSymbol){
            case SymbolNameChunk.BOOL_EXPRESS:{
                //如果是Bool_express || M Bool_express
                switch (rule.getRight().get(1)) {
                    case "||": {
                        SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, -1);
                        LinkedList<Object> attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
                        if (attributions != null) {
                            Attributions.BoolExpress E1 = (Attributions.BoolExpress) attributions.get(0);
                            Attributions.BoolExpress E2 = (Attributions.BoolExpress) attributions.get(3);
                            Attributions.M m = (Attributions.M) attributions.get(2);
                            val E1_FalseList = E1.getFalseList();
                            backPatch(E1_FalseList, E1.getCodes(), m.getQuad());
                            val E_TrueList = new LinkedList<>(E2.getTureList());
                            E_TrueList.addAll(E1.getTureList());
                            val E_FalseList = E2.getFalseList();
                            val E_codes = new LinkedList<>(E1.getCodes());
                            E_codes.addAll(E2.getCodes());
                            Attributions.BoolExpress E = new Attributions.BoolExpress(E_codes, E_FalseList, E_TrueList);
                            attrStack.addLast(E);
                        }
                        break;
                    }
                    case "&&": {
                        SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, -1);
                        LinkedList<Object> attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
                        if (attributions != null) {
                            Attributions.BoolExpress E1 = (Attributions.BoolExpress) attributions.get(0);
                            Attributions.BoolExpress E2 = (Attributions.BoolExpress) attributions.get(3);
                            Attributions.M m = (Attributions.M) attributions.get(2);
                            val E1_TureList = E1.getTureList();
                            backPatch(E1_TureList, E1.getCodes(), m.getQuad());
                            val E_TrueList = E2.getTureList();
                            val E_FalseList = new LinkedList<>(E2.getFalseList());
                            E_FalseList.addAll(E1.getFalseList());
                            val E_codes = new LinkedList<>(E1.getCodes());
                            E_codes.addAll(E2.getCodes());
                            Attributions.BoolExpress E = new Attributions.BoolExpress(E_codes, E_FalseList, E_TrueList);
                            attrStack.addLast(E);
                        }
                        break;
                    }
                    case SymbolNameChunk.LOGIC_SYMBOL: {
                        //Bool_express -> Bool_express Operation_compare Bool_express
                        SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, 2);
                        val attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
                        if (attributions != null) {
                            val Operate = (Attributions.OperationCompare) attributions.get(1);
                            val ID1 = (Attributions.BoolExpress) attributions.get(0);
                            val ID2 = (Attributions.BoolExpress) attributions.get(2);

                            // 可以优化跳转
                            if (ID1.isCanOptimize() && ID2.isCanOptimize()) {
                                ArrayList<Quaternion> codes = new ArrayList<>();
                                codes.addAll(ID1.getCodes());
                                codes.addAll(ID2.getCodes());
                                double v1;
                                double v2;
                                Integer t1 = ID1.getType();
                                Integer t2 = ID2.getType();
                                //System.out.println("ti="+t1+"t2="+t2);
                                if (t1 == 0 && t2 == 0) {//常量与常量比较
                                    v1 = Double.parseDouble(symbolTable.getConstValueByKey(ID1.getPlace()));
                                    v2 = Double.parseDouble(symbolTable.getConstValueByKey(ID2.getPlace()));
                                } else if (t1 == 1 && t2 == 0) {//变量与常量比较
                                    if(isgetstructvalue)
                                    {/*当在处理结构体成员（如 a[0].b）时，
                                        变量的值不能直接通过普通变量表查到，
                                        而是需要通过结构体成员的特殊方式获取。 */
                                        v1= Double.parseDouble(ID1.getValue().getValue());
//                                        System.out.println(v1);
                                        v2 = Double.parseDouble(symbolTable.getConstValueByKey(ID2.getPlace()));
//                                        System.out.println(v2);
                                    }
                                    else {
                                        v1 = idToValue.get(symbolTable.getVarNameByKey(ID1.getPlace()));
                                        v2 = Double.parseDouble(symbolTable.getConstValueByKey(ID2.getPlace()));
                                    }
                                } else if (t1 == 0 && t2 == 1) {//常量与变量比较
                                    if(isgetstructvalue){
                                        v1 = Double.parseDouble(symbolTable.getConstValueByKey(ID1.getPlace()));
                                        v2 = Double.parseDouble(ID2.getValue().getValue());
                                    }
                                    else{
                                        v1 = Double.parseDouble(symbolTable.getConstValueByKey(ID1.getPlace()));
                                        v2 = idToValue.get(symbolTable.getVarNameByKey(ID2.getPlace()));
                                    }
                                    
                                } else {//变量与变量比较
//                                    System.out.println(isgetstructvalue);
                                    if(isgetstructvalue)
                                    {
                                        double v3= Double.parseDouble(ID1.getValue().getValue());
//                                        System.out.println(idToValue);
                                        v2 = idToValue.get(symbolTable.getVarNameByKey(ID2.getPlace()));
                                        v1=v3;
                                    }
                                    else {
                                        v1 = idToValue.get(symbolTable.getVarNameByKey(ID1.getPlace()));
                                        v2 = idToValue.get(symbolTable.getVarNameByKey(ID2.getPlace()));
                                    }
                                }
                                int place = symbolTable.getVarSymbol().size(); // 临时变量地址
                                String tempVarName = symbolTable.getTempVarName();
                                Map<String, Object> data = new HashMap<>();
                                data.put(SymbolTable.Constant.VAR_NAME, tempVarName);
                                data.put(SymbolTable.Constant.PLACE, place);
                                data.put(SymbolTable.Constant.VAR_TYPE, "int");
                                //System.out.println(data);
                                //symbolTable.getVarSymbol().put(place,data);
                                symbolTable.addVar(place, data);
                                //System.out.println(symbolTable.getVarSymbol());
                                switch (Operate.getType()) {

                                    case ">": {
                                        idToValue.put(tempVarName, v1 > v2 ? 1 : 0);
                                        break;
                                    }
                                    case "<": {
                                        idToValue.put(tempVarName, v1 < v2 ? 1 : 0);
                                        break;
                                    }
                                    case "==": {
                                        idToValue.put(tempVarName, v1 == v2 ? 1 : 0);
                                        break;
                                    }
                                    case "!=": {
                                        idToValue.put(tempVarName, v1 != v2 ? 1 : 0);
                                        break;
                                    }
                                    case ">=": {
                                        idToValue.put(tempVarName, v1 >= v2 ? 1 : 0);
                                        break;
                                    }
                                    case "<=": {
                                        idToValue.put(tempVarName, v1 <= v2 ? 1 : 0);
                                    }
                                }
                                //System.out.println(ID1.getName());
                                //System.out.println(v2);
                                Quaternion quaternion1=new Quaternion(Operate.getType(),symbolTable.valueOrNameByKey(ID1.getPlace(), ID1.getType()),symbolTable.getConstValueByKey(ID2.getPlace()),tempVarName);
                                codes.add(quaternion1);
                                Quaternion quaternion2=new Quaternion("FJ","/",tempVarName,"/");
                                codes.add(quaternion2);
                                QuaternionList.add(quaternion1);
                                QuaternionList.add(quaternion2);
                                List<Integer> falselist=new ArrayList<>();
                                falselist.add(QuaternionList.size()-1);
                                Attributions.BoolExpress e = new Attributions.BoolExpress(codes, new ArrayList<>(),falselist , place, 1, true);
//                                System.out.println(e.getFalseList());
                                attrStack.add(e);
                            } else {
                                val E_TrueList = new LinkedList<Integer>();
                                E_TrueList.add(nextQuad);
                                val E_FalseList = new LinkedList<Integer>();
                                E_FalseList.add(nextQuad + 1);
                                val codes = new LinkedList<Quaternion>();
                                codes.add(new Quaternion(Quaternion.JUMP_WITH_CONDITION + Operate.getType(),
                                        symbolTable.valueOrNameByKey(ID1.getPlace(), ID1.getType()),
                                        symbolTable.valueOrNameByKey(ID2.getPlace(), ID2.getType()), "0"));
                                codes.add(new Quaternion(Quaternion.JUMP, "/", "/", "0"));
                                //加入全局四元式中
                                QuaternionList.addAll(codes);
                                Attributions.BoolExpress E = new Attributions.BoolExpress(codes, E_TrueList, E_FalseList);
                                E.setCanOptimize(false);
                                attrStack.add(E);
                            }
                        }
                        break;
                    }
                }
            }break;
            case "!":{
                SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize,-1);
                val E1 = (Attributions.BoolExpress) SetUtil.removeManyAndRetOne(attrStack, ruleRightSize, 1);
                LinkedList<Integer> E_FalseList = new LinkedList<>(E1.getTureList());
                LinkedList<Integer> E_TrueList = new LinkedList<>(E1.getFalseList());
                val E_codes = E1.getCodes();
                Attributions.BoolExpress E = new Attributions.BoolExpress(E_codes,E_TrueList,E_FalseList);
                attrStack.add(E);
            }break;
            case "(":{
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                val E1 = (Attributions.BoolExpress) SetUtil.removeManyAndRetOne(attrStack, ruleRightSize, 2);
                attrStack.add(E1);
            }break;
            case SymbolNameChunk.IDENTIFIER:{
                if (ruleRightSize==2){
                    Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, ruleRightSize);
                    val arr = (Attributions.ArrayDimensions) SetUtil.removeManyAndRetOne(attrStack,1,1);
                    SetUtil.removeManyAndRetOne(attrStack,1,1);
                    if (arr.getNdims().isEmpty()){
                        val E_TureList = new LinkedList<Integer>();
                        val E_FalseList = new LinkedList<Integer>();
                        val codes = new LinkedList<Quaternion>();
                        Attributions.BoolExpress E = new Attributions.BoolExpress(codes,E_TureList,E_FalseList,(Integer)
                                symbolTable.lookUpVar(word.getValue()).get(SymbolTable.Constant.PLACE),1);
                        // 判断标识符是否在循环内
                        Object enter_line = symbolTable.lookUpVar(word.getValue()).get(SymbolTable.Constant.ENTER_FOR);
                        Object exit_line = symbolTable.lookUpVar(word.getValue()).get(SymbolTable.Constant.EXIT_FOR);
                        // 循环内
                        if ((enter_line != null && exit_line != null) && judgeLoop(word.getLine(), (int) enter_line,(int)exit_line)){
                            E.setCanOptimize(false);
                        }
                        else{
                            E.setCanOptimize(true);
                        }
                        attrStack.addLast(E);
                    }
                    else{
                        // 数组
                    }
                } else if (ruleRightSize==4) {
                    //System.out.println(attrStack);
                    LinkedList<Object> words=SetUtil.removeManyAndRetMany(symbolStack,ruleRightSize,1,4);
                    val arr = (Attributions.ArrayDimensions) SetUtil.removeManyAndRetOne(attrStack,4,3);
                    //System.out.println(arr);
                    Word identifer1= (Word) words.get(0);
                    String name1=identifer1.getValue();
                    Word identifer2= (Word) words.get(3);
                    String name2=identifer2.getValue();
                    Integer dim=arr.getNdims().get(0);
                    if(name1.equals(structassignname))
                    {
                        String tmp=name1+"["+dim+"]"+"."+name2;
                        //System.out.println(tmp);
                        val E_TureList = new LinkedList<Integer>();
                        val E_FalseList = new LinkedList<Integer>();
                        val codes = new LinkedList<Quaternion>();
                        Word word=structidToValue.get(tmp);
                        //System.out.println(word);
                        Attributions.BoolExpress E=new Attributions.BoolExpress(codes,E_TureList,E_FalseList,word,1,tmp);
                        attrStack.add(E);
                        isgetstructvalue=true;
                    }
                }
            }break;
            case SymbolNameChunk.CONST_VALUE:{
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,ruleRightSize);
                val constValue = (Attributions.ConstValue)SetUtil.removeManyAndRetOne(attrStack, ruleRightSize, 1);
                val E_TrueList = new LinkedList<Integer>();
                val E_FalseList = new LinkedList<Integer>();
                val codes = new LinkedList<Quaternion>();
                Attributions.BoolExpress E = new Attributions.BoolExpress(codes,E_TrueList,E_FalseList,constValue.getPlace(),0,true);
                attrStack.add(E);
            }break;
        }
    }
    private static void parsestructdel(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        if(ruleRightSize==1)
        {
            //SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
            //System.out.println(symbolStack);
            for(int i=0;i<symbolStack.size();i++)
            {
                if(Objects.equals(symbolStack.get(i).type, "struct"))
                {
                    //System.out.println("这是stuct!!!!");
                    isstuect=false;
                    structname=symbolStack.get(i+1).value;
                    break;
                }
            }
            attrStack.addLast(new Attributions.Structdeclarations(new ArrayList<>()));
        } else if (ruleRightSize==2)
        {
            //System.out.println(symbolStack);
            //System.out.println(structlist);
            //System.out.println(isstuect);
            SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,ruleRightSize);
            Attributions.Structdeclarations structdeclarations= (Attributions.Structdeclarations) attrStack.removeLast();
            attrStack.removeLast();
            attrStack.addLast(structdeclarations);
//            symbolStack.removeLast();
//            Attributions.Declaration declaration = (Attributions.Declaration) attrStack.removeLast();
//            attrStack.addLast(new Attributions.Structdeclarations(new ArrayList<>(declaration.getCodes())));
        }
    }
    private static void parsestructdeclaration(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        // if (ruleRightSize==4) {
        //     //System.out.println(attrStack);
        //     SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
        //     LinkedList<Object> attributions=SetUtil.removeManyAndRetMany(attrStack,ruleRightSize,1,4);
        //     Attributions.ArrayDimensions arrayDimensions= (Attributions.ArrayDimensions) attributions.get(1);
        //     Attributions.DelValue delValue= (Attributions.DelValue) attributions.get(3);
        //     //System.out.println(delValue.getCodes());
        //     //System.out.println(arrayDimensions.getNdims());
        //     Attributions.Structdeclaration structdeclaration=new Attributions.Structdeclaration(arrayDimensions.getNdims(),delValue.getCodes());
        //     attrStack.add(structdeclaration);
        // }
        if (ruleRightSize == 4) {
        SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, -1);
        LinkedList<Object> attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, 4);
        Attributions.ArrayDimensions arrayDimensions = (Attributions.ArrayDimensions) attributions.get(1);
        Attributions.DelValue delValue = (Attributions.DelValue) attributions.get(3);

        // 调试输出
        System.out.println("parsestructdeclaration: delValue.getCodes() 内容如下：");
        for (Quaternion q : delValue.getCodes()) {
            System.out.println(q);
        }

        Attributions.Structdeclaration structdeclaration = new Attributions.Structdeclaration(arrayDimensions.getNdims(), delValue.getCodes());
        attrStack.add(structdeclaration);
    }
    }
    private static void parseMain(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
        SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,-1);
        attrStack.add(new Attributions.Main(new ArrayList<>()));
    }
    private static void parseV(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        if(!Objects.equals(rule.getRight().get(0), "$"))
        {
            //System.out.println(rule.getRight().get(0));
            SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
            SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,-1);
        }
        attrStack.add(new Attributions.V(new ArrayList<>()));
    }
    private static void parseStruct(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
        SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,-1);
        attrStack.add(new Attributions.Struct(new ArrayList<>()));
    }
    private static void parseS(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
        SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,-1);
        attrStack.add(new Attributions.S(new ArrayList<>()));
    }

    private static void parseelement(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        if(ruleRightSize==1)
        {//Element -> Declaration_value
            //System.out.println(attrStack);
            SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);//符号栈出栈
            if(isstructarrayassign)
            {
                structptr=structlist.size()-1;//
                //System.out.println(attrStack);
                Attributions.DelValue delValue = (Attributions.DelValue) attrStack.removeLast();//语义栈出栈
                String tmp=structassignname+"["+structarraydimptr+"]"+"."+structlist.get(structptr).getValue();
                //System.out.println(tmp);
                String value=symbolTable.valueOrNameByKey(delValue.getPlace(),delValue.getPlaceType());
                //System.out.println(value);
                Quaternion quaternion=new Quaternion(Quaternion.ASSIGN,value,"/",tmp);
                Word word=new Word(value,structlist.get(structptr).getType(),Integer.MIN_VALUE);
                structidToValue.put(tmp,word);
                //System.out.println(quaternion);
                Stack<Quaternion> codes=new Stack<>();
                codes.add(quaternion);
                Attributions.Element element=new Attributions.Element(codes);
                attrStack.addLast(element);
                //System.out.println(structidToValue);
                //System.out.println(element.getCodes());
                structptr--;
            }
            // else if (isstructassign) {
            //     Attributions.DelValue delValue = (Attributions.DelValue) attrStack.removeLast();
            
            //     // 成员名应在语义属性中传下，或 symbolStack 中找
            //     String memberName = structlist.get(structptr).getValue();  // ?? 不可靠
            //     String tmp = structassignname + "." + memberName;
            
            //     String value = symbolTable.valueOrNameByKey(delValue.getPlace(), delValue.getPlaceType());
            //     Quaternion quaternion = new Quaternion(Quaternion.ASSIGN, value, null, tmp);
            
            //     Stack<Quaternion> codes = new Stack<>();
            //     codes.add(quaternion);
            //     Attributions.Element element = new Attributions.Element(codes);
            //     attrStack.addLast(element);
            // }
            
            else{
                System.out.println("哈哈哈哈" + isstructassign);
                Attributions.DelValue delValue = (Attributions.DelValue) attrStack.removeLast();
                Stack<Quaternion> codes=new Stack<>();
                for(int i=delValue.getCodes().size()-1;i>=0;i--)
                {
                    codes.add(delValue.getCodes().get(i));
                }
                Attributions.Element element=new Attributions.Element(codes);
                attrStack.addLast(element);
            }
        } else if (ruleRightSize==3) {//Element -> Declaration_value , Element
            //System.out.println(attrStack);
            SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
            if(isstructarrayassign)
            {
                LinkedList<Object> attributions=SetUtil.removeManyAndRetMany(attrStack,ruleRightSize,1,3);
                //System.out.println(attributions);
                Attributions.DelValue delValue= (Attributions.DelValue) attributions.get(0);
                Attributions.Element element=(Attributions.Element) attributions.get(2);
                String tmp=structassignname+"["+structarraydimptr+"]"+"."+structlist.get(structptr).getValue();
                String value=symbolTable.valueOrNameByKey(delValue.getPlace(),delValue.getPlaceType());
                Quaternion quaternion=new Quaternion(Quaternion.ASSIGN,value,"/",tmp);
                Word word=new Word(value,structlist.get(structptr).getType(),Integer.MIN_VALUE);
                structidToValue.put(tmp,word);
                //System.out.println(quaternion);
                Stack<Quaternion> codes=element.getCodes();
                codes.add(quaternion);
                Attributions.Element newelement=new Attributions.Element(codes);
                attrStack.addLast(newelement);
                //System.out.println(structidToValue);
                //System.out.println(newelement.getCodes());
                structptr--;
            }
            else if(isstuect){
                LinkedList<Object> attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, 3);
                Attributions.DelValue delValue = (Attributions.DelValue) attributions.get(0);
                Attributions.Element element = (Attributions.Element) attributions.get(2);
                Stack<Quaternion> codes = element.getCodes();
                List<Attributions.DelValue> delValues = element.getDelValues();
                delValues.add(0, delValue); // 保证顺序一致
                Attributions.Element newElement = new Attributions.Element(codes, delValues);
                attrStack.addLast(newElement);
            }
            else {
                LinkedList<Object> attributions=SetUtil.removeManyAndRetMany(attrStack,ruleRightSize,1,3);
                //System.out.println(attributions);
                Attributions.DelValue delValue= (Attributions.DelValue) attributions.get(0);
                Attributions.Element element=(Attributions.Element) attributions.get(2);
                Stack<Quaternion> codes=element.getCodes();
                for(int i=delValue.getCodes().size()-1;i>=0;i--)
                {
                    codes.add(delValue.getCodes().get(i));
                }
                Attributions.Element newelement=new Attributions.Element(codes);
                attrStack.addLast(newelement);
            }
        }
    }
    /**
     * backPatch
     *执行回填
     * @param SourceList 出口链
     * @param codes 四元式
     * @param quad 跳转标记位置
     * @return void
     **/
    private static void backPatch(List<Integer> SourceList, List<Quaternion> codes, Integer quad) {
        //先写成直接从全局四元式链中拿的实现方法
        SourceList.forEach(item->{
            try{
                val quaternion = QuaternionList.get(item);
                quaternion.setArg1(String.valueOf(quad));
            }catch (IndexOutOfBoundsException e){
                throw new RuntimeException("四元式链越界，回填错误！");
            }
        });
    }
    /**
     * backPatch
     *
     * @param SourceList 回填的链
     * @param ID 回填的变量名
     * @return void
     **/
    private static void backPatch(List<Integer> SourceList, String ID) {
        //先写成直接从全局四元式链中拿的实现方法
        SourceList.forEach(item->{
            try{
                val quaternion = QuaternionList.get(item);
                quaternion.setRes(ID);
            }catch (IndexOutOfBoundsException e){
                throw new RuntimeException("四元式链越界，回填错误！");
            }
        });
    }

    private static void parseNext(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        //Next -> identifier , Next
        //Next -> identifier = Declaration_value Next_small
        //Next -> identifier = { Element } // 结构体赋值
        //Next -> identifier ArrayDimensions // 数组赋值
        //Next -> identifier // 普通赋值
        switch (ruleRightSize){
            case 2 : {
                Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,ruleRightSize);
                //System.out.println(word);
                Attributions.ArrayDimensions dimensions = (Attributions.ArrayDimensions) SetUtil.removeManyAndRetOne(attrStack,2,1);
                Map<String, Object> var = symbolTable.lookUpVar(word.getValue());//根据变量名获取变量信息
                // 是普通标识符 即相当于ArrayDimensions为空(相当于没有维度)
                if (dimensions.getNdims().isEmpty()){
                    var.put(SymbolTable.Constant.VAR_TYPE,curDelType);//
                    if(isstuect)
                    {
                        Word tmp=new Word(word.getValue(),curDelType, Integer.MIN_VALUE);
                        structlist.add(tmp);
                    }
                }
                // 是数组标识符
                else{
                    var.put(SymbolTable.Constant.VAR_TYPE,curDelType + "[]");
                    var.put(SymbolTable.Constant.NDIM, dimensions.getNdims().size()); // 维度
                    var.put(SymbolTable.Constant.NDIM_SIZE,dimensions.getNdims()); // 具体维度的大小
                }
                // 语义入栈
//                System.out.println(var);
                attrStack.addLast(new Attributions.Next(new ArrayList<>()));
                break;
            }
            case 3 : {
                Word first = (Word) SetUtil.removeManyAndRetOne(symbolStack,3,3);
                Attributions.Next attr = (Attributions.Next) SetUtil.removeManyAndRetOne(attrStack, 3, 1);
                // 填充类型信息
                Map<String, Object> var = symbolTable.lookUpVar(first.getValue());
                var.put(SymbolTable.Constant.VAR_TYPE,curDelType);
                // 语义
                Attributions.Next next = new Attributions.Next(attr.getCodes());
                attrStack.addLast(next);
                break;
            }
            case 4 : {
                //Next -> identifier = Declaration_value Next_small
                Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack, 4, 4);
                Attributions.NextSmall nextSmall = (Attributions.NextSmall) attrStack.removeLast();
                SetUtil.forEachStack(attrStack);
                Attributions.DelValue delValue = (Attributions.DelValue) attrStack.removeLast();//获取声明值
                SetUtil.removeManyAndRetOne(attrStack,2,2);
                // 填充类型信息
                Map<String, Object> var = symbolTable.lookUpVar(word.getValue());
                var.put(SymbolTable.Constant.VAR_TYPE,curDelType);
                // 语义
                List<Quaternion> codes = new ArrayList<>(delValue.getCodes());
                //生成赋值四元式
                Quaternion code = new Quaternion(Quaternion.ASSIGN,symbolTable.valueOrNameByKey(delValue.getPlace(),delValue.getPlaceType()),"/",word.getValue());
                codes.add(code);
                codes.addAll(nextSmall.getCodes());
                QuaternionList.add(code);
                //将变量名和值的映射关系存入idToValue 例如idToValue.put("a",1)
                idToValue.put(word.getValue(), Integer.parseInt(symbolTable.valueOrNameByKey(delValue.getPlace(),delValue.getPlaceType())));
                attrStack.addLast(new Attributions.Next(codes));
            }
        }
    }

    private static void parseDeclaration(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
//        System.out.println(symbolStack);
//        System.out.println(attrStack);
        // String s = rule.getRight().get(0);
        // if(Objects.equals(s, "identifier"))
        // {
        //     SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
        //     Attributions.Structdeclaration structdeclaration= (Attributions.Structdeclaration) SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,2);
        //     Attributions.Declaration declaration=new Attributions.Declaration(structdeclaration.getCodes());
        //     attrStack.add(declaration);
        // }else{
        //     SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
        //     Attributions.Next next = (Attributions.Next) SetUtil.removeManyAndRetOne(attrStack,ruleRightSize, 2);
        //     Attributions.Declaration declaration = new Attributions.Declaration(new ArrayList<>(next.getCodes()));
        //     //System.out.println(declaration.getCodes());
        //     attrStack.addLast(declaration);
        // }
        String s = rule.getRight().get(0);
        if (Objects.equals(s, "identifier")) {
            SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, -1);
            Attributions.Structdeclaration structdeclaration = (Attributions.Structdeclaration) SetUtil.removeManyAndRetOne(attrStack, ruleRightSize, 2);

            // 调试输出，后续递归完善
            //System.out.println("结构体声明，成员赋值四元式如下：");
            for (Quaternion q : structdeclaration.getCodes()) {
                System.out.println(q);
            }

            // 这里后续会递归完善 structdeclaration.getCodes() 的生成
            Attributions.Declaration declaration = new Attributions.Declaration(structdeclaration.getCodes());
            attrStack.add(declaration);
        } else {
            SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, -1);
            Attributions.Next next = (Attributions.Next) SetUtil.removeManyAndRetOne(attrStack, ruleRightSize, 2);
            Attributions.Declaration declaration = new Attributions.Declaration(new ArrayList<>(next.getCodes()));
            attrStack.addLast(declaration);
        }
    }

    private static void parseNextSmall(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        String s = rule.getRight().get(0);
        switch (s){
            case Grammar.NULL_CHAR: {
                attrStack.addLast(new Attributions.NextSmall(new ArrayList<>()));
                break;
            }
            case "," : {
                SetUtil.removeManyAndRetOne(symbolStack,2,-1);
                Attributions.Next attr = (Attributions.Next) SetUtil.removeManyAndRetOne(attrStack, 2, 1);;
                attrStack.addLast(new Attributions.NextSmall(attr.getCodes()));
                break;
            }
        }
    }

    private static void parseVarType(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize,Word wordnext) {
        Word word = symbolStack.removeLast();
        //System.out.println(wordnext);
        //System.out.println(word);
        //System.out.println(attrStack);
        attrStack.removeLast();
        // real process
        Attributions.VarType varType = new Attributions.VarType(word.getValue());
        attrStack.addLast(varType);
        curDelType = word.getType(); // 设置当前声明的类型
        //System.out.println("curDelType:"+curDelType);
    }

    private static void parseAssign(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        Word word = symbolStack.removeLast();//符号栈出栈
        attrStack.removeLast();//属性栈出栈
        Attributions.Assign assign = new Attributions.Assign(word.getValue());//创建赋值属性
        attrStack.addLast(assign);//属性栈入栈
    }

    private static void parseAssigns(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        /*Assigns -> identifier ArrayDimensions Assign
        Assigns -> identifier ArrayDimensions = Declaration_value
        Assigns -> identifier += identifier . identifier [ identifier ]
        Assigns -> $ */
        String first = rule.getRight().get(0); // 右部第一个字符
        //System.out.println(first);
        switch (first){
            case Grammar.NULL_CHAR : {
                attrStack.add(new Attributions.Assigns(new ArrayList<>()));
                break;
            }
            case "identifier" : {
                if (ruleRightSize == 3){
                    Word s_word = (Word) SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,ruleRightSize);
                    Attributions assign = (Attributions) SetUtil.removeManyAndRetOne(attrStack,1,1);
                    Attributions.ArrayDimensions arrayDimensions = (Attributions.ArrayDimensions) SetUtil.removeManyAndRetOne(attrStack,2,1);
                    if (assign instanceof Attributions.Assign){
                        if (arrayDimensions.getNdims().isEmpty()){
                            Quaternion code = new Quaternion(((Attributions.Assign) assign).getType(),String.valueOf(1),"/",s_word.getValue());
                            QuaternionList.add(code);
                            attrStack.addLast(new Attributions.Assigns(new ArrayList<>(List.of(code))));
                        }
                        // 数组变量
                        else{
                            Quaternion code = new Quaternion(((Attributions.Assign) assign).getType(),String.valueOf(1),ListUtil.listToString(arrayDimensions.getNdims()),s_word.getValue());
                            QuaternionList.add(code);
                            attrStack.addLast(new Attributions.Assigns(new ArrayList<>(List.of(code))));
                        }
                    }
                }
                else if (ruleRightSize == 4){
                    Word delWord = symbolStack.removeLast();
                    Word varWord = (Word) SetUtil.removeManyAndRetOne(symbolStack,3,3);
//                    System.out.println(varWord);
//                    System.out.println(attrStack);
                    Attributions.DelValue delValue = (Attributions.DelValue) SetUtil.removeManyAndRetOne(attrStack,2,1);
//                    System.out.println(attrStack);
//                    System.out.println(delValue);
                    Attributions.ArrayDimensions arrayDimensions = (Attributions.ArrayDimensions) SetUtil.removeManyAndRetOne(attrStack,2,1);
                    // fill code
                    // 普通变量赋值
                    ArrayList<Quaternion> codes = new ArrayList<>(delValue.getCodes());
                    if (arrayDimensions.getNdims().isEmpty()){
                        if (delValue.getResList()!=null && !delValue.getResList().isEmpty()){
                            //ternary 三元式回填
                            backPatch(delValue.getResList(),varWord.getValue());
                            Attributions.Assigns assigns = new Attributions.Assigns(codes);
                            attrStack.add(assigns);
                        }else {
                            //要改区分一下是否是循环内出现过的变量
                            Object loopBegin = symbolTable.lookUpVar(varWord.getValue()).get(SymbolTable.Constant.ENTER_FOR);
                            Object loopEnd =  symbolTable.lookUpVar(varWord.getValue()).get(SymbolTable.Constant.EXIT_FOR);
                            if ((loopEnd != null || loopBegin != null)&& judgeLoop(varWord.getLine(),(int)loopBegin,(int)loopEnd)){
                                //循环内
                                Quaternion code = new Quaternion(Quaternion.ASSIGN, symbolTable.valueOrNameByKey(delValue.getPlace(),delValue.getPlaceType()),
                                        "/", varWord.getValue());
                                codes.add(code);
                                QuaternionList.add(code);
                                attrStack.addLast(new Attributions.Assigns(codes));
                            }else {
                                Integer value = null;
                                if (delValue.getPlaceType() == 0){
                                    value = Integer.valueOf(symbolTable.getConstValueByKey(delValue.getPlace()));
                                }
                                else{
                                    value = idToValue.get(symbolTable.getVarNameByKey(delValue.getPlace()));
                                }

                                //循环外
                                Quaternion code = new Quaternion(Quaternion.ASSIGN,
                                        String.valueOf(value),
                                        "/", varWord.getValue());
                                idToValue.put(varWord.getValue(),value);
                                codes.add(code);
                                QuaternionList.add(code);
                                attrStack.addLast(new Attributions.Assigns(codes));
                            }
                        }
                    }
                    else{
                        Quaternion code = new Quaternion(Quaternion.ARR_ASSIGN,
                                symbolTable.valueOrNameByKey(delValue.getPlace(),delValue.getPlaceType()),
                                ListUtil.listToString(arrayDimensions.getNdims()),varWord.getValue());
                        codes.add(code);
                        QuaternionList.add(code);
                        attrStack.addLast(new Attributions.Assigns(codes));
                    }
                }
                else if (ruleRightSize == 8){
                    // Assigns -> identifier += identifier . identifier [ identifier ]
                    // sum += li.score[i]
                
                    symbolStack.removeLast(); // ]
                    Word indexWord = (Word) symbolStack.removeLast(); // i
                    symbolStack.removeLast(); // [
                    Word memberWord = (Word) symbolStack.removeLast(); // score
                    symbolStack.removeLast(); // .
                    Word structWord = (Word) symbolStack.removeLast(); // li
                    symbolStack.removeLast(); // +=
                    Word targetWord = (Word) symbolStack.removeLast(); // sum
                
                    LinkedList<Object> attributions = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
                
                    // 构造数组名：li.score
                    String arrName = structWord.getValue() + "." + memberWord.getValue();
                
                    // 1. t1 := li.score[i]
                    String tempVarName = symbolTable.getTempVarName();
                    Quaternion getArrVal = new Quaternion(Quaternion.ASSIGN_ARR, arrName, indexWord.getValue(), tempVarName);
                    QuaternionList.add(getArrVal);
                
                    // 2. t2 := sum + t1
                    String tempVarName2 = symbolTable.getTempVarName();
                    Quaternion add = new Quaternion("+", targetWord.getValue(), tempVarName, tempVarName2);
                    QuaternionList.add(add);
                
                    // 3. sum := t2
                    Quaternion assign = new Quaternion(Quaternion.ASSIGN, tempVarName2, "/", targetWord.getValue());
                    QuaternionList.add(assign);
                
                    List<Quaternion> codes = new ArrayList<>();
                    codes.add(getArrVal);
                    codes.add(add);
                    codes.add(assign);
                
                    attrStack.addLast(new Attributions.Assigns(codes));
                }
                break;
            }
        }
    }

    private static boolean judgeLoop(int line, int loopBegin, int loopEnd) {
        return line<=loopEnd && line>=loopBegin;
    }

    private static void parseDelValue(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        String firstSymbol = rule.getRight().get(0);
        switch (firstSymbol){
            case "-":{
                SetUtil.removeManyAndRetOne(symbolStack,2,2);
                Object curAttr = SetUtil.removeManyAndRetOne(attrStack,2,1);
                if (Objects.isNull(curAttr)){
                    throw new NullPointerException("curAttr is null");
                }
                else {
                     if (curAttr instanceof Attributions.DelValue){
                         Attributions.DelValue var1 = (Attributions.DelValue) curAttr;
                         int place = symbolTable.getTempVarIndex();
                         String tempVarName = symbolTable.getTempVarName();
                         Map<String,Object> tempMap = new HashMap<>();
                         tempMap.put(SymbolTable.Constant.VAR_NAME,tempVarName);
                         tempMap.put(SymbolTable.Constant.PLACE,place);
                         if (var1.getPlaceType() == 1){
                             tempMap.put(SymbolTable.Constant.VAR_TYPE, symbolTable.getVarType(var1.getPlace()).replace("[]",""));
                         }
                         else if (var1.getPlaceType() == 0){
                             tempMap.put(SymbolTable.Constant.VAR_TYPE,symbolTable.getConstSymbol().get(var1.getPlace()).get(SymbolTable.Constant.VAR_TYPE).toString().replace("<","").replace(">",""));
                         }
                         symbolTable.addVar(place,tempMap);

                         // 生成code
                         ArrayList<Quaternion> codes = new ArrayList<>(var1.getCodes());
                         String op = "-";
                         String arg1 = symbolTable.valueOrNameByKey(var1.getPlace(),var1.getPlaceType());
                         String arg2 = "/";
                         String res = symbolTable.getVarNameByKey(place);
//                         Quaternion quaternion = new Quaternion(op, arg1, arg2, res);
//                         codes.add(quaternion);
//                         QuaternionList.add(quaternion);
                         attrStack.addLast(new Attributions.DelValue(place,1,codes));
                         idToValue.put(res,Integer.parseInt(op+arg1));
                     }
                }
                break;
            }
            case SymbolNameChunk.CONST_VALUE:{
                symbolStack.removeLast();
                Attributions attr = attrStack.removeLast();

                if (attr instanceof Attributions.ConstValue){
                    Attributions.ConstValue temp = (Attributions.ConstValue) attr;
                    Attributions data = new Attributions.DelValue(temp.getPlace(),0,new ArrayList<>());
                    attrStack.addLast(data);
                }
                else{
                    throw new RuntimeException("object's type is not suitable");
                }
                break;
            }
            case "identifier":{
                symbolStack.removeLast();
                Word word = symbolStack.removeLast();
                Attributions.ArrayDimensions attributions = (Attributions.ArrayDimensions) attrStack.removeLast();
                attrStack.removeLast();
                // 普通变量
                if (attributions.getNdims().isEmpty()){
                    Map<String, Object> var = symbolTable.lookUpVar(word.getValue());
                    if (Objects.isNull(var)){
                        throw new RuntimeException();
                    }else{
                        Object place = var.get(SymbolTable.Constant.PLACE);
                        Attributions.DelValue rr = new Attributions.DelValue((int)place,1,new ArrayList<>());
                        attrStack.addLast(rr);
                    }
                    break;
                }
                // 数组
                else{
                    List<Integer> ndims = attributions.getNdims();
                    int tempVarIndex = symbolTable.getTempVarIndex();
                    String tempVarName = symbolTable.getTempVarName();
                    Map<String,Object> temp = new HashMap<>();
                    temp.put(SymbolTable.Constant.PLACE,tempVarIndex);
                    temp.put(SymbolTable.Constant.VAR_NAME,tempVarName);
                    temp.put(SymbolTable.Constant.VAR_TYPE,symbolTable.lookUpVar(word.getValue()).get(SymbolTable.Constant.VAR_TYPE).toString().replace("[]",""));
                    // 临时变量添加到符号表
                    symbolTable.addVar(tempVarIndex,temp);
                    // code
                    Quaternion code = new Quaternion(Quaternion.ASSIGN_ARR,word.getValue(),ListUtil.listToString(ndims),tempVarName);
                    QuaternionList.add(code);
                    Attributions.DelValue value = new Attributions.DelValue(tempVarIndex, 1, new ArrayList<>(List.of(code)));
                    attrStack.addLast(value);
                }
                break;
            }
            case "(":{
                SetUtil.removeManyAndRetOne(symbolStack,3,2);
                Object attr = SetUtil.removeManyAndRetOne(attrStack, 3, 2);
                if (attr instanceof Attributions.DelValue){
                    Attributions.DelValue temp = (Attributions.DelValue)attr;
                    ArrayList<Quaternion> codes = new ArrayList<>(temp.getCodes());
                    attrStack.addLast(new Attributions.DelValue(temp.getPlace(),temp.getPlaceType(), codes));
                }else{
                    throw new RuntimeException("attr'type is not suitable");
                }
                break;
            }
            case SymbolNameChunk.DEL_VALUE:{
                SetUtil.removeManyAndRetOne(symbolStack,3,-1);
                Attributions.DelValue del2 = (Attributions.DelValue) attrStack.removeLast();
                Attributions.Operation op = (Attributions.Operation) attrStack.removeLast();
                Attributions.DelValue del1 = (Attributions.DelValue) attrStack.removeLast();
                int place = symbolTable.getTempVarIndex();
                String tempVarName = symbolTable.getTempVarName();
                Map<String,Object> tempMap = new HashMap<>();
                tempMap.put(SymbolTable.Constant.PLACE,place);
                tempMap.put(SymbolTable.Constant.VAR_NAME,tempVarName);
                tempMap.put(SymbolTable.Constant.VAR_TYPE,"int"); // 先默认是int
                symbolTable.addVar(place,tempMap);
                // de
                val isLoopBegin = symbolTable.lookUpVar(symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType())).get(SymbolTable.Constant.ENTER_FOR);
                val isloopEnd = symbolTable.lookUpVar(symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType())).get(SymbolTable.Constant.EXIT_FOR);
                if (isLoopBegin!=null && isloopEnd!=null) {
                    //是否是一个循环内赋值的变量
                    int loopBegin = (int) isLoopBegin;
                    int loopEnd = (int) isloopEnd;
                    if (judgeLoop(op,loopBegin,loopEnd)){
                        //该变量是否出现在循环内
                        // code
                        Quaternion quaternion = new Quaternion(op.getType(),symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType()),
                                symbolTable.valueOrNameByKey(del2.getPlace(),del2.getPlaceType()),symbolTable.getVarNameByKey(place));
                        ArrayList<Quaternion> codes = new ArrayList<>();
                        codes.addAll(del1.getCodes());
                        codes.addAll(del2.getCodes());
                        codes.add(quaternion);
                        QuaternionList.add(quaternion);
                        Attributions.DelValue delValue = new Attributions.DelValue(place,1,codes);
                        attrStack.addLast(delValue);
                    }
                    else {
                        //循环外
                        String operation = op.getType();
                        int del1type = del1.getPlaceType();
                        int del2type = del2.getPlaceType();
                        int delValue1 = 0;
                        int delValue2 = 0;
                        // 0 const|| 1 var
                        if (del1type == 0 && del2type == 0){
                            delValue1 = Integer.parseInt(symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType()));
                            delValue2 = Integer.parseInt(symbolTable.valueOrNameByKey(del2.getPlace(),del2.getPlaceType()));
                        }else if (del1type == 1 && del2type == 0){
                            delValue1 = idToValue.get(symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType()));
                            delValue2 = Integer.parseInt(symbolTable.valueOrNameByKey(del2.getPlace(),del2.getPlaceType()));
                        }else if (del1type == 0 && del2type == 1){
                            delValue1 = Integer.parseInt(symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType()));
                            delValue2 = idToValue.get(symbolTable.valueOrNameByKey(del2.getPlace(),del2.getPlaceType()));
                        }else if (del1type == 1 && del2type == 1){
                            delValue1 = idToValue.get(symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType()));
                            delValue2 = idToValue.get(symbolTable.valueOrNameByKey(del2.getPlace(),del2.getPlaceType()));
                        }
                        int tempValue = 0;
                        switch (operation){
                            case "+":{
                                tempValue = delValue1 + delValue2;
                            }break;
                            case "-":{
                                tempValue = delValue1 - delValue2;
                            }break;
                            case "*":{
                                tempValue = delValue1 * delValue2;
                            }break;
                            case "/":{
                                tempValue = delValue1 / delValue2;
                            }break;
                        }
                        idToValue.put(tempVarName,tempValue);
                        ArrayList<Quaternion> codes = new ArrayList<>();
                        codes.addAll(del1.getCodes());
                        codes.addAll(del2.getCodes());
                        Attributions.DelValue delValue = new Attributions.DelValue(place,1,codes);
                        attrStack.addLast(delValue);
                    }
                }
               else {
                    //循环外
                    String operation = op.getType();
                    int del1type = del1.getPlaceType();
                    int del2type = del2.getPlaceType();
                    int delValue1 = 0;
                    int delValue2 = 0;
                    // 0 const|| 1 var
                    if (del1type == 0 && del2type == 0){
                        delValue1 = Integer.parseInt(symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType()));
                        delValue2 = Integer.parseInt(symbolTable.valueOrNameByKey(del2.getPlace(),del2.getPlaceType()));
                    }else if (del1type == 1 && del2type == 0){
                        delValue1 = idToValue.get(symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType()));
                        delValue2 = Integer.parseInt(symbolTable.valueOrNameByKey(del2.getPlace(),del2.getPlaceType()));
                    }else if (del1type == 0 && del2type == 1){
                        delValue1 = Integer.parseInt(symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType()));
                        delValue2 = idToValue.get(symbolTable.valueOrNameByKey(del2.getPlace(),del2.getPlaceType()));
                    }else if (del1type == 1 && del2type == 1){
                        delValue1 = idToValue.get(symbolTable.valueOrNameByKey(del1.getPlace(),del1.getPlaceType()));
                        delValue2 = idToValue.get(symbolTable.valueOrNameByKey(del2.getPlace(),del2.getPlaceType()));
                    }
                    int tempValue = 0;
                    switch (operation){
                        case "+":{
                            tempValue = delValue1 + delValue2;
                        }break;
                        case "-":{
                            tempValue = delValue1 - delValue2;
                        }break;
                        case "*":{
                            tempValue = delValue1 * delValue2;
                        }break;
                        case "/":{
                            tempValue = delValue1 / delValue2;
                        }break;
                    }
                    idToValue.put(tempVarName,tempValue);
                    ArrayList<Quaternion> codes = new ArrayList<>();
                    codes.addAll(del1.getCodes());
                    codes.addAll(del2.getCodes());
                    Attributions.DelValue delValue = new Attributions.DelValue(place,1,codes);
                    attrStack.addLast(delValue);
               }
            }break;
            case "Ternary":{
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                val ternary = (Attributions.Ternary) SetUtil.removeManyAndRetOne(attrStack, ruleRightSize, 1);
                val codes = new LinkedList<Quaternion>();
                codes.addAll(ternary.getCodes());
                if (ternary.isOptimize()){
                    int place = symbolTable.incrementConstIndex();
                    String constName = symbolTable.getConstName();
                    Map<String,Object> data = new HashMap<>();
                    data.put(SymbolTable.Constant.PLACE,place);
                    data.put(SymbolTable.Constant.VAR_NAME,constName);
                    data.put(SymbolTable.Constant.VAR_TYPE,"<int>");
                    data.put(SymbolTable.Constant.CONST_VALUE,ternary.getValue());
                    symbolTable.addConst(place,data);
                    Attributions.DelValue delValue = new Attributions.DelValue(place,0,codes);
                    attrStack.addLast(delValue);
                }
                else{
                    Attributions.DelValue delValue =new Attributions.DelValue(-1,-1,codes,ternary.getResList());
                    attrStack.add(delValue);
                }
            }break;
            case "{":
            {
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                //System.out.println(attrStack);
                if(isstructarrayassign)
                {
                    int place = symbolTable.getTempVarIndex();
                    //System.out.println(attrStack);
                    Attributions.Element element= (Attributions.Element) SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,2);
                    //System.out.println(attrStack);
                    //System.out.println(element);
                    List<Quaternion> codes=new ArrayList<>();
                    while (!element.getCodes().isEmpty())
                    {
                        Quaternion tmp=element.getCodes().pop();
                        QuaternionList.add(tmp);
                        codes.add(tmp);
                    }
                    if(structarraydimptr<structarraydim)
                    {
                        structarraydimptr++;
                    }
                    //System.out.println(structarraydimptr);
                    if(structarraydimptr.equals(structarraydim))
                    {
                        isstructarrayassign=false;
                    }
                    attrStack.add(new Attributions.DelValue(place,0,codes));

                }
                else
                {
                    int place = symbolTable.getTempVarIndex();
                    Attributions.Element element= (Attributions.Element) SetUtil.removeManyAndRetOne(attrStack,ruleRightSize,2);
                    List<Quaternion> codes=new ArrayList<>();
                    while (!element.getCodes().isEmpty())
                    {
                        Quaternion tmp=element.getCodes().pop();
                        //QuaternionList.add(tmp);
                        codes.add(tmp);
                    }
                    attrStack.add(new Attributions.DelValue(place,0,codes));
                }

            }break;
            default:{

            }
        }
    }


    private static boolean judgeLoop(Attributions.Operation op, int loopBegin, int loopEnd) {
        return op.getLine()>=loopBegin && op.getLine()<=loopEnd;
    }


    private static void parseOperation(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        Word word = symbolStack.removeLast();// 从符号栈中移除最后一个元素，并将其赋值给变量 word
        attrStack.removeLast();// 从属性栈中移除最后一个元素
        Attributions attr = new Attributions.Operation(word.getType(), word.getLine()); // 创建一个新的 Attributions.Operation 对象，用于存储操作符的属性// 这里传入操作符的类型（word.getType()）和行号（word.getLine()）
        attrStack.addLast(attr);
    }

    private static void parseConstValue(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        Word word = symbolStack.removeLast(); // 从符号栈中移除最后一个元素，并将其赋值给变量 word
        attrStack.removeLast();// 从属性栈中移除最后一个元素
        String type = word.getType();// 获取移除的符号的类型
        int place = symbolTable.incrementConstIndex();// 增加符号表中的常量索引，并获取新的位置
        Map<String,Object> data = new HashMap<>();// 创建一个数据映射，存储常量的信息
        data.put(SymbolTable.Constant.VAR_TYPE,type);// 常量的类型
        data.put(SymbolTable.Constant.CONST_VALUE,word.getValue());// 常量的值
        data.put(SymbolTable.Constant.VAR_NAME,symbolTable.getConstName());// 常量的名称
        Attributions attr = new Attributions.ConstValue(place);// 创建一个新的 Attributions 对象，用于存储常量的属性

        // 填充符号栈
        symbolTable.addConst(place,data);
        attrStack.addLast(attr);
    }
}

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
public class SemanticUtil {
    private static Properties properties = IOUtil.readPropertyFile("kv.properties");//非终结符映射表
    private static SymbolTable symbolTable = new SymbolTable();

    public static List<Quaternion> temp; 
    private static String curDelType = null;//当前声明类型
    private static Integer nextQuad = 0; // 记录下一条四元式标号
    private static LinkedList<Quaternion> QuaternionList = new LinkedList<>();//四元式列表
    private static ArrayList<Word> structlist=new ArrayList<>();//结构体列表
    private static String structname = null;//结构体名

    private static final Map<String, List<Word>> structTypes = new HashMap<>();

    public static void reset() {
        symbolTable = new SymbolTable();
        temp = Collections.emptyList();
        nextQuad = 0;
        curDelType = structname = null;
        isstuect = false;
        QuaternionList.clear();
        structTypes.clear();
        structlist.clear();
        structidToValue.clear();
    }

    public static void setIsstuect(boolean isstuect) {
        SemanticUtil.isstuect = isstuect;
    }

    public static HashMap<String, Word> getStructidToValue() {
        return structidToValue;
    }
    public static LinkedList<Quaternion> getQuaternionList() {
        return QuaternionList;
    }

    private static HashMap<String,Word> structidToValue = new HashMap<>();

    public static boolean isstuect = false;//是否处于结构体声明阶段

    public static ArrayList<Word> getStructlist() {
        return structlist;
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
            patch(Bool_express.getTureList(), M1.getQuad());
            patch(Bool_express.getFalseList(), M2.getQuad());
            patch(N.getNextList(), nextQuad);
            var codes = new ArrayList<>(Bool_express.getCodes());
            codes.addAll(ID1.getCodes());
            codes.addAll(N.getCodes());
            codes.addAll(ID2.getCodes());
            var sites = new ArrayList<>(ID1.getResList());
            sites.addAll(ID2.getResList());
            attrStack.add(new Attributions.Ternary(sites, codes, false, null));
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
        SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, -1);
        var attrs = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
        List<Quaternion> codes = new ArrayList<>();
        switch (rule.getRight().get(0)) {
            case "if": {
                var test = (Attributions.BoolExpress) attrs.get(2);
                var thenPart = (Attributions.Sentence) attrs.get(5);
                boolean hasElse = ruleRightSize == 10;
                patch(test.getTureList(), ((Attributions.M) attrs.get(4)).getQuad());
                patch(test.getFalseList(), hasElse ? ((Attributions.M) attrs.get(8)).getQuad() : nextQuad);
                codes.addAll(test.getCodes());
                codes.addAll(thenPart.getCodes());
                if (hasElse) {
                    var skip = (Attributions.N) attrs.get(6);
                    patch(skip.getNextList(), nextQuad);
                    codes.addAll(skip.getCodes());
                    codes.addAll(((Attributions.Sentence) attrs.get(9)).getCodes());
                }
                break;
            }
            case "while": {
                var test = (Attributions.BoolExpress) attrs.get(3);
                var repeat = (Attributions.N) attrs.get(7);
                patch(test.getTureList(), ((Attributions.M) attrs.get(5)).getQuad());
                patch(test.getFalseList(), nextQuad);
                patch(repeat.getNextList(), ((Attributions.M) attrs.get(2)).getQuad());
                codes.addAll(test.getCodes());
                codes.addAll(((Attributions.Sentence) attrs.get(6)).getCodes());
                codes.addAll(repeat.getCodes());
                break;
            }
            case "do": {
                var skip = (Attributions.N) attrs.get(3);
                var test = (Attributions.BoolExpress) attrs.get(7);
                patch(skip.getNextList(), ((Attributions.M) attrs.get(6)).getQuad());
                patch(test.getTureList(), ((Attributions.M) attrs.get(1)).getQuad());
                patch(test.getFalseList(), nextQuad);
                codes.addAll(((Attributions.Sentence) attrs.get(2)).getCodes());
                codes.addAll(skip.getCodes());
                codes.addAll(test.getCodes());
                break;
            }
            case "for": {
                var test = (Attributions.BoolExpress) attrs.get(4);
                var afterUpdate = (Attributions.N) attrs.get(8);
                var afterBody = (Attributions.N) attrs.get(12);
                patch(test.getTureList(), ((Attributions.M) attrs.get(10)).getQuad());
                patch(test.getFalseList(), nextQuad);
                patch(afterUpdate.getNextList(), ((Attributions.M) attrs.get(3)).getQuad());
                patch(afterBody.getNextList(), ((Attributions.M) attrs.get(6)).getQuad());
                codes.addAll(((Attributions.Declaration) attrs.get(2)).getCodes());
                codes.addAll(test.getCodes());
                codes.addAll(((Attributions.Assigns) attrs.get(7)).getCodes());
                codes.addAll(afterUpdate.getCodes());
                codes.addAll(((Attributions.Sentence) attrs.get(11)).getCodes());
                codes.addAll(afterBody.getCodes());
                break;
            }
            default: throw new IllegalArgumentException("未知控制语句 " + rule);
        }
        attrStack.add(new Attributions.Control(codes, Collections.emptyList()));
    }

    private static void patch(List<Integer> sites, int destination) {
        for (int site : sites) QuaternionList.get(site).setArg1(Integer.toString(destination));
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
                Quaternion exit = new Quaternion("return", "/", "/", "/");
                QuaternionList.add(exit);
                attrStack.addLast(new Attributions.Sentence(List.of(exit)));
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

    private static void emitText(List<Quaternion> codes, String text) {
        if (text.isEmpty()) return;
        Quaternion output = new Quaternion("writeLiteral", text, "/", "/");
        codes.add(output);
        QuaternionList.add(output);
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
                String format = word.getValue();
                int from = 0;
                for (int i = 0; i < places.size(); i++) {
                    int marker = format.indexOf('%', from);
                    if (marker < 0 || marker + 1 >= format.length()) throw new IllegalArgumentException("printf 缺少格式占位符");
                    emitText(codes, format.substring(from, marker));
                    String operand = symbolTable.valueOrNameByKey(places.get(i), types.get(i));
                    char specifier = format.charAt(marker + 1);
                    Quaternion output;
                    switch (specifier) {
                        case 'd': output = new Quaternion(Quaternion.PRINTF, operand, "/", "/"); break;
                        case 'c': output = new Quaternion("writeChar", operand, "/", "/"); break;
                        case 's':
                            if (types.get(i) != 0) throw new IllegalArgumentException("%s 仅支持字符串常量");
                            emitText(codes, operand);
                            from = marker + 2;
                            continue;
                        default: throw new IllegalArgumentException("未知 printf 格式 %" + specifier);
                    }
                    codes.add(output);
                    QuaternionList.add(output);
                    from = marker + 2;
                }
                String suffix = format.substring(from);
                if (suffix.contains("%")) throw new IllegalArgumentException("printf 缺少参数");
                emitText(codes, suffix);
                // fill codes
                Attributions.Printf printf = new Attributions.Printf(codes);
                attrStack.addLast(printf);
                break;
            }
            case 5 : {//Printf -> printf ( <string> ) ;
                Word word = (Word) SetUtil.removeManyAndRetOne(symbolStack,5,3);
                SetUtil.removeManyAndRetOne(attrStack,5,-1);
                // fill
                List<Quaternion> codes = new ArrayList<>();
                emitText(codes, word.getValue());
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
                    val quaternion = new Quaternion(Quaternion.ASSIGN,word.getValue(),"/","/");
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
            /*ArrayDimensions -> ArrayDimensions [ <int> ]
ArrayDimensions -> [ <int> ]
ArrayDimensions -> $ */
            case 1 : {
                attrStack.addLast(new Attributions.ArrayDimensions());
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

    private static String boolOperand(Attributions.BoolExpress value) {
        return value.getName() != null ? value.getName()
                : symbolTable.valueOrNameByKey(value.getPlace(), value.getType());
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
        var right = rule.getRight();
        var words = SetUtil.removeManyAndRetMany(symbolStack, ruleRightSize, 1, ruleRightSize);
        var attrs = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
        switch (right.get(0)) {
            case "Sum": {
                var value = (Attributions.DelValue) attrs.getFirst();
                attrStack.add(new Attributions.BoolExpress(value.getCodes(), List.of(), List.of(),
                        value.getPlace(), value.getPlaceType()));
                return;
            }
            case "(": attrStack.add((Attributions) attrs.get(1)); return;
            case "!": {
                var value = (Attributions.BoolExpress) attrs.getLast();
                attrStack.add(new Attributions.BoolExpress(value.getCodes(), value.getFalseList(), value.getTureList()));
                return;
            }
            case "BoolAtom": {
                var lhs = (Attributions.BoolExpress) attrs.getFirst();
                boolean compare = ruleRightSize == 3;
                String op = compare ? ((Attributions.OperationCompare) attrs.get(1)).getType() : "!=";
                String rhs = compare ? boolOperand((Attributions.BoolExpress) attrs.getLast()) : "0";
                int start = QuaternionList.size();
                List<Quaternion> code = new ArrayList<>(lhs.getCodes());
                if (compare) code.addAll(((Attributions.BoolExpress) attrs.getLast()).getCodes());
                var jumps = List.of(new Quaternion("j" + op, "/", boolOperand(lhs), rhs),
                        new Quaternion(Quaternion.JUMP, "/", "/", "/"));
                QuaternionList.addAll(jumps);
                code.addAll(jumps);
                attrStack.add(new Attributions.BoolExpress(code, List.of(start), List.of(start + 1)));
                return;
            }
            default: {
                var lhs = (Attributions.BoolExpress) attrs.getFirst();
                if (ruleRightSize == 1) {
                    attrStack.add(lhs);
                    return;
                }
                var rhs = (Attributions.BoolExpress) attrs.getLast();
                var marker = (Attributions.M) attrs.get(2);
                boolean and = right.get(1).equals("&&");
                patch(and ? lhs.getTureList() : lhs.getFalseList(), marker.getQuad());
                List<Integer> yes = new ArrayList<>(rhs.getTureList());
                List<Integer> no = new ArrayList<>(rhs.getFalseList());
                if (and) no.addAll(lhs.getFalseList());
                else yes.addAll(lhs.getTureList());
                var codes = new ArrayList<>(lhs.getCodes());
                codes.addAll(rhs.getCodes());
                attrStack.add(new Attributions.BoolExpress(codes, yes, no));
            }
        }
    }
    private static void parsestructdel(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        if(ruleRightSize==1)
        //Structdeclarations -> $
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
                    structTypes.put(structname, new ArrayList<>(structlist));
                    structlist.clear();
                    break;
                }
            }
            attrStack.addLast(new Attributions.Structdeclarations(new ArrayList<>()));
        } else if (ruleRightSize==2)//Structdeclarations -> Declaration Structdeclarations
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
        Word instance = (Word) SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, 4);
        String type = symbolStack.getLast().getValue();
        List<Word> fields = structTypes.get(type);
        if (fields == null || fields.isEmpty()) throw new IllegalArgumentException("未知结构体 " + type);
        var attrs = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
        var dimensions = ((Attributions.ArrayDimensions) attrs.get(1)).getNdims();
        var initializer = (Attributions.DelValue) attrs.get(3);
        if (!(initializer instanceof Aggregate) || dimensions.size() > 1) {
            throw new IllegalArgumentException("结构体需要花括号初始化，结构体数组支持一维");
        }
        List<Attributions.DelValue> values = ((Aggregate) initializer).values;
        int count = dimensions.isEmpty() ? 1 : dimensions.get(0);
        if (values.size() != Math.multiplyExact(count, fields.size())) {
            throw new IllegalArgumentException("结构体初始化项数量与声明不符 " + instance.getValue());
        }
        List<Quaternion> codes = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            Word field = fields.get(i % fields.size());
            String owner = instance.getValue() + (dimensions.isEmpty() ? "" : "[" + i / fields.size() + "]");
            String key = owner + "." + field.getValue();
            var value = values.get(i);
            String operand = symbolTable.valueOrNameByKey(value.getPlace(), value.getPlaceType());
            structidToValue.put(key, new Word(operand, field.getType(), instance.getLine()));
            codes.addAll(value.getCodes());
            Quaternion assign = new Quaternion(Quaternion.ASSIGN, operand, "/", key);
            QuaternionList.add(assign);
            codes.add(assign);
        }
        attrStack.add(new Attributions.Structdeclaration(dimensions, codes));
    }

    private static class Aggregate extends Attributions.DelValue {
        final List<Attributions.DelValue> values;

        Aggregate(List<Attributions.DelValue> values) {
            super(-1, -1, Collections.emptyList());
            this.values = values;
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
        SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, -1);
        var attrs = SetUtil.removeManyAndRetMany(attrStack, ruleRightSize, 1, ruleRightSize);
        var first = (Attributions.DelValue) attrs.getFirst();
        List<Attributions.DelValue> values = new ArrayList<>();
        if (first instanceof Aggregate) values.addAll(((Aggregate) first).values);
        else values.add(first);
        if (ruleRightSize == 3) values.addAll(((Attributions.Element) attrs.getLast()).getDelValues());
        attrStack.add(new Attributions.Element(new Stack<>(), values));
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
                else{
                    var.put(SymbolTable.Constant.VAR_TYPE,curDelType + "[]");
                    var.put(SymbolTable.Constant.NDIM, dimensions.getNdims().size());
                    var.put(SymbolTable.Constant.NDIM_SIZE,dimensions.getNdims());
                    if(isstuect){
                        // 只支持一维数组
                        int arrLen = dimensions.getNdims().get(0);
                        for (int i = 0; i < arrLen; i++) {
                            Word tmp = new Word(word.getValue() + "[" + i + "]", curDelType, Integer.MIN_VALUE);
                            structlist.add(tmp);
                        }
                    }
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
        //Next_small -> , Next
        //Next_small -> $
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
                            String rhs = symbolTable.valueOrNameByKey(delValue.getPlace(), delValue.getPlaceType());
                            Quaternion code = new Quaternion(Quaternion.ASSIGN, rhs, "/", varWord.getValue());
                            codes.add(code);
                            QuaternionList.add(code);
                            attrStack.addLast(new Attributions.Assigns(codes));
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
                    int tempPlace = symbolTable.getTempVarIndex();
                    Map<String,Object> tempMap = new HashMap<>();
                    tempMap.put(SymbolTable.Constant.PLACE,tempPlace);
                    tempMap.put(SymbolTable.Constant.VAR_NAME,tempVarName);
                    // 动态获取数组元素的类型
                    String arrayElementType = "int"; // 默认类型
                    // 从结构体成员表中查找类型信息
                    for (Map.Entry<String, Word> entry : structidToValue.entrySet()) {
                        if (entry.getKey().startsWith(arrName + "[")) {
                            arrayElementType = entry.getValue().getType();
                            break;
                        }
                    }
                    tempMap.put(SymbolTable.Constant.VAR_TYPE, arrayElementType);
                    
                    //tempMap.put(SymbolTable.Constant.VAR_TYPE,"float"); // li.score[i] 是 float 类型
                    symbolTable.addVar(tempPlace,tempMap);
                    Quaternion getArrVal = new Quaternion(Quaternion.ASSIGN_ARR, arrName, indexWord.getValue(), tempVarName);
                    QuaternionList.add(getArrVal);
                
                    // 2. t2 := sum + t1
                    String tempVarName2 = symbolTable.getTempVarName();
                    int tempPlace2 = symbolTable.getTempVarIndex();
                    Map<String,Object> tempMap2 = new HashMap<>();
                    tempMap2.put(SymbolTable.Constant.PLACE,tempPlace2);
                    tempMap2.put(SymbolTable.Constant.VAR_NAME,tempVarName2);
                    
                    // 获取操作数类型并确定结果类型
                    String targetType = (String) symbolTable.lookUpVar(targetWord.getValue()).get(SymbolTable.Constant.VAR_TYPE);
                    String tempType = (String) symbolTable.lookUpVar(tempVarName).get(SymbolTable.Constant.VAR_TYPE);
                    
                    // 通用类型转换逻辑
                    String resultType = getResultType(targetType, tempType, "+");
                    
                    tempMap2.put(SymbolTable.Constant.VAR_TYPE, resultType);
                    symbolTable.addVar(tempPlace2,tempMap2);
                    Quaternion add = new Quaternion("+", targetWord.getValue(), tempVarName, tempVarName2);
                    QuaternionList.add(add);
                
                    // 3. sum := t2
                    Quaternion assign = new Quaternion(Quaternion.ASSIGN, tempVarName2, "/", targetWord.getValue());
                    QuaternionList.add(assign);
                    
                    // 更新目标变量的类型为结果类型
                    Map<String, Object> targetVarInfo = symbolTable.lookUpVar(targetWord.getValue());
                    if (targetVarInfo != null) {
                        targetVarInfo.put(SymbolTable.Constant.VAR_TYPE, resultType);
                    }
                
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


    private static void parseDelValue(Rule rule, LinkedList<Word> symbolStack, LinkedList<Attributions> attrStack, int ruleRightSize) {
        String firstSymbol = rule.getRight().get(0);
        if (ruleRightSize == 1 && Set.of("Sum", "Product", "Unary", "Primary").contains(firstSymbol)) {
            symbolStack.removeLast();
            return; // 左部继承子表达式属性
        }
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
                         String tempVarName = symbolTable.getTempVarName();
                         int place = symbolTable.getTempVarIndex();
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
                         Quaternion quaternion = new Quaternion(op, arg1, arg2, res);
                         codes.add(quaternion);
                         QuaternionList.add(quaternion);
                         attrStack.addLast(new Attributions.DelValue(place, 1, codes));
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
                if (ruleRightSize == 5) {
                    var words = SetUtil.removeManyAndRetMany(symbolStack, 5, 1, 5);
                    var attrs = SetUtil.removeManyAndRetMany(attrStack, 5, 1, 5);
                    var ownerDims = ((Attributions.ArrayDimensions) attrs.get(1)).getNdims();
                    var dims = (Attributions.ArrayDimensions) attrs.get(4);
                    if (ownerDims.size() > 1 || dims.getNdims().size() > 1) throw new IllegalArgumentException("结构体数组支持一维");
                    String owner = ((Word) words.get(0)).getValue() + (ownerDims.isEmpty() ? "" : "[" + ownerDims.get(0) + "]");
                    String key = owner + "." + ((Word) words.get(3)).getValue();
                    if (!dims.getNdims().isEmpty()) key += "[" + dims.getNdims().get(0) + "]";
                    Word field = structidToValue.get(key);
                    if (field == null) throw new IllegalArgumentException("未知结构体成员 " + key);
                    int place = symbolTable.incrementVarIndex();
                    symbolTable.addVar(place, Map.of(SymbolTable.Constant.VAR_NAME, key,
                            SymbolTable.Constant.PLACE, place, SymbolTable.Constant.VAR_TYPE, field.getType()));
                    attrStack.add(new Attributions.DelValue(place, 1, List.of()));
                    break;
                }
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
                    String tempVarName = symbolTable.getTempVarName();
                    int tempVarIndex = symbolTable.getTempVarIndex();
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
            case "Product":
            case "Sum":{
                SetUtil.removeManyAndRetOne(symbolStack,3,-1);
                Attributions.DelValue del2 = (Attributions.DelValue) attrStack.removeLast();
                Attributions.Operation op = (Attributions.Operation) attrStack.removeLast();
                Attributions.DelValue del1 = (Attributions.DelValue) attrStack.removeLast();
                String tempVarName = symbolTable.getTempVarName();
                int place = symbolTable.getTempVarIndex();
                Map<String,Object> tempMap = new HashMap<>();
                tempMap.put(SymbolTable.Constant.PLACE,place);
                tempMap.put(SymbolTable.Constant.VAR_NAME,tempVarName);
                
                // 获取操作数类型并确定结果类型
                String type1 = null, type2 = null;
                if (del1.getPlaceType() == 1) {
                    type1 = symbolTable.getVarType(del1.getPlace()).replace("[]","");
                } else if (del1.getPlaceType() == 0) {
                    type1 = symbolTable.getConstSymbol().get(del1.getPlace()).get(SymbolTable.Constant.VAR_TYPE).toString().replace("<","").replace(">","");
                }
                if (del2.getPlaceType() == 1) {
                    type2 = symbolTable.getVarType(del2.getPlace()).replace("[]","");
                } else if (del2.getPlaceType() == 0) {
                    type2 = symbolTable.getConstSymbol().get(del2.getPlace()).get(SymbolTable.Constant.VAR_TYPE).toString().replace("<","").replace(">","");
                }
                
                // 使用通用类型转换方法
                String resultType = getResultType(type1, type2, op.getType());
                tempMap.put(SymbolTable.Constant.VAR_TYPE, resultType);
                symbolTable.addVar(place,tempMap);
                String lhs = symbolTable.valueOrNameByKey(del1.getPlace(), del1.getPlaceType());
                String rhs = symbolTable.valueOrNameByKey(del2.getPlace(), del2.getPlaceType());
                Quaternion code = new Quaternion(op.getType(), lhs, rhs, tempVarName);
                List<Quaternion> codes = new ArrayList<>(del1.getCodes());
                codes.addAll(del2.getCodes());
                codes.add(code);
                QuaternionList.add(code);
                attrStack.add(new Attributions.DelValue(place, 1, codes));
            }break;
            case "Ternary":{
                SetUtil.removeManyAndRetOne(symbolStack,ruleRightSize,-1);
                val ternary = (Attributions.Ternary) SetUtil.removeManyAndRetOne(attrStack, ruleRightSize, 1);
                val codes = new LinkedList<Quaternion>();
                codes.addAll(ternary.getCodes());
                String name = symbolTable.getTempVarName();
                int place = symbolTable.getTempVarIndex();
                symbolTable.addVar(place, new HashMap<>(Map.of(SymbolTable.Constant.VAR_NAME, name,
                        SymbolTable.Constant.PLACE, place, SymbolTable.Constant.VAR_TYPE, "int")));
                backPatch(ternary.getResList(), name);
                attrStack.add(new Attributions.DelValue(place, 1, codes));
            }break;
            case "{": {
                SetUtil.removeManyAndRetOne(symbolStack, ruleRightSize, -1);
                var element = (Attributions.Element) SetUtil.removeManyAndRetOne(attrStack, ruleRightSize, 2);
                attrStack.add(new Aggregate(element.getDelValues()));
                break;
            }
            default:{

            }
        }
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
        data.put(SymbolTable.Constant.CONST_VALUE, "<char>".equals(type) ? Integer.toString(word.getValue().charAt(0)) : word.getValue());// 常量的值
        data.put(SymbolTable.Constant.VAR_NAME,symbolTable.getConstName());// 常量的名称
        Attributions attr = new Attributions.ConstValue(place);// 创建一个新的 Attributions 对象，用于存储常量的属性
        System.out.println("parseConstValue: place=" + place + ", value=" + word.getValue() + ", type=" + type);
        // 填充符号栈
        symbolTable.addConst(place,data);
        attrStack.addLast(attr);
    }
    
    /**
     * 通用类型转换方法
     * @param type1 第一个操作数的类型
     * @param type2 第二个操作数的类型
     * @param operator 操作符
     * @return 结果类型
     */
    private static String getResultType(String type1, String type2, String operator) {
        // 算术运算的类型转换规则
        if ("+".equals(operator) || "-".equals(operator) || "*".equals(operator) || "/".equals(operator)) {
            // 如果有任何一个操作数是float，结果就是float
            if ("float".equals(type1) || "float".equals(type2)) {
                return "float";
            }
            // 如果都是int，结果就是int
            if ("int".equals(type1) && "int".equals(type2)) {
                return "int";
            }
            // 其他情况默认返回int
            return "int";
        }
        
        // 比较运算的类型转换规则
        if ("<".equals(operator) || ">".equals(operator) || "<=".equals(operator) || 
            ">=".equals(operator) || "==".equals(operator) || "!=".equals(operator)) {
            // 比较运算的结果总是int（布尔值）
            return "int";
        }
        
        // 默认返回第一个操作数的类型
        return type1;
    }
}

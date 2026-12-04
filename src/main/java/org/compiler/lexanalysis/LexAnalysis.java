package org.compiler.lexanalysis;

import lombok.Data;

import org.compiler.semantic.util.SemanticUtil;
import org.compiler.semantic.entity.SymbolTable;
import org.compiler.token.LexAnalysisException;
import org.compiler.token.Word;
import org.compiler.token.WordBuilder;
import org.compiler.util.IOUtil;

import java.util.*;

/**
 * 词法分析
 */
@Data
public class LexAnalysis {
    // 36进制标识
    private boolean INT36_MODE = false;
    private int curLine = 0; // 当前分析的行号
    private List<Word> analysisResult = new ArrayList<>(); // 词法分析结果

    private HashSet<String> INT36Identify = new HashSet<>(); // 36进制标识符
    private List<LexAnalysisException> exceptions = new ArrayList<>(); // 词法分析异常类
    /**
     * 整个文本分析
     * @param source
     * @throws NullPointerException
     */
    public void analysis(List<String> source) throws NullPointerException{
        if (source == null){
            throw new NullPointerException("源程序为空");
        }
        analysisResult.clear();
        exceptions.clear();
        INT36Identify.clear();
        curLine = 0;
        INT36_MODE = false;
        SemanticUtil.reset();
        source.forEach(this::analysis);
        // 保存结果
        if (!IOUtil.writeLexAnalysisResult(this)) throw new IllegalStateException("无法写入 lexResult.txt");
    }

    /**
     * 单行分析
     * @param line
     */
    private void analysis(String line){
        curLine++; // 行号增加
        if (curLine == 1 && line.startsWith("\uFEFF")) line = line.substring(1);
        int len = line.length(); // 当前行长度
        int index = 0;
       // boolean afterInclude = false; // 标记是否在 include 语句后面
        // 开始分析
        while (index < len){
            char cur = line.charAt(index);
            // 跳过空白字符
            if (AnalysisUtil.isBlank(cur)){
                index++;
                continue;
            }

            // 是否是注释
            if (line.startsWith("//", index)) break;
            // 第一个字符符合标识符的要求
            if (AnalysisUtil.isLetter(cur) || cur == '_'){
                //真且大写
                if (INT36_MODE && (cur>='A' && cur<='Z')){
                    int endIndex = getLastIndexOf36INT(line,index+1);
                    String rl = line.substring(index,endIndex);
                    Word word = WordBuilder.buildWord(curLine,rl);
                    word.setType(Word.INT36_CONST);
                    analysisResult.add(word);
                    index = endIndex; // 索引变换
                }
                //真且小写
                else if (INT36_MODE && (cur>='a' && cur<='z')){
                    int endIndex = getLastIndexOf36INT(line,index+1);
                    String rl = line.substring(index,endIndex);
                    Word word = WordBuilder.buildWord(curLine,rl);
                    word.setType(Word.INT36_IDENTIFIER);
                    INT36Identify.add(word.getValue());
                    registerIdentifier(rl);
                    analysisResult.add(word);
                    index = endIndex; // 索引变换
                }
                else {//假 正常处理
                    int endIndex = getIndexOfEnd(line,index + 1);
                    String rl = line.substring(index,endIndex);
                    Word word = WordBuilder.buildWord(curLine,rl);
                    int newindex=endIndex;
                    if (INT36Identify.contains(rl)){
                        INT36_MODE = true;
                        word.setType(Word.INT36_IDENTIFIER);
                        analysisResult.add(word);
                    }
                    else if (AnalysisUtil.isKeyWord(rl)){
                        if (rl.equals("int36")) INT36_MODE = true;
                        if (rl.equals("char")) {
                            int next = endIndex;
                            while (next < len && AnalysisUtil.isBlank(line.charAt(next))) next++;
                            if (next < len && line.charAt(next) == '*') {
                                word.setValue("char*");
                                newindex = next + 1;
                            }
                        }
                        word.setType(Word.KEY_WORD);
                        analysisResult.add(word);
//                        System.out.println(word);
                    }else if (AnalysisUtil.isIdentifier(rl)){
                        word.setType(Word.IDENTIFIER);
                        analysisResult.add(word);
                        //System.out.println(word);
                        registerIdentifier(rl);
                    }
                    // 不合法的标识符
                    else{
                        LexAnalysisException exception = new LexAnalysisException(curLine,word,"不合法的标识符!!!");
                        exceptions.add(exception);
                    }

                    index = newindex; // 索引变换
                    //System.out.println(word+" "+index);
                }
            }
            // 第一个字符是数字
            else if (AnalysisUtil.isDigit(cur)){
                int endIndex;// 索引变换
                if (INT36_MODE){
                    endIndex = getLastIndexOf36INT(line, index + 1);
                    String rl = line.substring(index,endIndex);
                    Word word = WordBuilder.buildWord(curLine, rl);
                    word.setType(Word.INT36_CONST);
                    analysisResult.add(word);
                }
                else {
                    //标记数字字符起始位置，用于裁剪
                    endIndex = getIndexOfEnd(line, index + 1);
                    String rl = line.substring(index,endIndex);
                    // 浮点数
                    Word word = WordBuilder.buildWord(curLine, rl);
                    if (endIndex < len && line.charAt(endIndex) == '.')
                    {
                        int newendIndex=getIndexOfEnd(line,endIndex+1);
                        rl=line.substring(index,newendIndex);
                        endIndex=newendIndex;
                        word=WordBuilder.buildWord(curLine,rl);
                        //System.out.println(rl);
                    }
                    if (AnalysisUtil.isDoubleConstValue(rl)){
                        word.setType(Word.FLOAT_CONST);
                        analysisResult.add(word);
                    }
                    // 整数
                    else if (AnalysisUtil.isIntegerConstValue(rl)){
                        word.setType(Word.INT_CONST);
                        analysisResult.add(word);
                    }
                    else if (AnalysisUtil.is0XIntegerConstValue(rl)){
                        word.setType(Word.INT0x_CONST);
                        analysisResult.add(word);
                    }
                    // 异常
                    else{
                        LexAnalysisException e = new LexAnalysisException(curLine, word, "非法整数|浮点常量");
                        exceptions.add(e);
                    }
                }
                index = endIndex; // 索引变换
            }
            // 是否是界符
            else if (AnalysisUtil.isBoundSymbol(cur)){
                if (cur == ';') INT36_MODE = false;
                // 字符常量识别问题
                if (cur == '\''){
                    Word word = WordBuilder.buildWord(curLine, "");
                    if (index + 1 >= len){
                        word.setValue(line.substring(index + 1).trim());
                        exceptions.add(new LexAnalysisException(curLine,word,"不合法字符常量!!!"));
                        break;// 当前行结束匹配
                    }
                    char next = line.charAt(index + 1);
                    // '号存在
                    int isExist = line.indexOf("'", index + 1);
                    String charConstValue;
                    if (isExist == -1){
                        word.setValue(line.substring(index).trim());
                        exceptions.add(new LexAnalysisException(curLine,word,"不合法字符常量!!!"));
                        break;// 当前行结束匹配
                    }
                    //存在第二个'
                    else{
                        charConstValue = line.substring(index + 1, isExist);
                        if (charConstValue.length() == 1) {//单个字符 'a'
                            word.setValue(charConstValue);
                            word.setType(Word.CHAR_CONST);
                            analysisResult.add(word);
                        }else {
                            word.setValue(charConstValue);
                           LexAnalysisException e = new LexAnalysisException(curLine,word,"非法字符常量");
                           exceptions.add(e);
                        }
                        index = isExist + 1; // 下一个匹配单词的起点
                    }
                }
                // 字符串常量
                else if (cur == '\"'){
                    Word word = WordBuilder.buildWord(curLine, "");
                    if (index + 1 >= len){
                        word.setValue(line.substring(index + 1).trim());
                        exceptions.add(new LexAnalysisException(curLine,word,"不合法字符常量!!!"));
                        break;// 当前行结束匹配
                    }
                    // "号存在
                    int isExist = line.indexOf("\"", index + 1);
                    String charConstValue = "";
                    if (isExist == -1){
                        word.setValue(line.substring(index).trim());
                        exceptions.add(new LexAnalysisException(curLine,word,"不合法字符常量!!!"));
                        break;// 当前行结束匹配
                    }
                    //存在第二个"
                    else{
                        charConstValue = line.substring(index + 1, isExist);
                        word.setValue(charConstValue);
                        word.setType(Word.STRING_CONST);
                        analysisResult.add(word);
                        index = isExist + 1; // 下一个匹配单词的起点
                    }

                }
                // 正常界符
                else{
                    Word word = WordBuilder.buildWord(curLine, String.valueOf(cur));
                    word.setType(Word.BOUNDARY_SYMBOLS);
                    word.setValue(String.valueOf(cur));
                    analysisResult.add(word);
                    index += 1; // 下一个待识别字符
                }
            }
            // 是否是运算符
            else if (AnalysisUtil.isOperator(cur)){
                int endIndex = index + 1;
                if (endIndex < len && AnalysisUtil.getTypeOfOperator(line.substring(index, endIndex + 1)) != null) {
                    endIndex++;
                }
                String operator = line.substring(index, endIndex);
                Word word = WordBuilder.buildWord(curLine, operator);
                word.setType(AnalysisUtil.getTypeOfOperator(operator));
                analysisResult.add(word);
                index = endIndex;
            }
            // 不是合法的程序语言符号
            else{
                int endIndex = getIndexOfEnd(line,index + 1);
                String rl = line.substring(index,endIndex);
                Word word = WordBuilder.buildWord(curLine, rl);
                word.setType("非法程序语言符号");
                LexAnalysisException e = new LexAnalysisException(curLine,word,"非法程序语言符号");
                exceptions.add(e);
                index = endIndex;
            }
        }

    }

    /**
     * 标识符识别(含关键字)
     * @param line
     * @param index
     * @return
     */
    private int getIndexOfEnd(String line, int index) {
        while (index < line.length()){
            char cur = line.charAt(index);
            // 到终止状态
            if (AnalysisUtil.isBlank(cur) || AnalysisUtil.isBoundSymbol(cur) || AnalysisUtil.isOperator(cur)){
                return index;
            }
            index++;
        }
        return index;
    }

    private void registerIdentifier(String name) {
        SymbolTable table = SemanticUtil.getSymbolTable();
        if (table.lookUpVar(name) == null) {
            int place = table.incrementVarIndex();
            table.addVar(place, new HashMap<>(Map.of(SymbolTable.Constant.VAR_NAME, name,
                    SymbolTable.Constant.PLACE, place)));
        }
    }

    private int getLastIndexOf36INT(String line, int index){
        while (index < line.length()){
            char cur = line.charAt(index);
            // 到终止状态
            if (AnalysisUtil.isBlank(cur) || AnalysisUtil.isBoundSymbol(cur) || AnalysisUtil.isOperator(cur)){
                return index;
            }
            index++;
        }
        return index;
    }
}


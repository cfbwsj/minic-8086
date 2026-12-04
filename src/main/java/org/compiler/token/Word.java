package org.compiler.token;


import lombok.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 单词
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Word {
    public static final String KEY_WORD = "保留字";
    public static final String IDENTIFIER = "标识符";
    public static final String OPERATOR = "运算符";
    public static final String CHAR_CONST = "字符常量";
    public static final String STRING_CONST = "字符串常量";
    public static final String BOUNDARY_SYMBOLS = "界符";
    public static final String FLOAT_CONST = "浮点数常量";
    public static final String INT_CONST = "整型常量";
    public static final String INT0x_CONST ="16进制整型常量";
    public static final String ARITHMETIC_OPERATOR = "算术运算符";
    public static final String COMPARISON_OPERATOR = "比较运算符";
    public static final String LOGICAL_OPERATOR = "逻辑运算符";
    public static final String BITWISE_OPERATOR = "位运算符";
    public static final String Comment = "注释";
    public static final String INT36_CONST = "36进制常量";

    public static final String INT36_IDENTIFIER = "36进制标识符";
    public static final Set<String> keywords = new HashSet<>(32);
    public static final Map<String,Set<String>> OPERATORS = new HashMap<>(40);
    public static final Set<String> boundSymbols = new HashSet<>(10);

    // 实例属性
    public String value; // 单词的值
    public String type; // 单词的类型
    public int line; // 所在行号
    static {
        initKeyWordSet();
        initOperatorSet();
        initBoundSymbolSet();
    }

    /**
     * 初始化关键字单词集合
     */
    public static void initKeyWordSet(){
        // 12个数值型关键字
        keywords.add("char");
        //keywords.add("char*");
        keywords.add("double");
        keywords.add("string");
        keywords.add("float");
        keywords.add("int");
        keywords.add("short");
        keywords.add("long");
        keywords.add("unsigned");
        keywords.add("signed");
        keywords.add("struct");
        keywords.add("union");
        keywords.add("void");
        keywords.add("main");
        keywords.add("enum");
        // 5个控制语句
        keywords.add("for");
        keywords.add("do");
        keywords.add("while");
        keywords.add("break");
        keywords.add("continue");
        keywords.add("repeat");
        keywords.add("until");
        // 3个条件语句
        keywords.add("if");
        keywords.add("else");
        keywords.add("goto");
        // 1个返回类型语句
        keywords.add("return");
        // 4个存储类型关键字
        keywords.add("auto");
        keywords.add("extern");
        keywords.add("register");
        keywords.add("static");
        // 3个开关控制
        keywords.add("switch");
        keywords.add("case");
        keywords.add("default");
        // 4 other关键字
        keywords.add("const");
        keywords.add("sizeof");
        keywords.add("typedef");
        keywords.add("volatile");
        // 5 INT36关键字
        keywords.add("int36");
        //宏定义
        keywords.add("include");

    }
    /**
     * 初始化运算符集合
     */
    public static void initOperatorSet() {
        HashSet<String> arithmeticOperator = new HashSet<>();
        HashSet<String> comparisonOperator = new HashSet<>();
        HashSet<String> logicalOperator = new HashSet<>();
        HashSet<String> bitwiseOperator = new HashSet<>();
        // 7 个算术运算符
        arithmeticOperator.add("+");
        arithmeticOperator.add("-");
        arithmeticOperator.add("*");
        arithmeticOperator.add("/");
        arithmeticOperator.add("%");
        arithmeticOperator.add("=");
        arithmeticOperator.add("+=");
        arithmeticOperator.add("++");
        arithmeticOperator.add("--");
        // 6个比较运算符
        comparisonOperator.add("==");
        comparisonOperator.add("!=");
        comparisonOperator.add(">");
        comparisonOperator.add("<");
        comparisonOperator.add(">=");
        comparisonOperator.add("<=");
        // 3个逻辑运算符
        logicalOperator.add("&&");
        logicalOperator.add("||");
        logicalOperator.add("!");
        // 6个位运算符
        bitwiseOperator.add("&");
        bitwiseOperator.add("|");
        bitwiseOperator.add("^");
        bitwiseOperator.add("~");
        bitwiseOperator.add("<<");
        bitwiseOperator.add(">>");
        //初始化加入运算符集映射中
        OPERATORS.put("AO",arithmeticOperator);
        OPERATORS.put("CO",comparisonOperator);
        OPERATORS.put("LO",logicalOperator);
        OPERATORS.put("BO",bitwiseOperator);

    }
   /**
    * @methodname initBoundSymbolSet
    * @return void
    * @description 初始化界符集合
    **/
    public static void initBoundSymbolSet(){
        //界符
        boundSymbols.add("{");
        boundSymbols.add("}");
        boundSymbols.add("(");
        boundSymbols.add(")");
        boundSymbols.add("[");
        boundSymbols.add("]");
        boundSymbols.add("\"");
        boundSymbols.add("'");
        boundSymbols.add(",");
        boundSymbols.add(";");
        boundSymbols.add(":");
        boundSymbols.add("?");
        boundSymbols.add(".");
        boundSymbols.add("#");

    }
    @Override
    public String toString() {
        return "Word{" +
                "type='" + type + '\'' +
                "  value= '" + value + '\'' +
                "  line=" + line +
                '}';
    }
}

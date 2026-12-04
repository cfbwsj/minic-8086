package org.compiler.lexanalysis;

import org.compiler.token.Word;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 词法分析工具类
 */
public class AnalysisUtil {
    /**
     * 判断字符是否是英文字母
     * @param source 传入的字符
     * @return
     */
    public static boolean isLetter(char source){
        if ((source >= 'a' && source <='z')|| (source >= 'A' && source <= 'Z') || source == '_'){
            return true;
        }
        return false;
    }

    /**
     * 判断单词是否属于关键字
     * @param word 传入的字符
     * @return
     */
    public static boolean isKeyWord(String word){
        return Word.keywords.contains(word);
    }

    /**
     * 是否是空白字符
     * @param source 传入的字符
     * @return
     */
    public static boolean isBlank(char source){
        if (source == ' ' || source == '\n' || source == '\t' || source == '\r'){
            return true;
        }
        return false;
    }

    /**
     * 判断一个字符是否是数字
     * @param source 传入的字符
     * @return
     */
    public static boolean isDigit(char source){
        try {
            Integer.parseInt(source + "");
            return true;
        }catch (NumberFormatException e){
            return false;
        }

    }

    /**
     * 是否是界符
     * @param source
     * @return
     */
    public static boolean isBoundSymbol(char source){
        return Word.boundSymbols.contains(String.valueOf(source));
    }

    /**
     * 是否是运算符
     * @param source 测试字符
     * @return boolean
     */
    public static boolean isOperator(char source){
        for (Map.Entry<String, Set<String>> entry: Word.OPERATORS.entrySet()) {
           if (entry.getValue().contains(source+"")){
               return true;
           }
        }
        return false;
    }

    /**
     * @methodname getTypeOfOperator
     *
     * @param line 截取的字符串
     * @return java.lang.String 字符判断的类型，若为非法字符则返回null
     **/
    public static String getTypeOfOperator(String line) {
        if (Word.OPERATORS.get("AO").contains(line)) return Word.ARITHMETIC_OPERATOR;
        if (Word.OPERATORS.get("CO").contains(line)) return Word.COMPARISON_OPERATOR;
        if (Word.OPERATORS.get("BO").contains(line)) return Word.BITWISE_OPERATOR;
        if (Word.OPERATORS.get("LO").contains(line)) return Word.LOGICAL_OPERATOR;
        return null;
    }

    /**
     * 是否是标识符
     * @param source
     * @return
     */
    public static boolean isIdentifier(String source) {
        if (source == null || source.length() == 0){
            return false;
        }
        return source.matches("^[a-zA-Z_][a-zA-Z0-9_]*$");
    }
    /**
     * 是否是16进制常量
     * @param str
     * @return
     */
    public static boolean is0XIntegerConstValue(String str){
        if (Objects.isNull(str) || str.length() == 0){
            throw new NullPointerException("字符串不能为空!!!");
        }
        return str.matches("^0[xX][0-9A-Fa-f]+");
    }


    /**
     * 是否是浮点数常量
     * @param str
     * @return
     */
    public static boolean isDoubleConstValue(String str){
        if (Objects.isNull(str) || str.length() == 0) {
            throw new NullPointerException("字符串不能为空");
        }
        return str.matches("^-?(((\\d)\\.[\\d]+)|([1-9]\\d*\\.[\\d]+))");
    }
    //^-?(((\d)\.[\d]*)|([1-9]\d*\.[\d]*))

    /**
     * 是否是整数常量
     * @param str
     * @return
     */
    public static boolean isIntegerConstValue(String str){
        if (Objects.isNull(str) || str.length() == 0){
            throw new NullPointerException("字符串不能为空!!!");
        }
        return str.matches("^-?((\\d)|([1-9]\\d+))");
    }

    public static boolean isInteger36(String str) {
        if (Objects.isNull(str) || str.length() == 0){
            throw new NullPointerException("字符串不能为null");
        }

        return str.matches("[0-9A-Z]+");
    }
}

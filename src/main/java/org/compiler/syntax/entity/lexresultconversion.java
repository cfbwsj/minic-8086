package org.compiler.syntax.entity;

import lombok.val;
import org.compiler.token.Word;

import java.util.LinkedList;
import java.util.List;


public class lexresultconversion {
    /**
     * ConversionPlugin
     *  对原先词法分析的结果进行修正，以符合语法分析
     * @return java.util.List<org.compiler.token.Word>
     **/
    public static List<Word> ConversionPlugin(List<Word> result ){
        List<Word> preResultForSyntax = new LinkedList<>();
        result.forEach(word -> {
            val wordType = word.getType();
            val preWord = new Word();
            preWord.setLine(word.getLine());
            preWord.setValue(word.getValue());
            preWord.setType(word.getType());
            switch (wordType){
                case Word.KEY_WORD:
                case Word.ARITHMETIC_OPERATOR:
                case Word.COMPARISON_OPERATOR:
                case Word.BITWISE_OPERATOR:
                case Word.LOGICAL_OPERATOR:
                case Word.BOUNDARY_SYMBOLS:
                case "main":{
                    preWord.setType(word.getValue());
                }break;
                case Word.INT36_CONST:{
                    preWord.setType("<int36>");
                    preWord.setValue(new java.math.BigInteger(word.getValue(), 36).toString());
                }break;
                case Word.IDENTIFIER:
                case Word.INT36_IDENTIFIER:{
                    if (preWord.getValue().equals("printf")){
                        preWord.setType("printf");
                    }
                    else if (preWord.getValue().equals("scanf")){
                        preWord.setType("scanf");
                    }
                    else{
                        preWord.setType("identifier");
                    }
                    break;
                }
                case Word.FLOAT_CONST:{
                    preWord.setType("<float>");
                }break;
                case Word.INT_CONST:{
                    preWord.setType("<int>");
                }break;
                case Word.INT0x_CONST:{
                    preWord.setType("<int>");
                    preWord.setValue(new java.math.BigInteger(word.getValue().substring(2), 16).toString());
                    break;
                }
                case Word.STRING_CONST:{
                    preWord.setType("<string>");
                    break;
                }
                case Word.CHAR_CONST:{
                    preWord.setType("<char>");
                    break;
                }
                default:{
                   throw new RuntimeException("语法插件转换失败,请检查");
                }
            }
            preResultForSyntax.add(preWord);
        });
        if (preResultForSyntax.size()!=result.size()){
            throw new RuntimeException("语法插件转换出错");
        }else return preResultForSyntax;
    }

}

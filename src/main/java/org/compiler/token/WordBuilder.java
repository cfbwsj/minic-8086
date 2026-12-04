package org.compiler.token;

/**
 * 单词对象创建者
 */
public class WordBuilder {
    public static Word buildWord(int line,String value){
        Word word = new Word();
        word.setValue(value);
        word.setLine(line);
        return word;
    }
}

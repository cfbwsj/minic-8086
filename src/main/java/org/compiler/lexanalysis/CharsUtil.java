package org.compiler.lexanalysis;

import lombok.Getter;


@Getter
public class CharsUtil {
    private final String source;
    private final char[] chars;
    private int index;

    public CharsUtil(String source) {
        this.source = source;
        this.chars = source.toCharArray();
        this.index = 0;
    }

    public Character getNextChar(){
        if (index>=chars.length){
            return null;
        }else {
            return chars[index++];
        }
    }
}

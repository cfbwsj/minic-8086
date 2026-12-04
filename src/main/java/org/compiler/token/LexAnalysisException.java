package org.compiler.token;

import lombok.*;
import org.compiler.token.Word;

/**
 * 词法分析异常类
 */
@AllArgsConstructor
@Data
public class LexAnalysisException extends Exception {
    int line;// 发生错误的行号
    Word word; // 发生错误的单词
    String info; // 错误信息

    @Override
    public String toString() {
        return "LexAnalysisException{" +
                "word=" + word +
                '}';
    }

}

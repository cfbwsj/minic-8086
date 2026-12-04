package org.compiler;

import org.compiler.lexanalysis.LexAnalysis;
import org.compiler.semantic.asm.AsmCodeGenerator;
import org.compiler.syntax.entity.*;
import org.compiler.token.LexAnalysisException;
import org.compiler.util.IOUtil;
import org.compiler.syntax.utils.FunctionUtil;
import org.compiler.syntax.utils.LRAnalyzeUtil;
import org.compiler.token.Word;
import org.compiler.semantic.util.SemanticUtil;

import java.io.IOException;
import java.util.List;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * 主程序
 **/
public class Main {
    private static final String PROGRAM_FILENAME = "code.c";
    private static final String GRAMMAR_FILENAME = "grammar.txt";
    public static void main(String[] args) throws IOException {
        if (args.length > 1) throw new IllegalArgumentException("用法: Main [源文件.c]");
        List<String> program = args.length == 0 ? IOUtil.readResource(PROGRAM_FILENAME)
                : IOUtil.readFile(args[0], UTF_8);

        // 词法分析
        LexAnalysis lexParse = new LexAnalysis();
        lexParse.analysis(program);
        List<LexAnalysisException> lex_ex = lexParse.getExceptions();
        if (!lex_ex.isEmpty()){
            for (var error : lex_ex) {
                System.err.printf("第 %d 行 [%s] %s%n", error.getLine(), error.getWord().getValue(), error.getInfo());
            }
            throw new IllegalArgumentException("词法分析失败");
        }
        System.out.println("词法分析：");
        List<Word> words = lexresultconversion.ConversionPlugin(lexParse.getAnalysisResult());
        System.out.println(lexParse.getAnalysisResult());//打印词法分析结果
        // 语法分析
        System.out.println("语法及语义分析：");
        Grammar grammar = FunctionUtil.readFileAsGrammar(GRAMMAR_FILENAME);
        GrammarCollection grammarSet = FunctionUtil.generateGrammarSetByGrammar(grammar);
        DFA dfa = LR1ItemSet.generateDFA(grammarSet);
        LRAnalyzeTable lrAnalyzeTable = LRAnalyzeTable.createByDFA(dfa, grammarSet);
        LRAnalyzeUtil.analyzeByBeforeStage(lrAnalyzeTable,words);
        System.out.println("final codes:" + SemanticUtil.temp);
        for (int i = 0; i < SemanticUtil.temp.size(); i++) {
            System.out.println(" "+i+" " + SemanticUtil.temp.get(i));
        }
        // 生成汇编
        System.out.println("汇编语言：");
        
        AsmCodeGenerator asmCodeGenerator = new AsmCodeGenerator();
        List<String> translation = asmCodeGenerator.translation(SemanticUtil.temp, SemanticUtil.getSymbolTable(), 0);
        translation.forEach(System.out::println);
        java.nio.file.Files.write(java.nio.file.Path.of("output.asm"), translation, UTF_8);
    }
}

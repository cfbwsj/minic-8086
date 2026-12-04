package org.compiler.syntax.utils;

import lombok.val;
import org.compiler.lexanalysis.LexAnalysis;
import org.compiler.syntax.entity.Grammar;
import org.compiler.syntax.entity.GrammarCollection;
import org.compiler.syntax.entity.Rule;
import org.compiler.syntax.entity.lexresultconversion;
import org.compiler.token.Word;
import org.compiler.util.IOUtil;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 **/
public class FunctionUtil {


    /**
     * generate grammar by file
     * @param fileName
     * @return
     */
    public static Grammar readFileAsGrammar(String fileName){
        val list = IOUtil.filter(IOUtil.readResource(fileName), "#");
        if (list.isEmpty()) throw new IllegalArgumentException("文法为空 " + fileName);
        List<Rule> rules = new ArrayList<>();
        Set<String> notTerminator = new HashSet<>();
        Set<String> terminator = new HashSet<>();
        // 构建产生式集合
        list.forEach(line->{
            line = line.trim();
            if (!line.equals("")){
                val split = line.split("\\s+");
                val left = split[0];
                val right = new ArrayList<String>();
                for (int i = 2; i < split.length ; i++){
                    right.add(split[i]);
                }
                // fill data
                notTerminator.add(left);
                val rule = new Rule(left, right);
                rules.add(rule);
            }
        });
        // 计算 终结符
        rules.forEach(rule -> {
            val right = rule.getRight();
            right.forEach(symbol->{
                if (!notTerminator.contains(symbol)){
                    terminator.add(symbol);
                }
            });
        });
        // 计算 非终结符notTerminatorToRules
        Map<String,List<Rule>> map = new HashMap<>();
        notTerminator.forEach(symbol->{
            map.put(symbol,new ArrayList<>());
        });
        // calc
        rules.forEach(rule -> {
            map.get(rule.getLeft()).add(rule);

        });
        Grammar grammar = new Grammar(rules,notTerminator,terminator,map);
        return grammar;
    }

    /**
     * 读取文件 as 数组
     * @param path
     * @return
     */
    public static List<String> readFileAsList(String path) {
        try {
            val stream = new BufferedReader(new InputStreamReader(new FileInputStream(path)));
            val res = stream.lines().collect(Collectors.toList());
            return res;
        } catch (FileNotFoundException e) {
            return Collections.emptyList();
        }
    }


    /**
     * 根据文法对象生成GrammarSet(含first集等集合)
     * @param grammar
     * @return
     */
    public static GrammarCollection generateGrammarSetByGrammar(Grammar grammar){
        return new GrammarCollection(grammar);
    }

    /**
     * 词法分析程序
     * @param fileName
     * @return
     */
    public static List<Word> lexAnalyze(String fileName){
        //词法分析
        val list = IOUtil.readResource(fileName);
        LexAnalysis lexAnalysis = new LexAnalysis();
        lexAnalysis.analysis(list);
        val words = lexresultconversion.ConversionPlugin(lexAnalysis.getAnalysisResult());
        return words;
    }
}

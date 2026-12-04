package org.compiler.util;

import org.compiler.lexanalysis.LexAnalysis;
import org.compiler.syntax.entity.Procedure;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 文件读写工具类
 * @author xgc
 */
public class IOUtil {

    /**
     * 读取文件过滤空行
     * @param fileName
     * @param charsetType
     * @return 每一行数据
     */
    public static List<String> readFile(String fileName, Charset charsetType){
        try {
            return Files.readAllLines(Path.of(fileName), charsetType);
        } catch (IOException e) {
            throw new UncheckedIOException("无法读取文件 " + fileName, e);
        }
    }

    public static List<String> readResource(String name) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                openResource(name), StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.toList());
        } catch (IOException e) {
            throw new UncheckedIOException("无法读取资源 " + name, e);
        }
    }

    private static InputStream openResource(String name) throws IOException {
        InputStream input = IOUtil.class.getResourceAsStream("/" + name);
        if (input == null) throw new FileNotFoundException(name);
        return input;
    }

    /**
     * 读取文件
     * @param charsetType
     * @param fileName
     * @return 字符串
     */
    public static String readFile(Charset charsetType,String fileName){
        List<String> data = readFile(fileName, charsetType);
        StringBuilder res = new StringBuilder("");
        data.forEach((e)->{
            res.append(e);
        });
        return res.toString();

    }

    /**
     * 过滤无效行
     * @param target
     * @return
     */
    public static List<String> filter(List<String> target,String startString){
        return target.stream().filter(s -> !s.startsWith(startString)).collect(Collectors.toList());
    }

    /**
     * 将词法分析的结果保存到文件
     * @param waitToSolve
     * @return 是否操作成功
     */
    public static boolean writeLexAnalysisResult(LexAnalysis waitToSolve){
        if (Objects.isNull(waitToSolve)){
            return false;
        }
        try (BufferedWriter writer = Files.newBufferedWriter(Path.of("lexResult.txt"))) {
            // success
            writer.write("*****分析成功的单词*****\n");
            writer.write(String.format("%-20s %-20s %-20s %-20s\n","单词","类型","行号","是否合法"));
            for (var row : waitToSolve.getAnalysisResult()) {
                writer.write(String.format("%-20s %-20s %-20d %-20s\n",row.getValue(),row.getType(),row.getLine(),"true"));
            }
            // error
            writer.write("\n\n\n\n分析错误的单词\n");
            writer.write(String.format("%-20s %-20s %-20s\n","单词","发生错误的行号","错误信息"));
            for (var row : waitToSolve.getExceptions()) {
                writer.write(String.format("%-20s %-20d %-20s\n",row.getWord().getValue(),row.getLine(),row.getInfo()));
            }
            writer.flush(); // 刷新缓冲区
            return true;
        }catch (Exception e){
            return false;
        }
    }

    /**
     * writeSyntaxAnalysisResult
     *  输出语法分析过程到文件
     * @param waitToSolve
     * @return boolean
     **/
    public static boolean writeSyntaxAnalysisResult(List<Procedure> waitToSolve){
        if (Objects.isNull(waitToSolve)){
            return false;
        }
        try {
            File file = new File("./SyntaxAnalysisProcedure.txt");
            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            // success
            writer.write("*****语法分析过程*****\n");
            writer.write(String.format("%-5s %-30s %-30s %-30s\n","步骤","分析栈","余留符号串","产生式"));
            waitToSolve.forEach(procedure->{
                try {
                    writer.write(String.format("%-5s %-30s %-30s %-30s\n",procedure.getStep(),procedure.getCurrentAnalysisStack(),
                            procedure.getCurrentRemainingSymbol(),procedure.getProduceExpression()));
                } catch (IOException ignored) {}
            });
            writer.write("成功接受");
            writer.flush(); // 刷新缓冲区
            writer.close();
            return true;
        }catch (Exception e){
            return false;
        }
    }

    /**
     * 读取配置文件
     * @param filename
     * @return
     */
    public static Properties readPropertyFile(String filename){
        Properties properties = new Properties();
        try (InputStream input = openResource(filename)) {
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return properties;
    }
}

package test;

import dk.brics.automaton.Automaton;
import dk.brics.automaton.RegExp;
import dk.brics.automaton.State;
import dk.brics.automaton.Transition;
import org.compiler.lexanalysis.AnalysisUtil;
import org.compiler.lexanalysis.LexAnalysis;
import org.compiler.util.IOUtil;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Test1 {

    @Test
    public void readFile(){
        List<String> strings = IOUtil.readResource("a.c");
        System.out.println("stop");
        strings.forEach(System.out::println);
        int a =(1+2
        )*3;

        String s = String.join("\n", IOUtil.readResource("a.c"));
        System.out.println(s
        );
    }
    @Test
    public void testMap(){
        System.out.println("hehdladh");
        System.out.println("4654686878");
        System.out.println("NASDAQ");
    }

    @Test
    public void initBoundSymbolSet(){
        String boundarySymbolSet = "{}<>()[]'\"\\/*\\*/";
        //界符
        String[] strings;
        for (int i = 0; i < boundarySymbolSet.length(); i++) {
            strings = boundarySymbolSet.split("");
        }
    }
    @Test
    public void testIsDigit(){
        boolean digit = AnalysisUtil.isDigit('a');
        System.out.println(digit);
    }

    /**
     * 正规式转最简dfa
     */
    @Test
    public void testAnalysis(){
        Automaton automaton = new RegExp("a*b").toAutomaton();
        int numberOfStates = automaton.getNumberOfStates(); // 获取状态数量
        Set<State> states = automaton.getStates();
        for (State state : states) {
            List<Transition> sortedTransitions = state.getSortedTransitions(true);
            for (Transition sortedTransition : sortedTransitions) {

            }
        }
    }

    /**
     * 测试标识符的识别部分
     */
    @Test
    public void testIdentify(){
        System.out.println("???");
        LexAnalysis lexAnalysis = new LexAnalysis();
        List<String> words = new ArrayList<>();
        words.add("int sum.a    dw");
        lexAnalysis.analysis(words);
        lexAnalysis.getAnalysisResult().forEach(System.out::println);
    }

    @Test
    public void IntegerAndDouble(){
        String d = "23.65";
        String i = "156";
        org.junit.Assert.assertTrue(AnalysisUtil.isDoubleConstValue(d));
        org.junit.Assert.assertTrue(AnalysisUtil.isIntegerConstValue(i));
    }

    @Test
    public void DigitalJudge(){
        List<String> words = new ArrayList<>();
        words.add("  12548.55.66 adsd ");
        System.out.println(words);
        LexAnalysis lexAnalysis = new LexAnalysis();
        lexAnalysis.analysis(words);
        lexAnalysis.getAnalysisResult().forEach(System.out::println);
        lexAnalysis.getExceptions().forEach(System.out::println);
    }

    @Test
    public void testFile(){
        List<String> strings = IOUtil.readResource("a.c");
        LexAnalysis lexAnalysis = new LexAnalysis();
        lexAnalysis.analysis(strings);
        lexAnalysis.getExceptions().forEach(System.out::println);
        lexAnalysis.getAnalysisResult().forEach(System.out::println);
    }
    @Test
    public void test(){
        String a = "char a = \"dada\\wdaw\";";
        System.out.println(a);
    }

    @Test
    public void readFile2(){
        List<String> strings = IOUtil.readResource("a.c");
        strings.forEach(System.out::println);
    }
}

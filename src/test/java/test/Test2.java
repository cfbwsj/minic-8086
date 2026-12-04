package test;

import org.compiler.lexanalysis.LexAnalysis;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Test2 {
    @Test
    public void test0(){
        System.out.println(123);
    }

    @Test
    public void lexAn(){
        List<String> source = new ArrayList<>();
        source.add("sum=sum+2");
        source.add("int a = a+b;");
        source.add("###~ ~");
        LexAnalysis lexAnalysis = new LexAnalysis();
        lexAnalysis.analysis(source);
        lexAnalysis.getAnalysisResult().forEach(System.out::println);
        lexAnalysis.getExceptions().forEach(System.out::println);
    }

    @Test
    public void map(){
        Map<String,Object> map = new HashMap<>();
        map.put("55",45);
        System.out.print( map.get("123"));
    }
}

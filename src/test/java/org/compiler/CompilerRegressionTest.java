package org.compiler;

import org.compiler.lexanalysis.LexAnalysis;
import org.compiler.semantic.asm.ArrayOffsetCalc;
import org.compiler.semantic.entity.Quaternion;
import org.compiler.semantic.util.SemanticUtil;
import org.compiler.syntax.entity.lexresultconversion;
import org.compiler.token.Word;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class CompilerRegressionTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();

    private String compile(String source) throws Exception {
        Path file = temp.newFile("含空格 的示例.c").toPath();
        Files.writeString(file, source);
        Main.main(new String[]{file.toString()});
        return Files.readString(Path.of("output.asm"));
    }

    @Test public void lineEndsCommentsAndAdjacentOperators() {
        LexAnalysis lexer = new LexAnalysis();
        lexer.analysis(List.of("int", "x=-0x2A // 忽略 >= 和中文", "/", "7", "x<=7"));
        assertTrue(lexer.getExceptions().isEmpty());
        var words = lexresultconversion.ConversionPlugin(lexer.getAnalysisResult());
        assertEquals(List.of("int", "x", "=", "-", "42", "/", "7", "x", "<=", "7"),
                words.stream().map(Word::getValue).collect(Collectors.toList()));
        lexer.analysis(List.of("@"));
        assertTrue(lexer.getAnalysisResult().isEmpty());
        assertEquals(1, lexer.getExceptions().get(0).getLine());
    }

    @Test public void arithmeticUsesPrecedenceAndSignedRemainder() throws Exception {
        String asm = compile("void main(){ int x=20-6*2-3; int y=-17%5; printf(\"%d,%d\",x,y); }");
        assertEquals(List.of("*", "-", "-", ":=", "-", "%", ":=", "write", "writeLiteral", "write"),
                SemanticUtil.temp.stream().map(Quaternion::getOp).collect(Collectors.toList()));
        assertTrue(asm.contains("cwd"));
        assertTrue(asm.contains("idiv bx"));
    }

    @Test public void structureFieldNamesComeFromInput() throws Exception {
        String source = String.join("\n", org.compiler.util.IOUtil.readResource("code.c"));
        String asm = compile(source.replace("Li", "Other").replace("score", "mark"));
        assertTrue(asm.contains("; Other.mark"));
        assertFalse(asm.contains("Li_score"));
        assertTrue(asm.contains("call print_number"));
    }

    @Test public void emptyMainStartsWithFreshState() throws Exception {
        Main.main(new String[0]);
        String asm = compile("void main(){}");
        assertTrue(SemanticUtil.temp.isEmpty());
        assertFalse(asm.contains("call print_number"));
    }

    @Test public void invalidSyntaxReportsTheLine() {
        Exception error = assertThrows(IllegalArgumentException.class,
                () -> compile("void main(){\nint n=1\n}"));
        assertTrue(error.getMessage().contains("第 3 行"));
    }

    @Test public void arrayOffsetChecksEachDimension() {
        assertEquals(10, ArrayOffsetCalc.calculateOffset(List.of(2, 3), List.of(1, 2), 2));
        assertThrows(IllegalArgumentException.class,
                () -> ArrayOffsetCalc.calculateOffset(List.of(2, 3), List.of(0, 3), 2));
    }
}

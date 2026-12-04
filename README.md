# MiniC-8086

用 Java 写的编译原理课设。编译器读取类 C 源码，用 LR(1) 做语法分析，生成四元式，再翻译成 8086 汇编。支持整数运算、分支、循环、数组和简单结构体，后端按 16 位整数计算。

```mermaid
flowchart LR
    A[类 C 源码] --> B[词法分析] --> C["LR(1) 语法分析"]
    C --> D[语义分析与四元式] --> E[8086 汇编]
```

## 运行

准备 JDK 21 和 Maven 3.9.x，在项目根目录打开 PowerShell：

```powershell
mvn test
Push-Location target
java -cp classes org.compiler.Main
Pop-Location
```

默认编译 [code.c](src/main/resources/code.c)。终端里可以看到规约过程和四元式，词法结果和汇编分别写入 `target/lexResult.txt` 和 `target/output.asm`。换自己的源文件时，在 `org.compiler.Main` 后加上文件路径即可。

示例用 `for` 循环累加结构体中的五门成绩。将生成的汇编用 MASM 汇编、链接后，在 DOSBox 中运行，输出 `451`。

```c
student Li = {"Li ping", 5, 18, {80, 90, 100, 86, 95}};
for (int i = 0; i < 5; i++) sum += Li.score[i];
printf("%d ", sum);
```

## 词法分析界面

在项目根目录运行 `mvn compile javafx:run`，选择 `.c` 文件，点击“确定”和“词法分析”。下图中，第 4 行的 `@` 被标记为非法符号。

![词法分析窗口，第 4 行的非法符号出现在左下方错误表中](docs/lexer-result.png)

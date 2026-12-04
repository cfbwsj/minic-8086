package org.compiler.semantic.entity;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 四元式
 * @author flow
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Quaternion {
    String op;
    String arg1;
    String arg2;
    String res;

    public static final String ASSIGN = ":="; // 赋值
    public static final String ARR_ASSIGN = "[]:="; // 数赋值给数组元素
    public static final String ADD_SELF = "++"; // 自增
    public static final String SUB_SELF = "--"; // 自减
    public static final String ASSIGN_ARR = ":=[]"; // 数组元素赋值给普通变量
    public static final String READ = "read"; // 输入
    public static final String ARR_READ = "[]read"; // 数组输入
    public static final String ARR_SELF_ADD = "[]++"; // 数组元素自增
    public static final String PRINTF = "write"; // 输出语句
    public static final String PRINTF_STRING = "SWrite"; // 打印字符串
    public static final String PRINTF_CONST = "cWrite"; // 打印常量
    //    public static final String JUMP_LESS = "j<"; //小于跳转
//    public static final String JUMP_GREATER = "j>"; //大于跳转
//    public static final String JUMP_EQUAL = "j="; //等于跳转
    public static final String JUMP_WITH_CONDITION = "j"; //条件跳转
    public static final String JUMP = "j-"; //无条件跳转
    public static final String LESS = "<"; //小于
    public static final String MORE = ">"; //大于
    public static final String JUMPFALSE = "FJ"; //否定跳转

    @Override
    public String toString() {
        StringBuilder res = new StringBuilder();
        res.append("(").append(op).append(",").append(arg1).append(",").append(arg2).append(",").append(this.res).append(")");
        return res.toString();
    }
}

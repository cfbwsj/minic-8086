package org.compiler.semantic.entity;

import lombok.*;
import org.compiler.token.Word;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * @author flow
 * 符号属性
 */
public abstract class Attributions {

    @AllArgsConstructor
    @ToString
    @Getter
    public static class ConstValue extends Attributions{
        private int place;
    }

    @AllArgsConstructor
    @ToString
    @Getter
    public static class Operation extends Attributions{
        private String type;
        private int line;
    }
    @AllArgsConstructor
    @ToString
    @Getter
    public static class DelValue extends Attributions{
        private int place;
        private int placeType; // 表的类型 var 1 / const 0
        private List<Quaternion> codes;
        private List<Integer> resList;


        public DelValue(int place, int placeType, List<Quaternion> codes) {
            this.place = place;
            this.placeType = placeType;
            this.codes = codes;
        }

    }
    @ToString
    @Getter
    public static class Structdeclaration extends Attributions{
        private List<Integer> ndims ;
        private List<Quaternion> codes;


        public Structdeclaration(List<Integer> Ndims, List<Quaternion> codes) {
            this.ndims = Ndims;
            this.codes = codes;
        }

    }
    @AllArgsConstructor
    @ToString
    @Getter
    public static class Main extends Attributions{
        private List<Quaternion> codes;
    }
    @AllArgsConstructor
    @ToString
    @Getter
    public static class V extends Attributions{
        private List<Quaternion> codes;
    }
    @AllArgsConstructor
    @ToString
    @Getter
    public static class Struct extends Attributions{
        private List<Quaternion> codes;
    }
    @AllArgsConstructor
    @ToString
    @Getter
    public static class S extends Attributions{
        private List<Quaternion> codes;
    }
    // @ToString
    // @Getter
    // public static class Element extends Attributions{
    //     private Stack<Quaternion> codes;


    //     public Element( Stack<Quaternion> codes) {
    //         this.codes = codes;
    //     }

    // }
    @ToString
    @Getter
    public static class Element extends Attributions {
        private Stack<Quaternion> codes;
        private List<DelValue> delValues; // 新增

        public Element(Stack<Quaternion> codes, List<DelValue> delValues) {
            this.codes = codes;
            this.delValues = delValues;
        }

        // 保持兼容性
        public Element(Stack<Quaternion> codes) {
            this.codes = codes;
            this.delValues = new ArrayList<>();
        }
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Assign extends Attributions{
        private String type; // ++ / --
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Assigns extends Attributions{
        private List<Quaternion> codes;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    public static class VarType extends Attributions{
        private String type;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class NextSmall extends Attributions{
        private List<Quaternion> codes;
    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Next extends Attributions{
        private List<Quaternion> codes;
    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Declaration extends Attributions{
        private List<Quaternion> codes;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class ArrayDimensions extends Attributions{
        private List<Integer> ndims = new ArrayList<>(); // 下标为维度，，值为对应的维度大小

        public void addDim(int count){
            ndims.add(count);
        }
        public void addAll(List<Integer> temp){
            ndims.addAll(temp);
        }
    }

    @AllArgsConstructor
    @Getter
    public static class OperationCompare extends Attributions{
        private String type;

        public static final String EQ_EQ = "==";
        public static final String NQ = "!=";
        public static final String GT = ">";
        public static final String LT = "<";
        public static final String GE = ">=";
        public static final String LE = "<=";

    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Thunk extends Attributions{
        private int place;
        private List<Integer> ndim; // 是数组则记录各维度的下标
        private int typel; // 1 -> 变量表 / 0 -> 常量表
        private List<Quaternion> codes;
        private List<Integer> resList;

        public Thunk(int place, List<Integer> ndim, int typel) {
            this.place = place;
            this.ndim = ndim;
            this.typel = typel;
        }
    }

    @AllArgsConstructor
    @Getter
    @NoArgsConstructor
    public static class Printf extends Attributions{
        private List<Quaternion> codes;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Formats extends Attributions{
        private List<Quaternion> codes;
        private List<Integer> places; // 符号表指针
        private List<Integer> type; // 符号表指针是指向常量表还是变量表
    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Format extends Attributions{
        private List<Quaternion> codes;
        private Integer place;
        private Integer type; // 指针类型
    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class BoolExpress extends Attributions{
        private List<Quaternion> codes;
        private List<Integer> tureList;
        private List<Integer> falseList;
        private Integer place;
        private Integer type;
        private boolean isCanOptimize = true; // 布尔表达式求值能否被优化
        private Word value;
        private String name;

        public BoolExpress(List<Quaternion> codes, List<Integer> tureList, List<Integer> falseList, Integer place, Integer type, boolean isCanOptimize) {
            this.codes = codes;
            this.tureList = tureList;
            this.falseList = falseList;
            this.place = place;
            this.type = type;
            this.isCanOptimize = isCanOptimize;
        }



        public BoolExpress(List<Quaternion> codes,List<Integer> tureList,List<Integer> falseList){
            this.codes = codes;
            this.tureList = tureList;
            this.falseList = falseList;
        }
        public BoolExpress(List<Quaternion> codes,List<Integer> tureList,List<Integer> falseList,Integer place,Integer type){
            this.codes = codes;
            this.tureList = tureList;
            this.falseList = falseList;
            this.place = place;
            this.type = type;
        }
        public BoolExpress(List<Quaternion> codes,List<Integer> tureList,List<Integer> falseList,Word word,Integer type,String name){
            this.codes = codes;
            this.tureList = tureList;
            this.falseList = falseList;
            this.value = word;
            this.type = type;
            this.name=name;
        }
    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class M extends Attributions{
        private Integer quad;
    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class N extends Attributions{
        private List<Quaternion> codes;
        private List<Integer> nextList;
    }
    @AllArgsConstructor
    @Getter
    public static class Sentences extends Attributions{
        List<Quaternion> codes;
        //下条语句链
        List<Integer> nextList;

        public Sentences(List<Quaternion> codes) {
            this.codes = codes;
        }
    }
    @AllArgsConstructor
    @Getter
    public static class Sentence extends Attributions{
        List<Quaternion> codes;
        //下条语句链
        List<Integer> nextList;

        public Sentence(List<Quaternion> codes) {
            this.codes = codes;
        }
    }
    @AllArgsConstructor
    @Getter
    public static class Structdeclarations extends Attributions{
        List<Quaternion> codes;
        //下条语句链
        List<Integer> nextList;

        public Structdeclarations(List<Quaternion> codes) {
            this.codes = codes;
        }
    }
    @AllArgsConstructor
    @Getter
    public static class Control extends Attributions{
        List<Quaternion> codes;
        //下条语句链
        List<Integer> nextList;
    }
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    public static class Scanf extends Attributions{
        List<Quaternion> codes;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class Id extends Attributions{
        private Integer place;
        private Integer type;
        private List<Integer> ndims; // if empty then is normal var
    }
    @AllArgsConstructor
    @Getter
    @NoArgsConstructor
    public static class Ids extends Attributions{
        private List<Integer> places;
        private List<Integer> types;
        private List<List<Integer>> ndimsArr;
    }

    @AllArgsConstructor
    @Getter
    @NoArgsConstructor
    @Setter
    public static class Ternary extends Attributions{
        private List<Integer> resList;
        private List<Quaternion> codes;
        private boolean isOptimize = true; // 三元式是否被优化
        private Integer value = 0; // 如果优化，那么结果是value
    }
}


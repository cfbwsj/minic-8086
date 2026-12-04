package org.compiler.semantic.entity;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Getter
public class SymbolTable {
    private final Map<Integer,Map<String,Object>> varSymbol = new HashMap<>(); // 符号表
    private int varIndex = 0;
    private final Map<Integer,Map<String,Object>> constSymbol = new HashMap<>(); // 常量表
    private int constIndex = 0;
    private int constNameIndex = 0; // 用于标记常量名称
    private final String prefix = "string"; // 常量名称前缀
    private int tempVarIndex = 0x0fffffff - 1;

    private int tempVarName = 0;

    public String getConstName(){
        String name = prefix + constNameIndex;
        constNameIndex++;
        return name;
    }


    public int incrementVarIndex(){
        return varIndex++;
    }
    public int incrementConstIndex(){
        return constIndex++;
    }

    public String getVarNameByKey(Integer id){
        return (String) varSymbol.get(id).get(Constant.VAR_NAME);
    }
    public String getConstValueByKey(Integer id){
        return String.valueOf(constSymbol.get(id).get(Constant.CONST_VALUE));
    }

    /**
     * 指向常量表则返回常量值，如果是变量表则返回变量名
     * @param id
     * @param type
     * @return
     */
    public String valueOrNameByKey(Integer id,Integer type){
        switch (type){
            case 1:{
                return getVarNameByKey(id);
            }
            case 0:{
                return getConstValueByKey(id);
            }
            default:{
                throw new RuntimeException("type is not suitable");
            }
        }
    }
    public int decrementTempIndex(){
        return tempVarIndex--;
    }
    public String getTempVarName(){
        decrementTempIndex();
        String name;
        do {
            name = "T" + tempVarName++;
        } while (lookUpVar(name) != null);
        return name;
    }
    public String getVarType(Integer id){
        return (String) varSymbol.get(id).get(Constant.VAR_TYPE);
    }
    public void addConst(Integer key,Map<String,Object> constSymbol){
        this.constSymbol.put(key,constSymbol);
    }

    public void addVar(Integer key,Map<String,Object> map){
        this.varSymbol.put(key,map);
    }

    public Map<String, Integer> getVarNameToPlace() {
        Map<String, Integer> map = new HashMap<>();
        for (Map<String, Object> value : varSymbol.values()) {
            String name = (String) value.get(Constant.VAR_NAME);
            Integer place = (Integer) value.get(Constant.PLACE);
            if (name != null && place != null) {
                map.put(name, place);
            }
        }
        return map;
    }

    /**
     * lookUpVar
     * 根据变量名获取数值
     * @param varName
     * @return java.util.Map<java.lang.String, java.lang.Object>
     * @author flow
     **/
    public Map<String,Object> lookUpVar(String varName){
        for (Map<String, Object> value : varSymbol.values()) {
            Object name = value.get("name");
            if (Objects.nonNull(name) && Objects.equals(varName,name)){
                return value;
            }
        }
        return null;
    }

    /**
     * 存储符号表的一些常量key
     */
    public static class Constant {
        public static final String VAR_TYPE = "type";
        public static final String NDIM_SIZE = "ndimSize"; // 维度大小
        public static final String VAR_NAME = "name"; // 标识符名称
        public static final String PLACE = "place"; // 指向符号表的地址
        public static final String NDIM = "ndim"; // 维度
        public static final String ENTER_FOR = "enter_for"; // 记录变量从哪行开始进入循环 为null表示没有进入循环
        public static final String EXIT_FOR = "exit_for"; // 退出for的行号
        public static final String CONST_VALUE = "value"; // 常量值
    }

}

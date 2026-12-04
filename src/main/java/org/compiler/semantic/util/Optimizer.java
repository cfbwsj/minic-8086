package org.compiler.semantic.util;

import lombok.NoArgsConstructor;
import lombok.val;
import org.compiler.semantic.entity.Quaternion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

@NoArgsConstructor
public class Optimizer {
    private List<Quaternion> quaternionList;

    public Optimizer(List<Quaternion> quaternionList) {
        this.quaternionList = quaternionList;
    }
    /**
     * optimize
     * 优化四元式代码
     *
     * @return void
     **/
    public List<Quaternion> optimize(){
        HashMap<String,Integer> tempSymbolTable = new HashMap<>();
        List<Quaternion> tempQuaternionList = new LinkedList<>();
        List<Quaternion> optList = new ArrayList<>();
        int loopBegin = -1;
        int loopEnd = -1;
        //检测需要优化的四元式
        for (int i = 0; i < quaternionList.size(); i++) {
            val res = quaternionList.get(i).getRes();
            val op = quaternionList.get(i).getOp();
            val arg1 = quaternionList.get(i).getArg1();
            val arg2 = quaternionList.get(i).getArg2();
            tempQuaternionList.add(new Quaternion(op,arg1,arg2,res));
            //判断规则修改一下
            if (i>=loopEnd){
                if (quaternionList.get(i).getOp().charAt(0) == 'j'){
                    if (!quaternionList.get(i).getOp().equals(Quaternion.JUMP)){
                        int end = Integer.parseInt(quaternionList.get(i+1).getRes())-1;
                        val end_quaternion = quaternionList.get(end);
                        if (end_quaternion.getOp().equals(Quaternion.JUMP) && Integer.parseInt(end_quaternion.getRes()) < end) {
                            loopBegin = i;
                            loopEnd = Integer.parseInt(quaternionList.get(i+1).getRes());
                        }
                    }
                }
                else if (quaternionList.get(i).getRes().charAt(0) == 'T' ||
                        quaternionList.get(i).getRes().chars().allMatch(Character::isLetter)){
                    Integer value1 = mapToValue(arg1,tempSymbolTable);
                    Integer value2 = mapToValue(arg2,tempSymbolTable);
                    switch (op){
                        case Quaternion.ASSIGN:{
                            tempSymbolTable.put(res,value1);
                            if (arg1.charAt(0) == 'T')
                                optList.add(tempQuaternionList.get(i));
                            else if (arg1.chars().allMatch(Character::isLetter))
                                optList.add(tempQuaternionList.get(i));
                        }break;
                        case "+":{
                            tempSymbolTable.put(res,value1+value2);
                            optList.add(tempQuaternionList.get(i));
                        }break;
                        case "-":{
                            tempSymbolTable.put(res,value1-value2);
                            optList.add(tempQuaternionList.get(i));
                        }break;
                        case "*":{
                            tempSymbolTable.put(res,value1*value2);
                            optList.add(tempQuaternionList.get(i));
                        }break;
                        case "/":{
                            tempSymbolTable.put(res,value1/value2);
                            optList.add(tempQuaternionList.get(i));
                        }break;
                        default:{
                            throw new RuntimeException("优化失败！");
                        }
                    }
                }
            }
        }
        //执行优化
        for (final Quaternion deleteQuaternion : optList) {
            if (deleteQuaternion.getRes().length() == 1 &&
                    deleteQuaternion.getRes().chars().allMatch(Character::isLetter)) {
                int replaceSource = tempSymbolTable.get(deleteQuaternion.getArg1());
//                int value = tempSymbolTable.get(replaceSource);
                deleteQuaternion.setArg1(String.valueOf(replaceSource));
            } else tempQuaternionList.remove(deleteQuaternion);
        }
        int fixJumpValue = quaternionList.size() - tempQuaternionList.size();
        //修正跳转
        for (final Quaternion quaternion : tempQuaternionList) {
            if (quaternion.getOp().charAt(0) == 'j') {
                val newJumpValue = Integer.parseInt(quaternion.getRes()) - fixJumpValue;
                quaternion.setRes(String.valueOf(newJumpValue));
            }
        }
        return tempQuaternionList;
    }
    /**
     * mapToValue
     * 将变量修正到具体的值
     *
     * @param arg1            需要修正的变量
     * @param tempSymbolTable
     * @return java.lang.String
     **/
    private Integer mapToValue(String arg1, HashMap<String, Integer> tempSymbolTable) {
        if (arg1.chars().allMatch(Character::isLetter) || arg1.charAt(0) == 'T'){
            return tempSymbolTable.get(arg1);
        }else if (arg1.chars().allMatch(Character::isDigit)){
            return Integer.parseInt(arg1);
        } else return null;
    }

}

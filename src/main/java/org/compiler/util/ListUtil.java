package org.compiler.util;

import java.util.List;

public class ListUtil {


    /**
     * 数组元素以,分割开
     * @param list
     * @return
     */
    public static String listToString(List<?> list){
        if (list.isEmpty()){
            return "";
        }
        if (list.size() == 1){
            return list.get(0).toString();
        }
        StringBuilder res = new StringBuilder();
        int len = list.size();
        for (int i = 0; i < len - 1; i++){
            res.append(list.get(i)).append(",");
        }
        res.append(list.get(len - 1));
        return res.toString();
    }
}

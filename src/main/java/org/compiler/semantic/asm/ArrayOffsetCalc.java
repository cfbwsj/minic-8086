package org.compiler.semantic.asm;

import java.util.List;

/**
 * 计算数组元素的偏移地址
 * CONSPART不变项，可以先计算出来
 * A[i1,i2,…,ik]
 * ((…(i1n2+i2)n3+i3)…)nk+ik)*w 
 */
public class ArrayOffsetCalc {
    public static int calculateOffset(List<Integer> dimensions, List<Integer> indices, int elementSize) {
        if (dimensions.isEmpty() || dimensions.size() != indices.size()) {
            throw new IllegalArgumentException("数组维数不匹配 " + indices);
        }
        int offset = 0;
        for (int axis = 0; axis < dimensions.size(); axis++) {
            int size = dimensions.get(axis), index = indices.get(axis);
            if (index < 0 || index >= size) throw new IllegalArgumentException("数组下标越界 " + indices);
            offset = Math.addExact(Math.multiplyExact(offset, size), index);
        }
        return Math.multiplyExact(offset, elementSize);
    }

}

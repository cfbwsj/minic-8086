package org.compiler.syntax.entity;


import lombok.Data;

/**
 **/
@Data
public class GoTo {
    private Integer targetStatus; // 目标状态

    public GoTo(Integer targetStatus){
        this.targetStatus = targetStatus;
    }
}

package org.compiler.syntax.entity;

import lombok.Data;

/**
 **/
@Data
public class Action {
    public enum ActionType{
        SHIFT, //移进
        PROTOCOL, // 规约
        ACC, // 接受
        NULL, // 没有行为
    }
    private ActionType actionType;
    private Integer actionIdentifier; // 移进则表示，  规约则表示第几个产生式

    public Action(ActionType type,Integer actionIdentifier){
        this.actionType = type;
        this.actionIdentifier = actionIdentifier;
    }
}

package org.compiler.syntax.entity;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.compiler.token.Word;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Procedure {
    private int step;
    private LinkedList<Integer> statusStack;
    private LinkedList<Word> currentAnalysisStack;
    private Queue<Word> currentRemainingSymbol;
    private String actions;
    private String produceExpression;
    private String action;
    private String go;

    public void setgo(int x){
        go= String.valueOf(x);
    }
    public String getStatusStack()
    {
        return statusStack.toString();
    }
    public String getActions(){return actions;}
    public String getAction(){return action;}
    public String getGo(){return go;}

    public int getStep() {
        return step;
    }

    public String getCurrentAnalysisStack()
    {
        StringBuilder format = new StringBuilder();
        format.append("[");
        for (Word word : currentAnalysisStack) {
            format.append(word.getValue()).append(" ");
        }
        format.append("]");
        return format.toString();
    }

    public String getCurrentRemainingSymbol() {
        StringBuilder format = new StringBuilder();
        format.append("[");
        for (Word word : currentRemainingSymbol) {
            format.append(word.getValue()).append(" ");
        }
        format.append("]");
        return format.toString();
    }

    public String getProduceExpression() {
        return produceExpression;
    }
}

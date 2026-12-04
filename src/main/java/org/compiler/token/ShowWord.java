package org.compiler.token;

import javafx.beans.property.SimpleStringProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class ShowWord {
    private  SimpleStringProperty value = new SimpleStringProperty();
    private  SimpleStringProperty type =  new SimpleStringProperty();
    private  SimpleStringProperty line = new SimpleStringProperty();
    private  SimpleStringProperty isWord = new SimpleStringProperty();

    public void setType(String type) {
        this.type.set(type);
    }

    public String getType() {
        return type.get();
    }

    public void setValue(String value) {
        this.value.set(value);
    }

    public String getValue() {
        return value.get();
    }

    public SimpleStringProperty valueProperty() {
        return value;
    }

    public SimpleStringProperty typeProperty() {
        return type;
    }

    public SimpleStringProperty lineProperty() {
        return line;
    }

    public String getIsWord() {
        return isWord.get();
    }

    public SimpleStringProperty isWordProperty() {
        return isWord;
    }

    public void setIsWord(String isWord) {
        this.isWord.set(isWord);
    }

    public void setLine(String line) {
        this.line.set(line);
    }

    public String getLine() {
        return line.get();
    }

}

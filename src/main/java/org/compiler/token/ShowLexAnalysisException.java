package org.compiler.token;

import javafx.beans.property.SimpleStringProperty;

public class ShowLexAnalysisException {
    private final SimpleStringProperty value = new SimpleStringProperty();
    private final SimpleStringProperty line = new SimpleStringProperty();
    private final SimpleStringProperty info = new SimpleStringProperty();

    public String getValue() {
        return value.get();
    }

    public SimpleStringProperty valueProperty() {
        return value;
    }

    public void setValue(String value) {
        this.value.set(value);
    }

    public String getLine() {
        return line.get();
    }

    public SimpleStringProperty lineProperty() {
        return line;
    }

    public void setLine(String line) {
        this.line.set(line);
    }

    public String getInfo() {
        return info.get();
    }

    public SimpleStringProperty infoProperty() {
        return info;
    }

    public void setInfo(String info) {
        this.info.set(info);
    }
}

package org.compiler.gui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.chart.PieChart;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.compiler.lexanalysis.LexAnalysis;
import org.compiler.lexanalysis.LexResultType;
import org.compiler.token.ShowLexAnalysisException;
import org.compiler.token.ShowWord;

import java.util.ArrayList;
import java.util.List;


/**
 * 词法分析结果展示窗口构造器
 */
public class LexAnalysisResultWindowBuilder {

    /**
     * 以表格形式展示词法分析结果
     */
    public static void buildLexResultByTable(LexAnalysis lexAnalysis, LexResultType type){
        Stage stage = new Stage();
        // 横向盒式
        HBox hBox = new HBox();
        // 垂直盒式
        VBox vbox = new VBox();

        Scene scene = new Scene(hBox,800,600);
        switch (type){
            case ERROR:{
                stage.setTitle("非法的单词信息");
            }break;
            case SUCCESS:{
                try{
                    stage.setTitle("词法分析结果");
                    hBox.setPadding(new Insets(5,5,5,5));
                    vbox.setPadding(new Insets(2,1,2,1));
                    vbox.setSpacing(5);
                    hBox.autosize();
                    TableView<ShowLexAnalysisException> tableView = getShowLexAnalysisExceptionTableView(lexAnalysis);
                    TableView<ShowWord> tableView_S = getShowWordTableView(lexAnalysis);
                    PieChart pieChart = getPieChart(lexAnalysis,hBox);
                    //添加正确列表 -> 垂直盒式
                    vbox.getChildren().add(tableView_S);
                    //添加错误列表 -> 垂直盒式
                    vbox.getChildren().add(tableView);
                    //垂直盒式 -> 横向盒式
                    hBox.getChildren().add(vbox);
                    //图表 -> 横向盒式
                    hBox.getChildren().add(pieChart);
                }catch (RuntimeException e){
                    errorShow("错误",e.toString());
                }
            }break;
        }
        stage.setScene(scene);
        stage.show();
    }

    /**
     * @methodname getShowWordTableView
     *
     * @param lexAnalysis 词法分析类
     * @return javafx.scene.control.TableView<org.compiler.token.ShowWord> 返回封装好的TableView
     * @description 封装成功的分析结果
     **/
    private static TableView<ShowWord> getShowWordTableView(LexAnalysis lexAnalysis) {
        //正确信息添加
        TableView<ShowWord> tableView_S = new TableView<>();
        TableColumn<ShowWord,String> value_S = new TableColumn<>("单词的值");
        TableColumn<ShowWord,String> wordType = new TableColumn<>("单词类型");
        TableColumn<ShowWord,String> line_S = new TableColumn<>("所在行号");
        TableColumn<ShowWord,String> isWord = new TableColumn<>("是否合法");
        value_S.setCellValueFactory((data_S) -> data_S.getValue().valueProperty());
        wordType.setCellValueFactory((data_S) -> data_S.getValue().typeProperty());
        line_S.setCellValueFactory(data_S -> data_S.getValue().lineProperty());
        isWord.setCellValueFactory(data_S->data_S.getValue().isWordProperty());
        List<ShowWord> data_S = new ArrayList<>();
        lexAnalysis.getAnalysisResult().forEach((word -> {
            ShowWord showWord = new ShowWord();
            showWord.setValue(word.getValue());
            showWord.setType(word.getType());
            showWord.setLine(word.getLine() + "");
            showWord.setIsWord("true");
            data_S.add(showWord);
        }));
        tableView_S.setItems(FXCollections.observableArrayList(data_S));
        tableView_S.getColumns().addAll(value_S,wordType,line_S,isWord);
        return tableView_S;
    }

    /**
     * @methodname getShowLexAnalysisExceptionTableView
     *
     * @param lexAnalysis 词法分析类
     * @return TableView<ShowLexAnalysisException> 返回封装好的TableView
     * @description 返回错误的分析结果
     **/
    private static TableView<ShowLexAnalysisException> getShowLexAnalysisExceptionTableView(LexAnalysis lexAnalysis) {
        //错误信息添加
        TableView<ShowLexAnalysisException> tableView = new TableView<>();
        TableColumn<ShowLexAnalysisException, String> value = new TableColumn<>("单词的值");
        TableColumn<ShowLexAnalysisException, String> line = new TableColumn<>("发生错误的行号");
        TableColumn<ShowLexAnalysisException, String> errorInfo = new TableColumn<>("错误信息");
        value.setCellValueFactory(data -> data.getValue().valueProperty());
        line.setCellValueFactory(data -> data.getValue().lineProperty());
        errorInfo.setCellValueFactory(data -> data.getValue().infoProperty());
        List<ShowLexAnalysisException> data = new ArrayList<>(lexAnalysis.getExceptions().size());
        lexAnalysis.getExceptions().forEach((error) -> {
            ShowLexAnalysisException e = new ShowLexAnalysisException();
            e.setValue(error.getWord().getValue());
            e.setLine(error.getLine() + "");
            e.setInfo(error.getInfo());
            data.add(e);
        });
        tableView.setItems(FXCollections.observableArrayList(data));
        tableView.getColumns().addAll(value, line, errorInfo);
        return tableView;
    }


    /**
     * 图表形式显示词法分析相关信息
     */
    private static PieChart getPieChart(LexAnalysis lexAnalysis, HBox layout) {
        // 个性化图标样式
        try {
            layout.getStylesheets().add(LexAnalysisResultWindowBuilder.class.getResource("/css/chart.css").toExternalForm());
        }catch (RuntimeException e){
            System.out.println("读取样式文件异常!!!");
        }
        int success = lexAnalysis.getAnalysisResult().size();
        int error = lexAnalysis.getExceptions().size();
        PieChart.Data data_success = new PieChart.Data(String.format("识别成功的单词(%d)个",success), success);
        PieChart.Data data_error = new PieChart.Data(String.format("识别错误的单词(%d)个",error), error);
        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList(
                data_success,
                data_error
        );
        return new PieChart(chartData);
    }

    /**
     * @methodname alertShow
     *
     * @param info 警告信息
     * @return void
     * @description 警告弹窗
     **/
    public static void alertShow(String info){
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("警告");
        alert.setHeaderText(info);
        alert.showAndWait();
    }

    /**
     * @methodname errorShow
     *
     * @param info 错误信息
     * @return void
     * @description 错误弹窗
     **/
    public static void errorShow(String info,String content){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("错误");
        alert.setHeaderText(info);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

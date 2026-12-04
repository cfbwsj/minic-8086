package org.compiler.gui;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.web.HTMLEditor;
import javafx.stage.FileChooser;
import javafx.stage.Popup;
import javafx.stage.Stage;
import lombok.NonNull;
import org.compiler.lexanalysis.LexAnalysis;
import org.compiler.lexanalysis.LexResultType;
import org.compiler.util.IOUtil;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * 主界面
 */
public class MainApplication extends Application {
    private static final double SCENE_WIDTH_SIZE = 600; // 界面width
    private static final double SCENE_HEIGHT_SIZE = 450;// 界面height
    private static final String GUI_TITLE = "c语言编译器"; // 界面标题
    private Button selectFile;
    private TextField fileNameShowArea;
    private static File program; // 源程序文件
    private static TextArea codeShow;// 代码show
    private Button lexAnalysis;
    private static List<String> sourceCodeContent;// 源程序内容
    @Override
    public void start(Stage primaryStage) throws Exception {
        // 网络布局
        GridPane gridPane = new GridPane();
        setGridPaneValue(gridPane);
        Scene scene = new Scene(gridPane,SCENE_WIDTH_SIZE,SCENE_HEIGHT_SIZE); // 屏幕
        addComponents(gridPane,primaryStage);
        // show
        primaryStage.setTitle(GUI_TITLE);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * 界面添加组件
     * @param gridPane
     */
    private void addComponents(GridPane gridPane,Stage primaryStage) {
        HBox hBox = new HBox();
        gridPane.add(hBox,0,0);
        // 选择区组件
        fileNameShowArea = new TextField();
        fileNameShowArea.setMaxWidth(SCENE_WIDTH_SIZE / 2);
        fileNameShowArea.setMinWidth(SCENE_WIDTH_SIZE / 2);
        fileNameShowArea.setEditable(false);
        Label label = new Label("选择的文件名");
        selectFile = new Button("选择程序");
        Button sure = new Button("确定");
        // 展示区组件
        codeShow = new TextArea();
        gridPane.add(codeShow,0,1);
        codeShow.setMinHeight(SCENE_HEIGHT_SIZE * (3.0 / 4));
        codeShow.setMaxHeight(SCENE_HEIGHT_SIZE * (3.0 / 4));
        codeShow.setEditable(false);

        // function area
        HBox f_area = new HBox();
        f_area.setSpacing(20);
        gridPane.add(f_area,0,3);
        lexAnalysis = new Button("词法分析");
        lexAnalysis.setOnAction(new LexAnalysisEvent());



        // 添加组件到HBox
        f_area.getChildren().add(lexAnalysis);
        // 事件action
        selectFileClickEvent(selectFile,primaryStage);
        sure.setOnAction((event -> {
            if (Objects.isNull(program)){
                Alert alert = buildAlert(Alert.AlertType.ERROR, "请先选择文件!!!");
                alert.showAndWait();
            }else{
                List<String> code;
                try {
                    code = IOUtil.readFile(program.getPath(), StandardCharsets.UTF_8);
                } catch (java.io.UncheckedIOException error) {
                    sourceCodeContent = null;
                    codeShow.clear();
                    buildAlert(Alert.AlertType.ERROR, error.getMessage()).showAndWait();
                    return;
                }
                sourceCodeContent = code;
                StringBuilder res = new StringBuilder("");
                code.forEach((e)->{
                    res.append(e);
                    res.append("\n");
                });
                codeShow.setText(res.toString());
            }
        }));
        hBox.getChildren().addAll(label, fileNameShowArea, selectFile,sure);
        hBox.setSpacing(10);
    }

    /**
     * 选择文件按钮点击事件
     * @param selectFile
     */
    private void selectFileClickEvent(@NonNull Button selectFile,@NonNull Stage stage) {
        selectFile.setOnAction((event -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("选择要编译的程序");

            // 设置默认打开的路径
            try {
                fileChooser.setInitialDirectory(new File(new File("").getCanonicalPath()));
            } catch (IOException e) {
                e.printStackTrace();
            }

            File file = fileChooser.showOpenDialog(stage);
            // 已经有被选择的文件
            if (file != null){
                fileIsAvailable(file,stage);
            }
        }));
    }

    /**
     * 检测选择的文件是否符合要求
     * @param file
     */
    private void fileIsAvailable(@NonNull File file,Stage stage) {
        String path = file.getPath(); // 文件的绝对路径
        String name = file.getName(); // 文件名
        int index = name.lastIndexOf(".");
        // 不是c源程序
        if (index == -1 || !name.substring(index + 1).equals("c")){
            System.out.println(file);
            Alert alert = buildAlert(Alert.AlertType.ERROR, "请选择C语言源程序,谢谢!!!");
            alert.showAndWait();
        }
        // 是c程序
        else{
            program = file;
            sourceCodeContent = null;
            codeShow.clear();
            fileNameShowArea.setText(path);
        }

    }

    /**
     * 设置布局属性
     * @param gridPane
     */
    private void setGridPaneValue(GridPane gridPane) {
        if (Objects.isNull(gridPane)){
            return;
        }
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(0,10,0,10));
    }

    /**
     * 定制化弹窗
     * @param alertType
     * @param contentText
     * @return
     */
    public static Alert buildAlert(Alert.AlertType alertType,String contentText){
        Alert alert = new Alert(alertType,contentText);
        alert.setHeaderText(null);
        if (alertType == Alert.AlertType.ERROR){
            alert.setTitle("error");
        }
        return alert;
    }
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * 词法分析按钮处理事件
     */
    private static class LexAnalysisEvent implements EventHandler<ActionEvent> {
        @Override
        public void handle(ActionEvent actionEvent) {
            if (Objects.isNull(sourceCodeContent) || sourceCodeContent.size() == 0){
                LexAnalysisResultWindowBuilder.alertShow("检测不到源代码文件");
                return;
            }
            LexAnalysis lexAnalysis = new LexAnalysis();
            lexAnalysis.analysis(sourceCodeContent);
            // 分析结果窗口show
            if (!lexAnalysis.getAnalysisResult().isEmpty() || !lexAnalysis.getExceptions().isEmpty()){
                LexAnalysisResultWindowBuilder.buildLexResultByTable(lexAnalysis, LexResultType.SUCCESS);
            }
        }
    }
}

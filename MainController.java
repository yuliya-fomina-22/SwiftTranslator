import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import java.nio.charset.StandardCharsets;

public class MainController {

    private static final String FILE_NAME = "test4.txt";
    private SwiftLexer analyzer = new SwiftLexer();

    @FXML private Button buttonLexAnalyze;
    @FXML private Button buttonSintAnalyze;
    @FXML private Button buttonGenerate;
    @FXML private TextArea sourceArea;
    @FXML private TextArea messageArea;
    @FXML private TextArea bytecodeArea;

    @FXML
    private TableView<String> tokenTable;

    @FXML
    private TableColumn<String, String> numberColumn;

    @FXML
    private TableColumn<String, String> lexemeColumn;

    @FXML
    private TableColumn<String, String> typeColumn;

    @FXML
    private TableColumn<String, String> classColumn;

    @FXML
    private TableColumn<String, String> indexColumn;




    @FXML
    public void initialize() {
        buttonGenerate.setDisable(true);
        numberColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().split(";")[0]));

        lexemeColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().split(";")[1]));

        typeColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().split(";")[2]));


        indexColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().split(";")[3]));

    }

    private void fillTokenTable(List<Token> tokens) {

        tokenTable.getItems().clear();

        for (int i = 0; i < tokens.size(); i++) {

            Token t = tokens.get(i);

            String row = i + ";" +
                    t.value + ";" +
                    t.token + ";" +
                    t.index;

            tokenTable.getItems().add(row);
        }
    }

    @FXML
    private void lexAnalyze(ActionEvent event){
        buttonGenerate.setDisable(true);
        List<String> input = sourceArea.getText().lines().toList();
        analyzer.analyzer(input);
//        fillTokenTable(SwiftLexer.tokensTable);
        fillTokenTable(analyzer.getTokensTable());
        messageArea.clear();
        bytecodeArea.clear();
//        StringBuilder sb = new StringBuilder();
//        sb.append("-----ЛЕКСЕМЫ----\n");
//        analyzer.getLexicalTable().forEach(line -> sb.append(line).append('\n'));
//        sb.append("-----ТОКЕНЫ-----\n");
//        analyzer.getTokenTable().forEach(line -> sb.append(line).append('\n'));
////        resultArea.setText(sb.toString());
    }
    @FXML
    private void sintAnalyze(ActionEvent event){
        buttonGenerate.setDisable(true);
        List<String> input = sourceArea.getText().lines().toList();
        analyzer.analyzer(input);
//        fillTokenTable(SwiftLexer.tokensTable);
        fillTokenTable(analyzer.getTokensTable());

        SyntaxLL sintAnaliz = new SyntaxLL(
                SwiftLexer.tokensTable,
                SwiftLexer.getIdentifiers()
        );
        String result = sintAnaliz.result();
        messageArea.setText(result);
        bytecodeArea.clear();
        if (result.contains("Синтаксический анализ завершён успешно")) {
            buttonGenerate.setDisable(false);
        }
//        sintAnaliz = new SyntaxLL(SwiftLexer.tokensTable, SwiftLexer.getIdentifiers());
//        resultArea.setText(sintAnaliz.result());
    }

    @FXML
    private void openFile(ActionEvent event){
        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Открыть исходный файл");

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter(
                        "Файлы исходного кода", "*.txt", "*.swift"
                ),
                new FileChooser.ExtensionFilter(
                        "Все файлы", "*.*"
                )
        );

        Stage stage = (Stage) sourceArea.getScene().getWindow();

        File file = fileChooser.showOpenDialog(stage);

        if (file == null) {
            return;
        }

        try {
            String source = Files.readString(
                    file.toPath(),
                    StandardCharsets.UTF_8
            );
//            tokenTable.getItems().clear();
//            sourceArea.clear();
//            bytecodeArea.clear();
//            messageArea.clear();
            sourceArea.setText(source);
            clearOutput();


        } catch (IOException e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка загрузки");
            alert.setHeaderText("Не удалось открыть файл");
            alert.setContentText(e.getMessage());
        }
    }

    @FXML
    private void openFileY(ActionEvent event){
        File file = new File(FILE_NAME);
        try {
            String content = Files.readString(file.toPath());
            sourceArea.setText(content);
            clearOutput();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void generate(ActionEvent event){
        File file2 = new File("resultGen.txt");
        try {
            String content = Files.readString(file2.toPath());
            bytecodeArea.setText(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void clearOutput() {
        tokenTable.getItems().clear();
        messageArea.clear();
        bytecodeArea.clear();
        buttonGenerate.setDisable(true);
    }



    @FXML
    private void exit(ActionEvent event){
        Platform.exit();

    }
}
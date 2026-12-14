package application;

import java.util.Hashtable;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {
    private final Hashtable<Integer, String> runResults = new Hashtable<>();

    @Override
    public void start(Stage stage) {
        Spinner<Integer> minSpinner = new Spinner<>(0, 100, 1);
        Spinner<Integer> maxSpinner = new Spinner<>(0, 100, 42);
        Spinner<Integer> qtySpinner = new Spinner<>(1, 100, 6);

        String labelStyle = "-fx-text-fill: #000080; -fx-font-weight: bold;";
        Label minLbl = new Label("Minumum number:");
        Label maxLbl = new Label("Maximum number:");
        Label qtyLbl = new Label("Quantity of balls:");
        minLbl.setStyle(labelStyle);
        maxLbl.setStyle(labelStyle);
        qtyLbl.setStyle(labelStyle);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));
        grid.addRow(0, minLbl, minSpinner);
        grid.addRow(1, maxLbl, maxSpinner);
        grid.addRow(2, qtyLbl, qtySpinner);

        TitledPane quickPickBox = new TitledPane("Quick Pick Lotto:", grid);
        quickPickBox.setCollapsible(false);

        Button generateBtn = new Button("Generate Lotto Numbers");
        Label resultTitle = new Label("Your lotto numbers are:");
        Label lastLineResult = new Label("");
        lastLineResult.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        generateBtn.setOnAction(e -> {
            int min = minSpinner.getValue();
            int max = maxSpinner.getValue();
            int qty = qtySpinner.getValue();
            int totalRuns = 5;

            if (min < 0 || max > 100 || min >= max || qty > (max - min + 1)) {
                lastLineResult.setText("Invalid range (0-100) or quantity!");
                return;
            }

            generateBtn.setDisable(true);
            runResults.clear();
            AtomicInteger completed = new AtomicInteger(0);

            for (int run = 1; run <= totalRuns; run++) {
                final int runId = run;
                Thread worker = new Thread(() -> {
                    List<Integer> picks = RandomNums.generateLottoNumbers(qty, min, max);
                    String formatted = picks.stream()
                            .map(String::valueOf)
                            .collect(Collectors.joining(", "));

                    runResults.put(runId, formatted);

                    String dbStatus = "saved";
                    try {
                        LottoDao.saveRun(runId, min, max, qty, formatted);
                    } catch (Exception ex) {
                        dbStatus = "DB error: " + ex.getMessage();
                    }

                    System.out.println("Run " + runId + ": " + formatted + " (" + dbStatus + ")");

                    Platform.runLater(() -> {
                        if (completed.incrementAndGet() == totalRuns) {
                            lastLineResult.setText(runResults.get(totalRuns));
                            generateBtn.setDisable(false);
                        }
                    });
                }, "lotto-run-" + runId);

                worker.setDaemon(true);
                worker.start();
            }
        });

        VBox resultBox = new VBox(4, resultTitle, lastLineResult);
        resultBox.setAlignment(Pos.CENTER);

        VBox root = new VBox(18, quickPickBox, generateBtn, resultBox);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(15));

        stage.setTitle("Quick Pick Lotto");
        stage.setScene(new Scene(root, 520, 300));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

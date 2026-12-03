package edu.utsa.cs3443.mealmarker;

import javafx.application.Application;
import javafx.application.ColorScheme;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.HeaderDragType;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public class MealMarkerApplication extends Application {
    private static void loadBrandFonts() {
        String[] fontPaths = {
                "/fonts/Arsenal-Regular.ttf",
                "/fonts/Arsenal-Bold.ttf",
                "/fonts/LibreFranklin-Regular.ttf",
                "/fonts/LibreFranklin-Medium.ttf",
                "/fonts/LibreFranklin-SemiBold.ttf",
                "/fonts/LibreFranklin-Bold.ttf"
        };
        for (String path : fontPaths) {
            try (InputStream is = MealMarkerApplication.class.getResourceAsStream(path)) {
                if (is != null) {
                    Font.loadFont(is, 14);
                }
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * Swaps the active center view while preserving the custom JavaFX 27 HeaderBar shell.
     */
    public static void setRootView(Stage stage, Parent view) {
        if (stage == null || stage.getScene() == null || view == null) {
            return;
        }
        Scene scene = stage.getScene();
        if (scene.getRoot() instanceof BorderPane shell && shell.getTop() instanceof HeaderBar) {
            shell.setCenter(view);
        } else {
            scene.setRoot(view);
        }
    }

    private static HeaderBar createHeaderBar() {
        SVGPath markIcon = new SVGPath();
        markIcon.setContent("M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2M7 2v20M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3Zm0 0v7");
        markIcon.setStroke(Color.WHITE);
        markIcon.setFill(Color.TRANSPARENT);
        markIcon.setStrokeWidth(2.0);
        markIcon.setScaleX(0.58);
        markIcon.setScaleY(0.58);

        StackPane badge = new StackPane(markIcon);
        badge.getStyleClass().add("app-header-badge");

        Label brandTitle = new Label("Meal Marker");
        brandTitle.getStyleClass().add("app-header-title");

        HBox leftBrand = new HBox(8, badge, brandTitle);
        leftBrand.setAlignment(Pos.CENTER_LEFT);
        leftBrand.getStyleClass().add("app-header-left");
        HeaderBar.setAlignment(leftBrand, Pos.CENTER_LEFT);
        HeaderBar.setDragType(leftBrand, HeaderDragType.DRAGGABLE_SUBTREE);

        Label centerLabel = new Label("UTSA Campus Meal Planner");
        centerLabel.getStyleClass().add("app-header-center-pill");
        HeaderBar.setAlignment(centerLabel, Pos.CENTER);
        HeaderBar.setDragType(centerLabel, HeaderDragType.DRAGGABLE_SUBTREE);

        HeaderBar headerBar = new HeaderBar();
        headerBar.getStyleClass().add("app-header-bar");
        headerBar.setLeft(leftBrand);
        headerBar.setCenter(centerLabel);
        return headerBar;
    }

    @Override
    public void start(Stage stage) throws IOException {
        loadBrandFonts();
        stage.initStyle(StageStyle.EXTENDED);
        HeaderBar.setSystemColorScheme(stage, ColorScheme.DARK);

        FXMLLoader fxmlLoader = new FXMLLoader(MealMarkerApplication.class.getResource("login-view.fxml"));
        Parent initialView = fxmlLoader.load();

        BorderPane shell = new BorderPane();
        shell.getStyleClass().add("app-shell");
        shell.setTop(createHeaderBar());
        shell.setCenter(initialView);

        Scene scene = new Scene(shell, 1280, 836);
        scene.setFill(Color.web("#032044"));
        scene.getStylesheets().add(Objects.requireNonNull(
                MealMarkerApplication.class.getResource("styles.css")).toExternalForm());

        stage.setTitle("Meal Marker");
        stage.setMinWidth(1024);
        stage.setMinHeight(736);
        stage.setScene(scene);
        stage.show();
    }
}

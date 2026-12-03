package edu.utsa.cs3443.mealmarker;

import javafx.application.Application;
import javafx.application.ColorScheme;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.HeaderDragType;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public class MealMarkerApplication extends Application {
    private static Image shieldImage;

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

    private static Image getShieldImage() {
        if (shieldImage == null) {
            try (InputStream is = MealMarkerApplication.class.getResourceAsStream("/images/utsa-shield.png")) {
                if (is != null) {
                    shieldImage = new Image(is);
                }
            } catch (IOException ignored) {
            }
        }
        return shieldImage;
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

    /**
     * Displays a modal information pop-up styled with the UTSA Midnight HeaderBar and shield branding.
     */
    public static void showAlert(Window owner, String title, String message) {
        showDialog(owner, title, message, false);
    }

    /**
     * Displays a modal confirmation pop-up styled with the UTSA Midnight HeaderBar and shield branding.
     */
    public static boolean showConfirmation(Window owner, String title, String message) {
        return showDialog(owner, title, message, true);
    }

    private static boolean showDialog(Window owner, String title, String message, boolean confirmation) {
        loadBrandFonts();
        Stage dialog = new Stage(StageStyle.EXTENDED);
        HeaderBar.setSystemColorScheme(dialog, ColorScheme.DARK);
        if (owner != null) {
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
        } else {
            dialog.initModality(Modality.APPLICATION_MODAL);
        }
        dialog.setTitle(title != null ? title : "Meal Marker");
        dialog.setResizable(false);

        Image shield = getShieldImage();
        if (shield != null) {
            dialog.getIcons().add(shield);
        }

        HBox headerLeft = new HBox(8);
        headerLeft.setAlignment(Pos.CENTER_LEFT);
        headerLeft.getStyleClass().add("app-header-left");
        if (shield != null) {
            ImageView headerLogo = new ImageView(shield);
            headerLogo.setFitWidth(18);
            headerLogo.setFitHeight(18);
            headerLogo.setPreserveRatio(true);
            headerLeft.getChildren().add(headerLogo);
        }
        Label headerTitle = new Label(title != null ? title : "Meal Marker");
        headerTitle.getStyleClass().add("app-dialog-header-title");
        headerLeft.getChildren().add(headerTitle);
        HeaderBar.setAlignment(headerLeft, Pos.CENTER_LEFT);
        HeaderBar.setDragType(headerLeft, HeaderDragType.DRAGGABLE_SUBTREE);

        HeaderBar headerBar = new HeaderBar();
        headerBar.getStyleClass().add("app-header-bar");
        headerBar.setLeft(headerLeft);

        HBox contentRow = new HBox(16);
        contentRow.setAlignment(Pos.CENTER_LEFT);
        if (shield != null) {
            ImageView bodyShield = new ImageView(shield);
            bodyShield.setFitWidth(46);
            bodyShield.setFitHeight(46);
            bodyShield.setPreserveRatio(true);
            contentRow.getChildren().add(bodyShield);
        }
        Label messageLabel = new Label(message != null ? message : "");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(330);
        messageLabel.setMinHeight(Region.USE_PREF_SIZE);
        messageLabel.getStyleClass().add("app-dialog-message");
        contentRow.getChildren().add(messageLabel);

        final boolean[] accepted = {false};
        HBox buttonRow = new HBox(10);
        buttonRow.setAlignment(Pos.CENTER_RIGHT);
        if (confirmation) {
            Button cancelBtn = new Button("Cancel");
            cancelBtn.getStyleClass().add("btn-secondary-outline");
            cancelBtn.setCancelButton(true);
            cancelBtn.setOnAction(e -> dialog.close());

            Button confirmBtn = new Button("Confirm");
            confirmBtn.getStyleClass().add("btn-orange-primary");
            confirmBtn.setDefaultButton(true);
            confirmBtn.setOnAction(e -> {
                accepted[0] = true;
                dialog.close();
            });
            buttonRow.getChildren().addAll(cancelBtn, confirmBtn);
        } else {
            Button okBtn = new Button("OK");
            okBtn.getStyleClass().add("btn-orange-primary");
            okBtn.setMinWidth(84);
            okBtn.setDefaultButton(true);
            okBtn.setCancelButton(true);
            okBtn.setOnAction(e -> {
                accepted[0] = true;
                dialog.close();
            });
            buttonRow.getChildren().add(okBtn);
        }

        VBox body = new VBox(20, contentRow, buttonRow);
        body.getStyleClass().add("app-dialog-body");
        body.setPadding(new Insets(20, 24, 18, 24));

        BorderPane shell = new BorderPane();
        shell.getStyleClass().add("app-shell");
        shell.setTop(headerBar);
        shell.setCenter(body);

        Scene scene = new Scene(shell);
        scene.setFill(Color.web("#032044"));
        scene.getStylesheets().add(Objects.requireNonNull(
                MealMarkerApplication.class.getResource("styles.css")).toExternalForm());

        dialog.setScene(scene);
        dialog.sizeToScene();
        if (owner != null) {
            dialog.setOnShown(e -> {
                dialog.setX(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2.0);
                dialog.setY(owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2.0);
            });
        }
        dialog.showAndWait();
        return accepted[0];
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

        Image shield = getShieldImage();
        if (shield != null) {
            stage.getIcons().add(shield);
        }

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

package com.mycompany.testdevelocidad;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinUser;


public class App extends Application {

    private TacometroGauge gaugePing;
    private TacometroGauge gaugeDescarga;
    private TacometroGauge gaugeSubida;
    private StackPane root;
    private final Label lblCalidad = new Label("● VERIFICANDO...");
    private final Button btnMedir = new Button("Medir");
    private final Label lblCerrar = new Label("✕");

    private final SpeedTestEngine engine = new SpeedTestEngine();
    private volatile boolean ejecutando = true;
    private volatile boolean midiendoVelocidad = false;
    private volatile double ultimaDescargaMbps = -1;
    private double xOffset = 0;
    private double yOffset = 0;

    @Override
    public void start(Stage stage) {
        double diametroGadget = 300.0;
        double cx = diametroGadget / 2.0;

        double dGrande = 160.0;
        double dPequeno = 115.0;

        gaugeDescarga = new TacometroGauge("DESCARGA", "Mbps", 200, Color.web("#22c55e"), dGrande);
        gaugePing = new TacometroGauge("PING", "ms", 200, Color.web("#38bdf8"), dPequeno);
        gaugeSubida = new TacometroGauge("SUBIDA", "Mbps", 200, Color.web("#ef4444"), dPequeno);

        double baseC = 150.0;
        double altura = 85.0;

        double topCentroX = cx;
        double topCentroY = 100.0;

        double baseCentroY = topCentroY + altura;
        double leftCentroX = cx - (baseC / 2.0);
        double rightCentroX = cx + (baseC / 2.0);

        gaugeDescarga.setLayoutX(topCentroX - dGrande / 2.0);
        gaugeDescarga.setLayoutY(topCentroY - dGrande / 2.0);

        gaugePing.setLayoutX(leftCentroX - dPequeno / 2.0);
        gaugePing.setLayoutY(baseCentroY - dPequeno / 2.0);

        gaugeSubida.setLayoutX(rightCentroX - dPequeno / 2.0);
        gaugeSubida.setLayoutY(baseCentroY - dPequeno / 2.0);

        btnMedir.setStyle("-fx-background-color: #1e293b; -fx-text-fill: #e2e8f0; "
                + "-fx-font-family: 'Segoe UI'; -fx-font-size: 11px; -fx-font-weight: bold; "
                + "-fx-border-color: #38bdf8; -fx-border-radius: 10; -fx-background-radius: 10; "
                + "-fx-padding: 3 16; -fx-cursor: hand;");
        btnMedir.setDisable(true);
        btnMedir.setOnAction(e -> ejecutarTestVelocidad());

        lblCalidad.setStyle(estiloBadge("#94a3b8", "rgba(15, 23, 42, 0.75)"));

        VBox cajaInferior = new VBox(5, btnMedir, lblCalidad);
        cajaInferior.setAlignment(Pos.CENTER);
        cajaInferior.setPrefWidth(185);
        cajaInferior.setLayoutX(cx - 92.5);
        cajaInferior.setLayoutY(baseCentroY + 30);

        lblCerrar.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 4;");
        lblCerrar.setLayoutX(cx + 88);
        lblCerrar.setLayoutY(36);
        lblCerrar.setOnMouseClicked(e -> {
            ejecutando = false;
            Platform.exit();
            System.exit(0);
        });

        Pane capaElementos = new Pane(gaugePing, gaugeSubida, gaugeDescarga, cajaInferior, lblCerrar);
        capaElementos.setPrefSize(diametroGadget, diametroGadget);

        root = new StackPane(capaElementos);
        root.setPrefSize(diametroGadget, diametroGadget);
        root.setMinSize(diametroGadget, diametroGadget);
        root.setMaxSize(diametroGadget, diametroGadget);
        aplicarFondoConexion(null);

        Circle clipCircular = new Circle(cx, cx, cx);
        root.setClip(clipCircular);

        root.setOnMousePressed(e -> {
            xOffset = e.getSceneX();
            yOffset = e.getSceneY();
        });
        root.setOnMouseDragged(e -> {
            stage.setX(e.getScreenX() - xOffset);
            stage.setY(e.getScreenY() - yOffset);
        });

         // Ventana auxiliar invisible para ocultar el ícono en la barra de tareas
        stage.initStyle(StageStyle.TRANSPARENT);
        Scene scene = new Scene(root, diametroGadget, diametroGadget);
        scene.setFill(Color.TRANSPARENT);

        stage.setTitle("Gadget Velocidad");
        stage.setScene(scene);
        stage.show();

        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            ocultarIconoBarraTareas("Gadget Velocidad");
        }

        iniciarVigilantePing();

    }

        private void ocultarIconoBarraTareas(String tituloVentana) {
        HWND hwnd = User32.INSTANCE.FindWindow(null, tituloVentana);
        if (hwnd != null) {
            int WS_EX_TOOLWINDOW = 0x00000080;
            int WS_EX_APPWINDOW = 0x00040000;
            int exStyle = User32.INSTANCE.GetWindowLong(hwnd, WinUser.GWL_EXSTYLE);
            exStyle = (exStyle | WS_EX_TOOLWINDOW) & ~WS_EX_APPWINDOW;
            User32.INSTANCE.SetWindowLong(hwnd, WinUser.GWL_EXSTYLE, exStyle);
        }
    }


    private void aplicarFondoConexion(Boolean conectado) {
        String colorFondo;
        String colorBorde;
        if (conectado == null) {
            colorFondo = "rgba(7, 9, 13, 0.78)";
            colorBorde = "rgba(56, 189, 248, 0.45)";
        } else if (conectado) {
            colorFondo = "rgba(16, 185, 129, 0.28)";
            colorBorde = "rgba(34, 197, 94, 0.65)";
        } else {
            colorFondo = "rgba(239, 68, 68, 0.30)";
            colorBorde = "rgba(239, 68, 68, 0.70)";
        }
        root.setStyle("-fx-background-color: " + colorFondo + "; "
                + "-fx-background-radius: 50%; "
                + "-fx-border-color: " + colorBorde + "; "
                + "-fx-border-radius: 50%; -fx-border-width: 2;");
    }

    private void iniciarVigilantePing() {
        Thread hiloPing = new Thread(() -> {
            boolean estabaDesconectado = true;
            while (ejecutando) {
                long ping = engine.medirPing("1.1.1.1", 443);
                if (ping >= 0) {
                    boolean reconectado = estabaDesconectado;
                    estabaDesconectado = false;

                    Platform.runLater(() -> {
                        aplicarFondoConexion(true);
                        gaugePing.setValor(ping);
                        if (!midiendoVelocidad) {
                            btnMedir.setDisable(false);
                            actualizarEstadoCalidad(ping, ultimaDescargaMbps);
                        }
                    });

                    if (reconectado) {
                        Platform.runLater(this::ejecutarTestVelocidad);
                    }
                } else {
                    estabaDesconectado = true;
                    ultimaDescargaMbps = -1;
                    Platform.runLater(() -> {
                        aplicarFondoConexion(false);
                        btnMedir.setDisable(true);
                        actualizarEstadoCalidad(-1, -1);
                    });
                }
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ignored) {
                    break;
                }
            }
        });
        hiloPing.setDaemon(true);
        hiloPing.start();
    }

    private void ejecutarTestVelocidad() {
        if (midiendoVelocidad) return;
        midiendoVelocidad = true;
        btnMedir.setDisable(true);
        btnMedir.setText("Midiendo...");
        gaugeDescarga.setValor(0);
        gaugeSubida.setValor(0);

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                long ping = engine.medirPing("1.1.1.1", 443);
                Platform.runLater(() -> gaugePing.setValor(ping));

                double down = engine.medirDescarga("https://speed.cloudflare.com/__down?bytes=3000000");
                ultimaDescargaMbps = down;
                Platform.runLater(() -> {
                    gaugeDescarga.setValor(down);
                    actualizarEstadoCalidad(ping, down);
                });

                double up = engine.medirSubida("https://speed.cloudflare.com/__up", 1);
                Platform.runLater(() -> gaugeSubida.setValor(up));
                return null;
            }
        };

        task.setOnSucceeded(e -> finalizarMedicion());
        task.setOnFailed(e -> {
            ultimaDescargaMbps = -1;
            actualizarEstadoCalidad(-1, -1);
            finalizarMedicion();
        });

        Thread hilo = new Thread(task);
        hilo.setDaemon(true);
        hilo.start();
    }

    private void finalizarMedicion() {
        midiendoVelocidad = false;
        btnMedir.setText("Medir");
        btnMedir.setDisable(false);
    }

    private void actualizarEstadoCalidad(long ping, double descargaMbps) {
        if (ping < 0) {
            aplicarFondoConexion(false);
            lblCalidad.setText("● SIN CONEXIÓN");
            lblCalidad.setStyle(estiloBadge("#ef4444", "rgba(15, 23, 42, 0.80)"));
            gaugePing.setValor(0);
            gaugeDescarga.setValor(0);
            gaugeSubida.setValor(0);
            return;
        }

        if (descargaMbps < 0) {
            if (ping <= 50) {
                lblCalidad.setText("● CONECTADO (PING ÓPTIMO)");
                lblCalidad.setStyle(estiloBadge("#38bdf8", "rgba(15, 23, 42, 0.80)"));
            } else {
                lblCalidad.setText("● CONECTADO (PING ALTO)");
                lblCalidad.setStyle(estiloBadge("#f59e0b", "rgba(15, 23, 42, 0.80)"));
            }
            return;
        }

        if (descargaMbps >= 80 && ping <= 45) {
            lblCalidad.setText("● VELOCIDAD EXCELENTE");
            lblCalidad.setStyle(estiloBadge("#38bdf8", "rgba(15, 23, 42, 0.80)"));
        } else if (descargaMbps >= 35 && ping <= 80) {
            lblCalidad.setText("● VELOCIDAD BUENA");
            lblCalidad.setStyle(estiloBadge("#22c55e", "rgba(15, 23, 42, 0.80)"));
        } else if (descargaMbps >= 10 && ping <= 150) {
            lblCalidad.setText("● VELOCIDAD REGULAR");
            lblCalidad.setStyle(estiloBadge("#f59e0b", "rgba(15, 23, 42, 0.80)"));
        } else {
            lblCalidad.setText("● VELOCIDAD MALA");
            lblCalidad.setStyle(estiloBadge("#ef4444", "rgba(15, 23, 42, 0.80)"));
        }
    }

    private String estiloBadge(String colorTexto, String colorFondo) {
        return "-fx-font-family: 'Consolas'; -fx-font-size: 10px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + colorTexto + "; -fx-padding: 3 10; -fx-background-radius: 10; "
                + "-fx-background-color: " + colorFondo + ";";
    }

    public static void main(String[] args) {
        launch();
    }
     
}

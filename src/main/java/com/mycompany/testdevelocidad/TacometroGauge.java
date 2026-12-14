package com.mycompany.testdevelocidad;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class TacometroGauge extends StackPane {

    private final Canvas canvas;
    private final String titulo;
    private final String unidad;
    private final double maxValor;
    private final Color colorAcento;

    private double valorObjetivo = 0;
    private double valorActual = 0;

    public TacometroGauge(String titulo, String unidad, double maxValor, Color colorAcento, double diametro) {
        this.titulo = titulo;
        this.unidad = unidad;
        this.maxValor = maxValor;
        this.colorAcento = colorAcento;
        this.canvas = new Canvas(diametro, diametro);
        getChildren().add(canvas);

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (Math.abs(valorObjetivo - valorActual) > 0.05) {
                    valorActual += (valorObjetivo - valorActual) * 0.14;
                    dibujar();
                }
            }
        };
        timer.start();
        dibujar();
    }

    public void setValor(double valor) {
        this.valorObjetivo = Math.max(0, valor);
        dibujar();
    }

    private void dibujar() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        gc.clearRect(0, 0, w, h);

        double cx = w / 2.0;
        double cy = h / 2.0;
        double radio = (Math.min(w, h) / 2.0) - 6;

        // 1. Fondo circular oscuro + bisel metálico estilo instrumento
        gc.setFill(Color.web("#090d14"));
        gc.fillOval(cx - radio, cy - radio, radio * 2, radio * 2);

        gc.setStroke(Color.web("#334155"));
        gc.setLineWidth(3.5);
        gc.strokeOval(cx - radio, cy - radio, radio * 2, radio * 2);

        double rEscala = radio * 0.88;
        double anguloInicio = 215;
        double barridoTotal = 250;

        // 2. Halo interior iluminado
        gc.setStroke(colorAcento.deriveColor(0, 1, 1, 0.16));
        gc.setLineWidth(rEscala * 0.22);
        gc.strokeArc(cx - rEscala * 0.62, cy - rEscala * 0.62, rEscala * 1.24, rEscala * 1.24,
                anguloInicio, -barridoTotal, ArcType.OPEN);

        // 3. Arco de progreso iluminado
        double proporcion = Math.min(1.0, valorActual / maxValor);
        gc.setStroke(colorAcento);
        gc.setLineWidth(3.5);
        gc.strokeArc(cx - rEscala, cy - rEscala, rEscala * 2, rEscala * 2,
                anguloInicio, -barridoTotal * proporcion, ArcType.OPEN);

        // 4. Marcas y números
        int divisiones = 8;
        int subDivisiones = 40;
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, rEscala * 0.13));
        gc.setTextAlign(TextAlignment.CENTER);

        for (int i = 0; i <= subDivisiones; i++) {
            double frac = (double) i / subDivisiones;
            double angDeg = anguloInicio - (barridoTotal * frac);
            double angRad = Math.toRadians(angDeg);
            boolean esMayor = (i % (subDivisiones / divisiones) == 0);

            double rInt = esMayor ? rEscala * 0.78 : rEscala * 0.88;
            double rExt = rEscala * 0.96;

            gc.setStroke(esMayor ? Color.WHITE : colorAcento.deriveColor(0, 1, 1, 0.65));
            gc.setLineWidth(esMayor ? 2.0 : 1.0);
            gc.strokeLine(
                    cx + Math.cos(angRad) * rInt,
                    cy - Math.sin(angRad) * rInt,
                    cx + Math.cos(angRad) * rExt,
                    cy - Math.sin(angRad) * rExt
            );

            if (esMayor) {
                double rTexto = rEscala * 0.63;
                int etiquetaNum = (int) Math.round((maxValor / divisiones) * (i / (subDivisiones / divisiones)));
                gc.setFill(Color.WHITE);
                gc.fillText(String.valueOf(etiquetaNum),
                        cx + Math.cos(angRad) * rTexto,
                        cy - Math.sin(angRad) * rTexto + 4);
            }
        }

        // 5. Título superior y ventanita digital inferior (como en la foto 1)
        gc.setFill(Color.web("#94a3b8"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, rEscala * 0.12));
        gc.fillText(titulo, cx, cy - rEscala * 0.24);

        double boxW = rEscala * 0.92;
        double boxH = rEscala * 0.30;
        gc.setFill(Color.web("#111827"));
        gc.fillRoundRect(cx - boxW / 2, cy + rEscala * 0.34, boxW, boxH, 8, 8);
        gc.setStroke(colorAcento.deriveColor(0, 1, 1, 0.5));
        gc.setLineWidth(1);
        gc.strokeRoundRect(cx - boxW / 2, cy + rEscala * 0.34, boxW, boxH, 8, 8);

        gc.setFill(colorAcento);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, rEscala * 0.17));
        gc.fillText(String.format("%.1f %s", valorActual, unidad), cx, cy + rEscala * 0.54);

        // 6. Aguja blanca
        double angAguja = Math.toRadians(anguloInicio - (barridoTotal * proporcion));
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2.8);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(
                cx - Math.cos(angAguja) * (rEscala * 0.12),
                cy + Math.sin(angAguja) * (rEscala * 0.12),
                cx + Math.cos(angAguja) * (rEscala * 0.84),
                cy - Math.sin(angAguja) * (rEscala * 0.84)
        );

        gc.setFill(Color.web("#0f172a"));
        gc.fillOval(cx - 5, cy - 5, 10, 10);
        gc.setStroke(colorAcento);
        gc.setLineWidth(1.8);
        gc.strokeOval(cx - 5, cy - 5, 10, 10);
    }
}

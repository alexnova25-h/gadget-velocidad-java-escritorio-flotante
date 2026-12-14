package com.mycompany.testdevelocidad;

import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class SpeedTestEngine {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public long medirPing(String host, int puerto) {
        long inicio = System.nanoTime();
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, puerto), 3000);
            return (System.nanoTime() - inicio) / 1_000_000;
        } catch (Exception e) {
            return -1;
        }
    }

    public double medirDescarga(String urlArchivo) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(urlArchivo))
                .timeout(Duration.ofSeconds(12))
                .GET()
                .build();

        long inicio = System.nanoTime();
        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());

        long totalBytes = 0;
        byte[] buffer = new byte[8192];
        try (InputStream is = response.body()) {
            int leidos;
            while ((leidos = is.read(buffer)) != -1) {
                totalBytes += leidos;
            }
        }

        double segundos = (System.nanoTime() - inicio) / 1_000_000_000.0;
        return (totalBytes * 8.0) / (segundos * 1_000_000.0);
    }

    public double medirSubida(String urlDestino, int megabytes) throws Exception {
        byte[] payload = new byte[megabytes * 1024 * 1024];
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(urlDestino))
                .timeout(Duration.ofSeconds(12))
                .POST(HttpRequest.BodyPublishers.ofByteArray(payload))
                .build();

        long inicio = System.nanoTime();
        client.send(request, HttpResponse.BodyHandlers.discarding());
        double segundos = (System.nanoTime() - inicio) / 1_000_000_000.0;

        return (payload.length * 8.0) / (segundos * 1_000_000.0);
    }
}

package com.p2p.framework;

import android.os.Handler;
import android.os.Looper;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SocketTransport {
    private static final int PORT = 8888;
    private final WiFiDirectEvents listener;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Socket socket;

    public SocketTransport(WiFiDirectEvents listener) {
        this.listener = listener;
    }

    // Called by the Group Owner (Server)
    public void startServer() {
        executor.execute(() -> {
            try (ServerSocket serverSocket = new ServerSocket(PORT)) {
                socket = serverSocket.accept();
                handleStream(socket);
            } catch (Exception e) {
                postError(e.getMessage());
            }
        });
    }

    // Called by the Client
    public void startClient(String hostAddress) {
        executor.execute(() -> {
            try {
                socket = new Socket();
                socket.bind(null);
                socket.connect(new InetSocketAddress(hostAddress, PORT), 5000);
                handleStream(socket);
            } catch (Exception e) {
                postError(e.getMessage());
            }
        });
    }

    private void handleStream(Socket s) {
        try (InputStream is = s.getInputStream()) {
            byte[] buffer = new byte[1024];
            int bytes;
            while ((bytes = is.read(buffer)) != -1) {
                byte[] data = new byte[bytes];
                System.arraycopy(buffer, 0, data, 0, bytes);
                mainHandler.post(() -> listener.onDataReceived(data));
            }
        } catch (Exception e) {
            mainHandler.post(listener::onConnectionDropped);
        }
    }

    public void send(byte[] data) {
        executor.execute(() -> {
            try {
                if (socket != null && socket.isConnected()) {
                    OutputStream os = socket.getOutputStream();
                    os.write(data);
                    os.flush();
                }
            } catch (Exception e) {
                postError("Send failed: " + e.getMessage());
            }
        });
    }

    public void close() {
        executor.execute(() -> {
            try {
                if (socket != null) socket.close();
            } catch (Exception ignored) {}
        });
    }

    private void postError(String msg) {
        mainHandler.post(() -> listener.onError(msg));
    }
}
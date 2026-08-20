package com.workshop.server;

import java.net.ServerSocket;
import java.net.Socket;

/**
 * نقطه‌ی شروع برنامه‌ی سرور.
 * این برنامه هیچ گرافیکی ندارد؛ فقط روی یک پورت گوش می‌دهد و
 * برای هر کلاینتی که وصل می‌شود یک ترد جدا (ClientHandler) می‌سازد.
 *
 * اجرا:   ./gradlew server:run
 * یا در اینتلی‌جی: راست‌کلیک روی همین کلاس و Run
 */
public class ServerMain {

    // شماره‌ی پورت توافقی؛ کلاینت هم باید به همین شماره وصل شود
    public static final int PORT = 5050;

    public static void main(String[] args) throws Exception {
        GameServer server = new GameServer();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[SERVER] started on port " + PORT + " - waiting for clients...");

            // حلقه‌ی بی‌پایان پذیرش اتصال؛ accept تا وصل‌شدن کلاینت بعدی صبر می‌کند
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("[SERVER] new client connected: " + socket.getInetAddress());
                new Thread(new ClientHandler(socket, server), "client-handler").start();
            }
        }
    }
}

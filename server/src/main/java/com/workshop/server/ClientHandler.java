package com.workshop.server;

import com.workshop.net.Message;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * یک ترد به‌ازای هر کلاینت وصل‌شده.
 * کارش: خواندن پیام‌های خط‌به‌خط JSON از سوکت، دادنشان به GameServer،
 * و فرستادن جواب به همین کلاینت.
 * وقتی اتصال قطع شود، سرور را خبر می‌کند تا کاربر آفلاین شود.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final GameServer server;
    private PrintWriter out;
    private String username;   // بعد از لاگین موفق پر می‌شود (قدم‌های بعدی)

    public ClientHandler(Socket socket, GameServer server) {
        this.socket = socket;
        this.server = server;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    /** ارسال یک پیام به همین کلاینت. synchronized چون چند ترد ممکن است هم‌زمان صداش بزنند. */
    public synchronized void send(Message message) {
        if (out != null) {
            out.println(message.toJson());
        }
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // حلقه‌ی خواندن؛ readLine تا رسیدن پیام بعدی صبر می‌کند (blocking)
            // و اگر کلاینت قطع شود null برمی‌گرداند
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("[SERVER] <- " + line);
                try {
                    Message message = Message.fromJson(line);
                    server.handle(message, this);
                } catch (Exception badMessage) {
                    System.out.println("[SERVER] bad message: " + badMessage.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println("[SERVER] client error: " + e.getMessage());
        } finally {
            server.onClientDisconnected(this);
            try {
                socket.close();
            } catch (Exception ignored) {
            }
        }
    }
}

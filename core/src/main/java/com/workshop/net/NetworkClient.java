package com.workshop.net;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

public class NetworkClient {

    private static final NetworkClient INSTANCE = new NetworkClient();

    public static NetworkClient getInstance() {
        return INSTANCE;
    }

    private Socket socket;
    private PrintWriter out;
    private Thread listenerThread;


    private final Map<String, BlockingQueue<Message>> pendingRequests = new ConcurrentHashMap<>();


    private final ConcurrentLinkedQueue<Message> pushInbox = new ConcurrentLinkedQueue<>();

    private volatile boolean connected = false;

    private NetworkClient() {
    }

    public synchronized boolean connect(String host, int port) {
        if (isConnected()) return true;
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            connected = true;

            listenerThread = new Thread(() -> listenerLoop(in), "network-listener");
            listenerThread.setDaemon(true);
            listenerThread.start();
            return true;
        } catch (Exception e) {
            connected = false;
            System.out.println("[NET] could not connect to " + host + ":" + port + " -> " + e.getMessage());
            return false;
        }
    }

    public boolean isConnected() {
        return connected && socket != null && socket.isConnected() && !socket.isClosed();
    }

    private void listenerLoop(BufferedReader in) {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                Message message;
                try {
                    message = Message.fromJson(line);
                } catch (Exception badMessage) {
                    continue;
                }
                if (message == null || message.type == null) continue;


                if (message.id != null) {
                    BlockingQueue<Message> queue = pendingRequests.get(message.id);
                    if (queue != null) {
                        queue.offer(message);
                        continue;
                    }
                }

                pushInbox.offer(message);
            }
        } catch (Exception ignored) {
        } finally {
            connected = false;
            System.out.println("[NET] disconnected from server");
        }
    }

    public Message request(Message message, long timeoutMillis) {
        if (!isConnected()) return null;
        String id = UUID.randomUUID().toString();
        message.id = id;
        BlockingQueue<Message> queue = new ArrayBlockingQueue<>(1);
        pendingRequests.put(id, queue);
        try {
            synchronized (this) {
                out.println(message.toJson());
            }
            return queue.poll(timeoutMillis, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            pendingRequests.remove(id);
        }
    }

    public synchronized void sendOnly(Message message) {
        if (isConnected()) out.println(message.toJson());
    }


    public Message pollPush() {
        return pushInbox.poll();
    }

    public synchronized void disconnect() {
        connected = false;
        try {
            if (socket != null) socket.close();
        } catch (Exception ignored) {
        }
    }
}

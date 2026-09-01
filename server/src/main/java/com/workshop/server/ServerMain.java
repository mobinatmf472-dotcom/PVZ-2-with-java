package com.workshop.server;

import java.net.ServerSocket;
import java.net.Socket;


public class ServerMain {


    public static final int PORT = 5050;

    public static void main(String[] args) throws Exception {
        GameServer server = new GameServer();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[SERVER] started on port " + PORT + " - waiting for clients...");


            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("[SERVER] new client connected: " + socket.getInetAddress());
                new Thread(new ClientHandler(socket, server), "client-handler").start();
            }
        }
    }
}

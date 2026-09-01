package com.workshop.services;

import java.io.*;


public class LoginService {

    private static final String PLAYERS_DIRECTORY = "Players/";
    private static final String STAY_LOGGED_IN_FILE = "Players/stay_logged_in.txt";

    public LoginService() {
        File directory = new File(PLAYERS_DIRECTORY);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    public void saveStayLoggedIn(String username, String password) {
        try (FileWriter writer = new FileWriter(STAY_LOGGED_IN_FILE)) {
            writer.write(username + "\n" + password);
        } catch (IOException exception) {
            System.err.println("Error saving stay-logged-in status: " + exception.getMessage());
        }
    }

    public void clearStayLoggedIn() {
        File file = new File(STAY_LOGGED_IN_FILE);
        if (file.exists()) {
            file.delete();
        }
    }


    public String getStayLoggedInUsername() {
        String[] lines = readStayLoggedInLines();
        return lines != null && lines.length >= 1 && !lines[0].isBlank() ? lines[0] : null;
    }


    public String getStayLoggedInPassword() {
        String[] lines = readStayLoggedInLines();
        return lines != null && lines.length >= 2 ? lines[1] : null;
    }

    private String[] readStayLoggedInLines() {
        File file = new File(STAY_LOGGED_IN_FILE);
        if (!file.exists()) {
            return null;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String username = reader.readLine();
            String password = reader.readLine();
            if (username == null) return null;
            return new String[]{username.trim(), password != null ? password.trim() : null};
        } catch (IOException exception) {
            return null;
        }
    }
}

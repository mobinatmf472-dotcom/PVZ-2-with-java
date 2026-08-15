package com.workshop.services;

import com.workshop.dataBase.UserLoader;
import com.workshop.models.Player;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class LoginService {

    private final UserLoader userLoader = new UserLoader();
    private static final String PLAYERS_DIRECTORY = "Players/";
    private static final String STAY_LOGGED_IN_FILE = "Players/stay_logged_in.txt";

    private final Map<String, Integer> wrongPasswordCountMap;
    private final Map<String, Long> lastWrongPasswordTimeMap;

    public LoginService() {
        this.wrongPasswordCountMap = new HashMap<>();
        this.lastWrongPasswordTimeMap = new HashMap<>();

        File directory = new File(PLAYERS_DIRECTORY);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    public void saveStayLoggedIn(String Playername) {
        try (FileWriter writer = new FileWriter(STAY_LOGGED_IN_FILE)) {
            writer.write(Playername);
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

    public String getStayLoggedInPlayername() {
        File file = new File(STAY_LOGGED_IN_FILE);
        if (!file.exists()) {
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String playerName = reader.readLine();
            return (playerName != null) ? playerName.trim() : null;
        } catch (IOException exception) {
            return null;
        }
    }

    public Player loadPlayer(String Playername) { return userLoader.loadPlayer(Playername); }

    public boolean isPasswordCorrect(Player Player, String rawPassword) {
        if (Player == null || rawPassword == null) return false;
        String hashedInput = SecurityUtils.hashPassword(rawPassword);
        return Player.getPasswordHash().equals(hashedInput);
    }

    public void updatePlayerFile(Player Player) {
        if (Player == null) return;
        userLoader.savePlayer(Player);
    }

    public int getRemainingDelaySeconds(String Playername) {
        if (!wrongPasswordCountMap.containsKey(Playername) || !lastWrongPasswordTimeMap.containsKey(Playername)) {
            return 0;
        }

        int wrongAttempts = wrongPasswordCountMap.get(Playername);
        long lastAttemptTime = lastWrongPasswordTimeMap.get(Playername);

        long delayInMillis = wrongAttempts * 5000L;
        long currentTime = System.currentTimeMillis();
        long timePassed = currentTime - lastAttemptTime;

        if (timePassed < delayInMillis) {
            return (int) ((delayInMillis - timePassed) / 1000);
        }

        return 0;
    }

    public void registerWrongPasswordAttempt(String Playername) {
        int currentAttempts = wrongPasswordCountMap.getOrDefault(Playername, 0) + 1;
        wrongPasswordCountMap.put(Playername, currentAttempts);
        lastWrongPasswordTimeMap.put(Playername, System.currentTimeMillis());
    }

    public void resetWrongPasswordAttempts(String Playername) {
        wrongPasswordCountMap.remove(Playername);
        lastWrongPasswordTimeMap.remove(Playername);
    }

}

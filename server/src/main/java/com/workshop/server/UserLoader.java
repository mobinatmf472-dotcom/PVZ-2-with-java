package com.workshop.server;

import com.workshop.ObjectDTO.PlayerDTO;
import com.workshop.dataBase.PlayerSaveMapper;
import com.workshop.models.Player;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * ذخیره‌سازی فایلی کاربران — فقط روی سرور.
 * این کلاس از core به ماژول server منتقل شده است؛ پوشه‌ی Players حالا کنار سرور ساخته می‌شود
 * و کلاینت دیگر هیچ دسترسی مستقیمی به فایل‌ها ندارد.
 */
public class UserLoader {
    public static final String PLAYERS_DIRECTORY = "Players";
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public UserLoader() { ensureDirectory(); }

    private void ensureDirectory() {
        File dir = new File(PLAYERS_DIRECTORY);
        if (!dir.exists()) dir.mkdirs();
    }

    public File getPlayerFile(String username) {
        return new File(PLAYERS_DIRECTORY + File.separator + username + ".json");
    }

    public boolean playerExists(String username) {
        return username != null && getPlayerFile(username).exists();
    }

    public void deletePlayerFile(String username) {
        if (username == null) return;
        File file = getPlayerFile(username);
        if (file.exists()) file.delete();
    }

    public void savePlayer(Player player) {
        if (player == null || player.getUsername() == null) throw new IllegalArgumentException("Player/username is null");
        savePlayerDTO(PlayerSaveMapper.toDTO(player));
    }

    public void savePlayerDTO(PlayerDTO dto) {
        if (dto == null || dto.username == null) throw new IllegalArgumentException("PlayerDTO/username is null");
        ensureDirectory();
        File target = getPlayerFile(dto.username);
        File tmp = new File(target.getPath() + ".tmp");
        try (FileWriter writer = new FileWriter(tmp)) {
            gson.toJson(dto, writer);
        } catch (IOException exception) {
            throw new RuntimeException("Error writing player JSON", exception);
        }
        try {
            Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicFailed) {
            try { Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING); }
            catch (IOException exception) { throw new RuntimeException("Error replacing player JSON", exception); }
        }
    }

    public PlayerDTO loadPlayerDTO(String username) {
        File file = getPlayerFile(username);
        if (!file.exists()) return null;
        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, PlayerDTO.class);
        } catch (IOException exception) { return null; }
    }

    public Player loadPlayer(String username) {
        PlayerDTO dto = loadPlayerDTO(username);
        return dto == null ? null : PlayerSaveMapper.fromDTO(dto);
    }

    /** لیدربورد: همه‌ی کاربران به صورت DTO (برای فرستادن به کلاینت). */
    public List<PlayerDTO> loadAllPlayerDTOs() {
        ensureDirectory();
        List<PlayerDTO> players = new ArrayList<>();
        File dir = new File(PLAYERS_DIRECTORY);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json") && !name.equals("stay_logged_in.txt"));
        if (files == null) return players;
        for (File file : files) {
            String name = file.getName().substring(0, file.getName().length() - 5);
            PlayerDTO dto = loadPlayerDTO(name);
            if (dto != null) players.add(dto);
        }
        players.sort(Comparator.comparing(dto -> dto.username == null ? "" : dto.username, String.CASE_INSENSITIVE_ORDER));
        return players;
    }

    public List<Player> loadAllPlayers() {
        List<PlayerDTO> dtos = loadAllPlayerDTOs();
        List<Player> players = new ArrayList<>();
        for (PlayerDTO dto : dtos) {
            Player player = PlayerSaveMapper.fromDTO(dto);
            if (player != null) players.add(player);
        }
        return players;
    }
}

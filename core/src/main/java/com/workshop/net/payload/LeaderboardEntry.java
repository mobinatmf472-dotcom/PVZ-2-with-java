package com.workshop.net.payload;

import com.workshop.ObjectDTO.ChapterProgressDTO;
import com.workshop.ObjectDTO.PlayerDTO;

import java.util.HashMap;
import java.util.Map;


public class LeaderboardEntry {
    public String username;
    public int lastCompletedChapter;
    public int lastCompletedLevel;
    public int passedMinigames;
    public int dailyQuestsDone;
    public int otherQuestsDone;
    public int highestMewpoint;

    public boolean mioPointPlayed;
    public Map<String, ChapterProgressDTO> chapterProgress = new HashMap<>();

    public LeaderboardEntry() {
    }


    public static LeaderboardEntry fromPlayerDTO(PlayerDTO dto) {
        LeaderboardEntry entry = new LeaderboardEntry();
        entry.username = dto.username;
        entry.lastCompletedChapter = dto.lastCompletedChapter;
        entry.lastCompletedLevel = dto.lastCompletedLevel;
        entry.passedMinigames = dto.passedMinigames;
        entry.dailyQuestsDone = dto.dailyQuestsDone;
        entry.otherQuestsDone = dto.otherQuestsDone;
        entry.highestMewpoint = dto.highestMewpoint;
        entry.mioPointPlayed = dto.mioPointPlayed;
        if (dto.chapterProgress != null) entry.chapterProgress.putAll(dto.chapterProgress);
        return entry;
    }
}

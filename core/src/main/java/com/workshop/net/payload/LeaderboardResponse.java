package com.workshop.net.payload;

import com.workshop.ObjectDTO.PlayerDTO;

import java.util.ArrayList;
import java.util.List;

/** جواب لیدربورد: لیست همه‌ی بازیکن‌ها به صورت DTO. */
public class LeaderboardResponse {
    public List<PlayerDTO> players = new ArrayList<>();

    public LeaderboardResponse() {
    }
}

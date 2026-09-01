package com.workshop.net.payload;

import java.util.ArrayList;
import java.util.List;


public class GameSnapshot {
    public float remainingSeconds;
    public int zombieSun;
    public int plantSun;
    public boolean[] brains = new boolean[5];
    public List<PlantSnap> plants = new ArrayList<>();
    public List<ZombieSnap> zombies = new ArrayList<>();
    public List<ProjectileSnap> projectiles = new ArrayList<>();

    public GameSnapshot() {
    }

    public static class PlantSnap {
        public String type;
        public int row;
        public int col;
        public int hp;
        public String state;

        public PlantSnap() {
        }
    }

    public static class ZombieSnap {
        public int netId;
        public String type;
        public int row;
        public float x;
        public int hp;
        public int maxHp;
        public String state;
        public float speedX;
        public boolean hit;
        public boolean glowing;
        public List<String> armors = new ArrayList<>();
        public List<Integer> armorsHp = new ArrayList<>();
        public List<String> effects = new ArrayList<>();
        public ZombieSnap() {
        }
    }

    public static class ProjectileSnap {
        public int netId;
        public String kind;
        public String type;
        public int row;
        public float x;
        public float y;
        public float speedX;
        public float speedY;
        public String state;

        public ProjectileSnap() {
        }
    }
}

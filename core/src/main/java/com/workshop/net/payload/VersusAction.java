package com.workshop.net.payload;


public class VersusAction {
    public String zombieType;
    public String plantType;
    public int row;
    public int col;

    public VersusAction() {
    }

    public static VersusAction zombie(String type, int row, int col) {
        VersusAction action = new VersusAction();
        action.zombieType = type;
        action.row = row;
        action.col = col;
        return action;
    }

    public static VersusAction plant(String type, int row, int col) {
        VersusAction action = new VersusAction();
        action.plantType = type;
        action.row = row;
        action.col = col;
        return action;
    }

    public static VersusAction tile(int row, int col) {
        VersusAction action = new VersusAction();
        action.row = row;
        action.col = col;
        return action;
    }
}

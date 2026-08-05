package com.workshop.views.minigameViews;

import com.workshop.controllers.menues.GameController;
import com.workshop.controllers.menues.miniGamesController.IZombieController;
import com.workshop.models.enums.commands.GameMenuCommands;
import com.workshop.models.enums.commands.IZombieMiniGame;
import com.workshop.views.MenuView;

import java.util.Scanner;
import java.util.regex.Matcher;

public class IZombieView implements MenuView {
    private final IZombieController controller;
    private final GameController gameController;
    private final Scanner scanner;

    public IZombieView() {
        this.controller = new IZombieController();
        this.gameController = new GameController();
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void show() {
        System.out.println("Welcome to I, Zombie Mini-Game!");
        System.out.println("Type 'show zombies' to see available zombies, 'put <zombie> in <row>,<col>' to spawn, or" +
                " 'exit' to leave.");

        String command;
        while (true) {
            command = scanner.nextLine().trim();
            if (command.equalsIgnoreCase("exit")) {
                System.out.println("Exiting I, Zombie...");
                break;
            }
            handleCommand(command);
        }
    }

    @Override
    public void handleCommand(String command) {
        Matcher putMatcher = IZombieMiniGame.PUT_ZOMBIE.getMatcher(command);

        if (putMatcher != null) {
            String zombieName = putMatcher.group("zombieName");
            int row = Integer.parseInt(putMatcher.group("row"));
            int col = Integer.parseInt(putMatcher.group("col"));
            System.out.println(controller.spawnZombie(zombieName, row, col));
        }
        else if (IZombieMiniGame.SHOW_MAP.getMatcher(command) != null) {
            System.out.println(controller.showMap());
        }
        else if (IZombieMiniGame.SHOW_ZOMBIES.getMatcher(command) != null) {
            System.out.println(controller.showAvailableZombies());
        }
        else if (GameMenuCommands.ADVANCE_TIME.matches(command)) {
            System.out.println(gameController.advanceTime(command));
        }
        else if (GameMenuCommands.EXIT_GAME.matches(command)) {
            System.out.println(gameController.exitGameMenu());
        }
        else if (command.equalsIgnoreCase("cheat winning")) {
            controller.winningCheat();
        }

        else {
            System.out.println("Invalid command!");
        }
    }
}

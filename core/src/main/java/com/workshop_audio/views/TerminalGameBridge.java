package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.workshop.models.enums.commands.GameMenuCommands;

import java.util.Scanner;
import java.util.function.Supplier;

/**
 * ‫پل بین دنیای گرافیکی (انتخاب فصل/مرحله/گیاه با UI) و دنیای دستوری (خودِ گیم‌پلی که طبق درخواست‬
 * ‫هنوز در کنسول/ترمینال اجرا می‌شود، دقیقا مثل قبل از تبدیل شدن این بخش‌ها به رابط گرافیکی).‬
 */
public class TerminalGameBridge {

    /**
     * ‫فصل/مرحله رو وارد می‌کنه. اگه سیو ذخیره‌شده پیدا بشه مستقیم گیم‌پلی (کنسولی) شروع می‌شه؛‬
     * ‫وگرنه به صفحه‌ی گرافیکی انتخاب گیاه (ChoosePlantView) می‌ریم.‬
     */
    public static void enterChapterThenChoosePlants(Stage stage, Supplier<String> entryAction,
                                                      Supplier<Screen> choosePlantScreenSupplier,
                                                      Supplier<Screen> returnScreenSupplier) {
        String entryResult = entryAction.get();
        System.out.println(entryResult);

        if (entryResult == null || looksLikeFailure(entryResult)) {
            Uimanager.showToast(stage, entryResult != null ? entryResult : "Could not start the level.", true);
            return;
        }

        boolean savedGameLoaded = !entryResult.contains("No saved game found");
        if (savedGameLoaded) {
            Uimanager.showToast(stage, "Saved game found! Switch to your console/terminal to play.", false);
            startTerminalGameplay(stage, returnScreenSupplier);
        } else {
            Uimanager.setScreen(choosePlantScreenSupplier.get());
        }
    }

    /** برای منوهایی که مستقیم بازی می‌سازن (نه از روی فصل) و مفهوم «سیو» ندارن، مثل بازی امتیازی. */
    public static void enterThenChoosePlants(Stage stage, Supplier<String> entryAction,
                                              Supplier<Screen> choosePlantScreenSupplier) {
        String entryResult = entryAction.get();
        System.out.println(entryResult);
        if (entryResult == null || looksLikeFailure(entryResult)) {
            Uimanager.showToast(stage, entryResult != null ? entryResult : "Could not start the game.", true);
            return;
        }
        Uimanager.setScreen(choosePlantScreenSupplier.get());
    }

    /** برای منوهایی که مستقیم بازی می‌سازن (نه از روی فصل)، مثل بازی امتیازی. */
    public static void enterAndPlay(Stage stage, Supplier<String> entryAction, Supplier<Screen> returnScreenSupplier) {
        String entryResult = entryAction.get();
        System.out.println(entryResult);
        if (entryResult == null || looksLikeFailure(entryResult)) {
            Uimanager.showToast(stage, entryResult != null ? entryResult : "Could not start the level.", true);
            return;
        }
        Uimanager.showToast(stage, "Game started! Switch to your console/terminal to play.", false);
        startTerminalGameplay(stage, returnScreenSupplier);
    }

    private static boolean looksLikeFailure(String message) {
        String lower = message.toLowerCase();
        return lower.contains("locked") || lower.contains("no chapter found")
                || lower.contains("must be between") || lower.contains("no level selected")
                || lower.startsWith("error");
    }

    /** ‫گیاهان قبلاً (گرافیکی) انتخاب و controller.startGame() صدا زده شده - از اینجا فقط گیم‌پلی کنسولی شروع می‌شه. */
    public static void startTerminalGameplay(Stage stage, Supplier<Screen> returnScreenSupplier) {
        Thread terminalThread = new Thread(() -> runGameplayLoop(returnScreenSupplier));
        terminalThread.setName("terminal-game-loop");
        terminalThread.setDaemon(true);
        terminalThread.start();
    }

    private static void runGameplayLoop(Supplier<Screen> returnScreenSupplier) {
        Scanner scanner = new Scanner(System.in);
        GameMenuView gameView = new GameMenuView();
        gameView.show();

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) return;
            String input = scanner.nextLine();

            if (GameMenuCommands.EXIT_GAME.matches(input)) {
                System.out.println(gameView.getController().exitGameMenu());
                Gdx.app.postRunnable(() -> Uimanager.setScreen(returnScreenSupplier.get()));
                return;
            } else {
                gameView.handleCommand(input);
            }
        }
    }
}

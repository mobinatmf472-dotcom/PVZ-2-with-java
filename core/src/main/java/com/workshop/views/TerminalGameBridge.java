package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.workshop.models.enums.commands.ChoosePlantMenuCommands;
import com.workshop.models.enums.commands.GameMenuCommands;

import java.util.Scanner;

/**
 * ‫طبق درخواست: منوی انتخاب فصل/مرحله گرافیکی است، ولی خودِ بازی (انتخاب گیاه + گیم‌پلی) هنوز‬
 * ‫دستوری/ترمینالی است (دقیقاً مثل قبل از تبدیل شدن به libGDX). این کلاس پل بین آن دو دنیاست:‬
 * ‫وقتی کاربر «Play» را در UI گرافیکی می‌زند، این کلاس فصل/مرحله را وارد می‌کند و سپس یک حلقه‌ی‬
 * ‫دستوری (همان ChoosePlantView و GameMenuView قدیمی، بدون تغییر منطق‌شان) را روی یک ترد پس‌زمینه‬
 * ‫اجرا می‌کند تا کاربر در کنسول (ترمینال) بازی کند؛ وقتی با "exit" از بازی خارج شد، به همان صفحه‬
 * ‫گرافیکی (نقشه‌ی مراحل) برمی‌گردیم.‬
 */
public class TerminalGameBridge {

    /**
     * ‫@param entryAction دستوری که فصل/مرحله (یا بازی امتیازی) را وارد می‌کند، مثلا‬
     * ‫controller::enterChapter یا controller::enterScoreGame.‬
     * ‫@param stage استیج صفحه‌ی فعلی، فقط برای نمایش toast خطا در صورت شکست ورود به مرحله.‬
     * ‫@param returnScreenSupplier صفحه‌ای که بعد از خروج از بازی باید نمایش داده شود (نقشه‌ی مراحل).‬
     */
    public static void enterAndPlay(Stage stage, java.util.function.Supplier<String> entryAction,
                                     java.util.function.Supplier<Screen> returnScreenSupplier) {
        String entryResult = entryAction.get();
        System.out.println(entryResult);

        if (entryResult == null || looksLikeFailure(entryResult)) {
            Uimanager.showToast(stage, entryResult != null ? entryResult : "Could not start the level.", true);
            return;
        }

        Uimanager.showToast(stage, "Game started! Switch to your console/terminal to play.", false);

        // اگر سیو ذخیره‌شده‌ای برای این مرحله لود شده باشد، دیگر نباید دوباره از منوی انتخاب‬
        // گیاه شروع کنیم (چون startGame() سکه/آفتاب را از نو تنظیم می‌کند و پیشرفت سیو را دور می‌ریزد).
        boolean savedGameLoaded = !entryResult.contains("No saved game found");

        Thread terminalThread = new Thread(() -> runTerminalLoop(returnScreenSupplier, savedGameLoaded));
        terminalThread.setName("terminal-game-loop");
        terminalThread.setDaemon(true);
        terminalThread.start();
    }

    private static boolean looksLikeFailure(String message) {
        String lower = message.toLowerCase();
        return lower.contains("locked") || lower.contains("no chapter found")
                || lower.contains("must be between") || lower.contains("no level selected")
                || lower.startsWith("error");
    }

    private static void runTerminalLoop(java.util.function.Supplier<Screen> returnScreenSupplier,
                                         boolean savedGameLoaded) {
        Scanner scanner = new Scanner(System.in);

        // ---------------- مرحله ۱: انتخاب گیاهان (دقیقا همان منطق قدیمی ChoosePlantController) ----------------
        // اگر سیو ذخیره‌شده لود شده، این مرحله رد می‌شود و مستقیم به گیم‌پلی می‌رویم.
        if (!savedGameLoaded) {
            ChoosePlantView chooseView = new ChoosePlantView();
            chooseView.show();

            boolean gameStarted = false;
            while (!gameStarted) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) return;
                String input = scanner.nextLine();

                if (ChoosePlantMenuCommands.START_GAME.matches(input)) {
                    String result = chooseView.getController().startGame();
                    System.out.println(result);
                    if (!result.startsWith("Error:")) {
                        gameStarted = true;
                    }
                } else if (ChoosePlantMenuCommands.EXIT.matches(input)) {
                    System.out.println(chooseView.getController().exit());
                    backToGraphicalScreen(returnScreenSupplier);
                    return;
                } else {
                    chooseView.handleCommand(input);
                }
            }
        }

        // ---------------- مرحله ۲: گیم‌پلی واقعی (دقیقا همان منطق قدیمی GameController) ----------------
        GameMenuView gameView = new GameMenuView();
        gameView.show();

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) return;
            String input = scanner.nextLine();

            if (GameMenuCommands.EXIT_GAME.matches(input)) {
                System.out.println(gameView.getController().exitGameMenu());
                backToGraphicalScreen(returnScreenSupplier);
                return;
            } else {
                gameView.handleCommand(input);
            }
        }
    }

    private static void backToGraphicalScreen(java.util.function.Supplier<Screen> returnScreenSupplier) {
        // ساخت Stage/Skin شامل فراخوانی‌های GL است، پس باید حتما روی ترد اصلی رندر اجرا شود، نه این ترد.
        Gdx.app.postRunnable(() -> Uimanager.setScreen(returnScreenSupplier.get()));
    }
}

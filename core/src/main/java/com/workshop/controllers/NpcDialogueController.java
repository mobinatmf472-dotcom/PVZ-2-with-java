package com.workshop.controllers;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.workshop.models.Game;
import com.workshop.models.gameChapters.AdventureManager;
import com.workshop.models.gameChapters.Chapter;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.views.npc.NpcDialogueView;
import com.workshop.views.npc.NpcDialogues;

import java.util.List;

/**
 * کنترلر دیالوگ‌های NPC (پنی و کریزی دیو) — منطق گفتگوی شروع مرحله اینجاست (MVC):
 *  - کدام مرحله‌ها دیالوگ دارند؟  فقط ۴ مرحله‌ی چپترها (adventure) و بازی امتیازی (Score Game)؛
 *    مینی‌گیم‌ها دیالوگ ندارند (طبق درخواست).
 *  - جلو رفتن دیالوگ با Enter: هر Enter یک خط جلو می‌رود؛ Enter روی خط چهارم گفتگو را می‌بندد
 *    و بازی شروع می‌شود.
 *  - تا وقتی گفتگو فعال است، این کلاس ورودی صفحه‌ی بازی را می‌بلعد (بلاک می‌کند) تا بازیکن
 *    نتواند گیاه بکارد/خورشید جمع کند/بیل بزند و... — همچنین GameScreen حین گفتگو
 *    gameEngine.update را صدا نمی‌زند، پس زمان بازی نمی‌گذرد و هیچ wave یا خورشیدی نمی‌آید.
 *
 * GameScreen این کلاس را می‌سازد، قبل از بقیه‌ی هندلرها در InputMultiplexer ثبت می‌کند و
 * isDialogueActive() را در حلقه‌ی render چک می‌کند.
 */
public class NpcDialogueController extends InputAdapter {

    private final NpcDialogueView view;

    private List<NpcDialogues.Line> lines;
    private int currentIndex = 0;
    private boolean active = false;
    // وقتی Enter روی آخرین دیالوگ زده شد، GameScreen این را صدا می‌زند تا بازی شروع شود
    private Runnable onFinished;

    public NpcDialogueController(NpcDialogueView view) {
        this.view = view;
    }

    /** GameScreen: کال‌بکی که بعد از پایان آخرین دیالوگ صدا زده می‌شود (شروع بازی). */
    public void setOnFinished(Runnable onFinished) {
        this.onFinished = onFinished;
    }

    // ==================================================================
    //  چرخه‌ی عمر گفتگو
    // ==================================================================

    /**
     * GameScreen موقع ورود به مرحله این را صدا می‌زند. اگر مرحله دیالوگ داشته باشد،
     * گفتگو شروع می‌شود و true برمی‌گردد (یعنی بازی باید غیرفعال بماند)؛ وگرنه false
     * برمی‌گردد تا بازی مستقیم شروع شود.
     */
    public boolean startIfNeeded(CurrentGameData gameData) {
        List<NpcDialogues.Line> dialogueLines = resolveDialogues(gameData);
        if (dialogueLines == null || dialogueLines.isEmpty()) {
            return false;
        }
        lines = dialogueLines;
        currentIndex = 0;
        active = true;
        view.showDialogue();
        showCurrentLine();
        return true;
    }

    public boolean isDialogueActive() {
        return active;
    }

    /** Enter = دیالوگ بعدی؛ Enter روی آخرین دیالوگ = بستن گفتگو و شروع بازی. */
    private void advance() {
        if (!active) return;
        currentIndex++;
        if (currentIndex >= lines.size()) {
            active = false;
            view.hideDialogue();
            if (onFinished != null) {
                onFinished.run();
            }
        } else {
            showCurrentLine();
        }
    }

    private void showCurrentLine() {
        NpcDialogues.Line line = lines.get(currentIndex);
        view.setLine(line.speaker, line.text);
        view.setProgress(currentIndex + 1, lines.size());
    }

    // ==================================================================
    //  انتخاب دیالوگ‌های مرحله — فقط چپترها و بازی امتیازی (نه مینی‌گیم‌ها)
    // ==================================================================
    private List<NpcDialogues.Line> resolveDialogues(CurrentGameData gameData) {
        Game game = (gameData != null) ? gameData.getCurrGame() : null;
        if (game == null) return null;

        // بازی امتیازی (Score Game)
        if (game.isScoreGame()) {
            return NpcDialogues.forScoreGame();
        }

        // مینی‌گیم‌ها در این پروژه با chapter > 100 مشخص می‌شوند (نگاه کنید به GameEngine)؛
        // طبق درخواست، برای آن‌ها هیچ دیالوگی پخش نمی‌شود
        if (game.getChapter() > 100) {
            return null;
        }

        // مراحل ۴ چپتر ماجراجویی — دیالوگِ «همین مرحله» (نه ثابت برای کل چپتر):
        // هر مرحله ۴ خط دیالوگِ مستقلِ خودش را در NpcDialogues دارد
        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        String chapterName = (chapter != null) ? chapter.getChapterName() : null;
        return NpcDialogues.forLevel(chapterName, game.getChapterLevel());
    }

    // ==================================================================
    //  ورودی — حین گفتگو همه‌ی ورودی‌های بازی بلعیده می‌شود
    // ==================================================================
    @Override
    public boolean keyDown(int keycode) {
        if (!active) return false;
        if (keycode == Input.Keys.ENTER || keycode == Input.Keys.NUMPAD_ENTER) {
            advance();
        }
        return true; // بقیه‌ی کلیدها هم حین گفتگو بی‌اثر باشند
    }

    @Override
    public boolean keyUp(int keycode) {
        return active;
    }

    @Override
    public boolean keyTyped(char character) {
        return active;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        return active; // کلیک روی زمین/دکمه‌ها حین گفتگو بلعیده می‌شود (کاشت ممنوع)
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        return active;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return active;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return active;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return active;
    }
}

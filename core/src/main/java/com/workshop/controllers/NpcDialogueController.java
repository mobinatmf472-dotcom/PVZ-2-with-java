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


public class NpcDialogueController extends InputAdapter {

    private final NpcDialogueView view;

    private List<NpcDialogues.Line> lines;
    private int currentIndex = 0;
    private boolean active = false;
    private Runnable onFinished;

    public NpcDialogueController(NpcDialogueView view) {
        this.view = view;
    }

    public void setOnFinished(Runnable onFinished) {
        this.onFinished = onFinished;
    }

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
    }

    private List<NpcDialogues.Line> resolveDialogues(CurrentGameData gameData) {
        Game game = (gameData != null) ? gameData.getCurrGame() : null;
        if (game == null) return null;

        if (game.isScoreGame()) {
            return NpcDialogues.forScoreGame();
        }

        if (game.getChapter() > 100) {
            return null;
        }

        Chapter chapter = AdventureManager.getInstance().getCurrentChapter();
        String chapterName = (chapter != null) ? chapter.getChapterName() : null;
        return NpcDialogues.forLevel(chapterName, game.getChapterLevel());
    }

    @Override
    public boolean keyDown(int keycode) {
        if (!active) return false;
        if (keycode == Input.Keys.ENTER || keycode == Input.Keys.NUMPAD_ENTER) {
            advance();
        }
        return true;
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
        return active;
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

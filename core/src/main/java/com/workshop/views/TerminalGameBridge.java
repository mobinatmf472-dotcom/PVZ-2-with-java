package com.workshop.views;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.Stage;
import java.util.function.Supplier;

public class TerminalGameBridge {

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


    private static boolean looksLikeFailure(String message) {
        String lower = message.toLowerCase();
        return lower.contains("locked") || lower.contains("no chapter found")
                || lower.contains("must be between") || lower.contains("no level selected")
                || lower.startsWith("error");
    }
}

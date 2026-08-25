package com.workshop.views.multiplayer;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.net.NetworkClient;
import com.workshop.net.payload.InviteResult;
import com.workshop.net.payload.MatchFound;
import com.workshop.services.MultiplayerService;
import com.workshop.views.Uimanager;

/**
 * پاپ‌آپ «انتخاب رقیب» که با کلیک روی I, Zombie بالا می‌آید.
 *
 * مراحل:
 *   1) انتخاب روش: «رقیب مشخص» یا «صف انتطار»
 *   2) رقیب مشخص: باکس ورود نام کاربری + دکمه‌ی ارسال دعوت (با پیام خطای مناسب)
 *   3) حالت انتطار: تا وقتی طرف مقابل جواب دهد یا حریفی در صف پیدا شود
 *
 * وقتی مسابقه شکل گرفت، MultiplayerUi پاپ‌آپ «Match Found» را نشان می‌دهد و
 * این پنجره خودش را می‌بندد.
 */
public class OpponentPickerOverlay implements MultiplayerUi.Listener {

    private final Stage stage;
    private Table content;
    private Runnable closeOverlay;
    private TextField usernameField;
    private Label statusLabel;
    private boolean inRandomQueue = false;
    private boolean matched = false;

    private OpponentPickerOverlay(Stage stage) {
        this.stage = stage;
    }

    /** تنها راه باز کردن این پنجره. */
    public static void show(Stage stage) {
        new OpponentPickerOverlay(stage).open();
    }

    private void open() {
        Uimanager.setCurrentStage(stage);
        Uimanager.showOverlay(stage, "Choose Your Rival", 480, new Uimanager.OverlayContent() {
            @Override
            public void build(Table panelContent, Runnable close) {
                content = panelContent;
                closeOverlay = close;
                MultiplayerUi.setListener(OpponentPickerOverlay.this);
                installCleanupWatcher();
                showModeStep();
            }
        });
    }

    // ---------------- مرحله‌ی ۱: انتخاب روش ----------------

    private void showModeStep() {
        Skin skin = Uimanager.getSkin();
        content.clear();

        Label intro = new Label("How do you want to find your rival\nfor the 2-player I, Zombie match?", skin, "medium");
        intro.setAlignment(Align.center);
        content.add(intro).width(420).padBottom(18).row();

        TextButton specific = new TextButton("Play with a Specific Rival", skin, "green");
        specific.addListener(click(new Runnable() {
            @Override
            public void run() {
                showSpecificStep(null);
            }
        }));
        content.add(specific).width(320).height(50).padBottom(12).row();

        TextButton random = new TextButton("Random Waiting Queue", skin, "purple");
        random.addListener(click(new Runnable() {
            @Override
            public void run() {
                startRandomQueue();
            }
        }));
        content.add(random).width(320).height(50).padBottom(6).row();

        Label note = new Label(offlineNote(), skin, "secondary");
        note.setAlignment(Align.center);
        note.setWrap(true);
        content.add(note).width(420).padTop(8).row();
    }

    // ---------------- مرحله‌ی ۲: رقیب مشخص ----------------

    private void showSpecificStep(String errorMessage) {
        Skin skin = Uimanager.getSkin();
        content.clear();

        Label intro = new Label("Enter your rival's username:", skin, "medium");
        intro.setAlignment(Align.center);
        content.add(intro).width(420).padBottom(12).row();

        // باکس خوشگل دورِ فیلد نام کاربری
        usernameField = new TextField("", skin);
        usernameField.setMessageText("username");
        usernameField.setAlignment(Align.center);

        Table fieldBox = new Table();
        fieldBox.setBackground(skin.getDrawable("image_ui_if_bundle_reward1_bg_10"));
        fieldBox.add(usernameField).width(320).height(44).pad(14);
        content.add(fieldBox).width(400).padBottom(14).row();

        statusLabel = new Label(errorMessage == null ? "" : errorMessage, skin, "secondary");
        statusLabel.setAlignment(Align.center);
        statusLabel.setWrap(true);
        statusLabel.setColor(errorMessage == null ? Color.WHITE : Color.SCARLET);
        content.add(statusLabel).width(420).padBottom(14).row();

        Table buttons = new Table();
        TextButton send = new TextButton("Send Invitation", skin, "green");
        TextButton back = new TextButton("Back", skin, "brown");
        send.addListener(click(new Runnable() {
            @Override
            public void run() {
                sendInvite();
            }
        }));
        back.addListener(click(new Runnable() {
            @Override
            public void run() {
                showModeStep();
            }
        }));
        buttons.add(send).width(200).height(48).padRight(12);
        buttons.add(back).width(140).height(48);
        content.add(buttons).row();

        stage.setKeyboardFocus(usernameField);
    }

    private void sendInvite() {
        String target = usernameField.getText() == null ? "" : usernameField.getText().trim();

        if (target.isEmpty()) {
            setError("Please type your rival's username.");
            return;
        }
        Player currentPlayer = GeneralApp.getCurrentPlayer();
        if (currentPlayer != null && target.equals(currentPlayer.getUsername())) {
            setError("You cannot invite yourself.");
            return;
        }
        if (!NetworkClient.getInstance().isConnected()) {
            setError("No connection to the server. Start the server and try again.");
            return;
        }

        statusLabel.setColor(Color.WHITE);
        statusLabel.setText("Sending invitation to " + target + "...");
        MultiplayerService.getInstance().sendInviteAsync(target);
    }

    // ---------------- مرحله‌ی ۲ب: صف تصادفی ----------------

    private void startRandomQueue() {
        if (!NetworkClient.getInstance().isConnected()) {
            content.clear();
            showSpecificStepFallback();
            return;
        }
        inRandomQueue = true;
        MultiplayerService.getInstance().joinRandomQueueAsync();
        showWaitingStep("Random Match",
                "Looking for a rival in the waiting queue...",
                null,
                "Leave Queue",
                new Runnable() {
                    @Override
                    public void run() {
                        leaveQueue();
                        showModeStep();
                    }
                });
    }

    private void showSpecificStepFallback() {
        showModeStep();
        Uimanager.showToast(stage, "No connection to the server. Start the server and try again.", true);
    }

    private void leaveQueue() {
        if (inRandomQueue) {
            inRandomQueue = false;
            MultiplayerService.getInstance().cancelRandomQueueAsync();
        }
    }

    // ---------------- حالت انتطار ----------------

    private void showWaitingStep(String title, String message, String rivalName,
                                 String cancelLabel, final Runnable onCancel) {
        Skin skin = Uimanager.getSkin();
        content.clear();

        Label header = new Label(title, skin, "medium");
        header.setAlignment(Align.center);
        content.add(header).width(420).padBottom(12).row();

        if (rivalName != null) {
            content.add(MultiplayerUi.nameBox(rivalName)).width(380).padBottom(14).row();
        }

        Label waiting = new Label(message, skin, "secondary");
        waiting.setAlignment(Align.center);
        waiting.setWrap(true);
        content.add(waiting).width(420).padBottom(18).row();

        TextButton cancel = new TextButton(cancelLabel, skin, "brown");
        cancel.addListener(click(onCancel));
        content.add(cancel).width(200).height(46).row();
    }

    // ---------------- رویدادهای شبکه ----------------

    @Override
    public void onInviteResult(InviteResult result) {
        if (isClosed()) return;
        if (result == null || result.status == null) return;

        String message = MultiplayerUi.describe(result);

        if (InviteResult.SENT.equals(result.status)) {
            final String target = result.targetUsername;
            showWaitingStep("Invitation Sent",
                    "Waiting for " + target + " to accept...",
                    target,
                    "Cancel",
                    new Runnable() {
                        @Override
                        public void run() {
                            showModeStep();
                        }
                    });
            return;
        }

        if ("waiting".equals(result.status) || "matched".equals(result.status)) {
            return; // همان حالت انتطار را نگه می‌داریم
        }

        // هر حالت دیگری خطا/رد است: برگشت به فرم ورود نام با پیام مناسب
        inRandomQueue = false;
        if (InviteResult.NOT_LOGGED_IN.equals(result.status)
                || InviteResult.NO_CONNECTION.equals(result.status)) {
            showModeStep();
            Uimanager.showToast(stage, message, true);
            return;
        }
        showSpecificStep(message);
        if (usernameField != null && result.targetUsername != null) {
            usernameField.setText(result.targetUsername);
        }
    }

    @Override
    public void onMatchFound(MatchFound match) {
        matched = true;
        inRandomQueue = false;
        MultiplayerUi.clearListener(this);
        if (closeOverlay != null) closeOverlay.run();
    }

    // ---------------- ابزارهای داخلی ----------------

    private void setError(String message) {
        if (statusLabel == null) return;
        statusLabel.setColor(Color.SCARLET);
        statusLabel.setText(message);
    }

    private boolean isClosed() {
        return content == null || content.getStage() == null;
    }

    /**
     * اگر کاربر پنجره را با دکمه‌ی ضربدر یا کلیک بیرون ببندد، باید از صف خارج شویم
     * و گوش‌دادن به رویدادها را متوقف کنیم. این ناظر روی خودِ Stage می‌نشیند تا با
     * حذف پنجره از بین نرود.
     */
    private void installCleanupWatcher() {
        stage.addActor(new Actor() {
            @Override
            public void act(float delta) {
                if (isClosed()) {
                    MultiplayerUi.clearListener(OpponentPickerOverlay.this);
                    if (!matched) leaveQueue();
                    remove();
                }
            }
        });
    }

    private String offlineNote() {
        return NetworkClient.getInstance().isConnected()
                ? "Your rival must be online and logged in."
                : "You are offline: connect to the server to play online.";
    }

    private ClickListener click(final Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (action != null) action.run();
            }
        };
    }
}

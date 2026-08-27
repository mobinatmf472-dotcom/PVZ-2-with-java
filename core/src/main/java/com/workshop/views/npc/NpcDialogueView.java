package com.workshop.views.npc;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.workshop.views.Uimanager;
import pvz.libpvz.pam.ClipRef;
import pvz.libpvz.pam.PamPlayer;

/**
 * ویوی دیالوگ NPCها (پنی و کریزی دیو) — همه‌ی کارهای گرافیکیِ گفتگو اینجاست تا GameView شلوغ نشود:
 *  - کشیدن انیمیشن PAMِ پنی (پایین-راست) و کریزی دیو (پایین-چپ) روی صفحه‌ی بازی
 *  - تیره‌کردن پس‌زمینه (تا معلوم شود بازی موقتاً غیرفعال است)
 *  - باکس دیالوگ: نام گوینده + متن + راهنمای «Press ENTER (i/4)»
 *
 * این کلاس هیچ منطقی از ورودی/جلو رفتن دیالوگ ندارد؛ آن کارها در کنترلر
 * (controllers/NpcDialogueController) است و GameScreen فقط این دو را به هم وصل می‌کند (MVC).
 *
 * Stage مستقل با FitViewport ۱۶۰۰×۹۰۰ دارد و GameScreen آن را بعد از gameView.render صدا می‌زند،
 * پس روی همه‌چیز (حتی HUD) کشیده می‌شود.
 */
public class NpcDialogueView {

    // ------------------------------------------------------------------
    // چیدمان (واحد: پیکسلِ دنیای مجازی ۱۶۰۰×۹۰۰)
    // ------------------------------------------------------------------
    private static final float WORLD_WIDTH = 1600f;
    private static final float WORLD_HEIGHT = 900f;

    //to do: اندازه/حاشیه‌ی NPCها؛ اگر کاراکترها روی صفحه کوچک/بزرگ بودند همین‌ها را کم/زیاد کنید
    private static final float NPC_SIZE = 300f;
    private static final float NPC_SIDE_MARGIN = 10f;
    private static final float NPC_BOTTOM_MARGIN = 0f;

    //to do: اسکیلِ دستیِ هر NPC — جدا از فیت‌شدنِ خودکار داخل کادرِ NPC_SIZE، در همین ضرب می‌شود؛
    //       ۱ یعنی همان اندازه‌ی خودکار؛ هرکدام را جدا کم/زیاد کنید تا اندازه‌ی همان کاراکتر عوض شود
    private static final float PENNY_MANUAL_SCALE = 1.6f;
    private static final float CRAZY_DAVE_MANUAL_SCALE = 1.6f;

    //to do: متنِ گفتگو پایین صفحه (بدون کادر) — عرض/ارتفاع/حاشیه‌ی پایین
    private static final float DIALOGUE_TEXT_WIDTH = 900f;
    private static final float DIALOGUE_TEXT_HEIGHT = 100f;
    private static final float DIALOGUE_TEXT_BOTTOM_MARGIN = 30f;
    //to do: اندازه‌ی فونتِ متن نسبت به فونتِ اصلیِ پیام‌های بازی (استایل "big_outline")؛ کمتر از ۱ = کوچک‌تر
    private static final float DIALOGUE_TEXT_FONT_SCALE = 0.6f;

    //to do: اگر انیمیشنی که انتخاب کردید خلافِ جهتِ وسط صفحه ایستاد، فلیپِ همان NPC را true کنید
    private static final boolean PENNY_FLIP_X = false;
    private static final boolean CRAZY_DAVE_FLIP_X = false;

    // NPCِ حرف‌نزن کمی تیره دیده می‌شود تا معلوم باشد نوبتِ کدام‌یک است
    private static final Color SPEAKING_TINT = new Color(1f, 1f, 1f, 1f);
    private static final Color SILENT_TINT = new Color(0.45f, 0.45f, 0.45f, 0.8f);

    private final Stage stage;
    private final Group root;
    private final NpcActor pennyActor;
    private final NpcActor crazyDaveActor;
    private final Label pennyPlaceholder;
    private final Label davePlaceholder;
    private final Label textLabel;
    private boolean showing = false;

    public NpcDialogueView(PamPlayer pamPlayer) {
        Skin skin = Uimanager.getSkin();
        stage = new Stage(new FitViewport(WORLD_WIDTH, WORLD_HEIGHT));

        root = new Group();
        root.setSize(WORLD_WIDTH, WORLD_HEIGHT);
        root.setVisible(false);
        stage.addActor(root);

        // پس‌زمینه‌ی نیمه‌شفاف روی کل صفحه — علامتِ «بازی غیرفعال است»
        Table dim = new Table();
        dim.setFillParent(true);
        dim.setBackground(Uimanager.dim());
        root.addActor(dim);

        // کریزی دیو: پایین-چپ | پنی: پایین-راست
        crazyDaveActor = new NpcActor(pamPlayer,
                NpcDialogues.CRAZY_DAVE_PAM_PATH, NpcDialogues.CRAZY_DAVE_CLIP_NAME, CRAZY_DAVE_FLIP_X, CRAZY_DAVE_MANUAL_SCALE);
        crazyDaveActor.setBounds(NPC_SIDE_MARGIN, NPC_BOTTOM_MARGIN, NPC_SIZE, NPC_SIZE);
        root.addActor(crazyDaveActor);

        pennyActor = new NpcActor(pamPlayer,
                NpcDialogues.PENNY_PAM_PATH, NpcDialogues.PENNY_CLIP_NAME, PENNY_FLIP_X, PENNY_MANUAL_SCALE);
        pennyActor.setBounds(WORLD_WIDTH - NPC_SIDE_MARGIN - NPC_SIZE, NPC_BOTTOM_MARGIN, NPC_SIZE, NPC_SIZE);
        root.addActor(pennyActor);

        // اگر مسیر PAM هنوز پر نشده باشد، به‌جای انیمیشن یک جای‌گیرنده‌ی متنی نشان داده می‌شود
        // تا چیدمان را بدون اسیت هم بتوانید ببینید (با پر کردن NpcDialogues خودشان مخفی می‌شوند)
        davePlaceholder = new Label("[Crazy Dave]", skin, "medium_outline");
        davePlaceholder.setAlignment(Align.center);
        davePlaceholder.setBounds(NPC_SIDE_MARGIN, NPC_BOTTOM_MARGIN + NPC_SIZE / 2f - 20f, NPC_SIZE, 40f);
        root.addActor(davePlaceholder);

        pennyPlaceholder = new Label("[Penny]", skin, "medium_outline");
        pennyPlaceholder.setAlignment(Align.center);
        pennyPlaceholder.setBounds(WORLD_WIDTH - NPC_SIDE_MARGIN - NPC_SIZE, NPC_BOTTOM_MARGIN + NPC_SIZE / 2f - 20f, NPC_SIZE, 40f);
        root.addActor(pennyPlaceholder);

        // بدون کادر/پس‌زمینه — فقط متنِ حرفِ NPC، با همان فونتِ پیام‌های بازی (استایل "big_outline")
        // ولی کوچک‌تر (DIALOGUE_TEXT_FONT_SCALE)، پایین-وسط صفحه، بین دو NPC؛ بدون نام گوینده و بدون راهنما
        textLabel = new Label("", skin, "big_outline");
        textLabel.setWrap(true);
        textLabel.setAlignment(Align.center);
        textLabel.setFontScale(DIALOGUE_TEXT_FONT_SCALE);
        textLabel.setBounds((WORLD_WIDTH - DIALOGUE_TEXT_WIDTH) / 2f, DIALOGUE_TEXT_BOTTOM_MARGIN,
                DIALOGUE_TEXT_WIDTH, DIALOGUE_TEXT_HEIGHT);
        root.addActor(textLabel);
    }

    // ==================================================================
    //  API برای کنترلر
    // ==================================================================
    public void showDialogue() {
        showing = true;
        root.setVisible(true);
    }

    public void hideDialogue() {
        showing = false;
        root.setVisible(false);
    }

    public boolean isShowing() {
        return showing;
    }

    /** نمایش یک خط دیالوگ: فقط متنِ حرفِ NPC (بدون نام/کادر/راهنما)؛ گوینده روشن و NPC دیگر تیره می‌شود. */
    public void setLine(NpcDialogues.Speaker speaker, String text) {
        textLabel.setText(text);
        pennyActor.setColor(speaker == NpcDialogues.Speaker.PENNY ? SPEAKING_TINT : SILENT_TINT);
        crazyDaveActor.setColor(speaker == NpcDialogues.Speaker.CRAZY_DAVE ? SPEAKING_TINT : SILENT_TINT);
    }

    /** GameScreen هر فریم بعد از gameView.render این را صدا می‌زند. وقتی گفتگو فعال نیست هزینه‌ای ندارد. */
    public void render(float delta) {
        if (!showing) return;
        // جای‌گیرنده‌های متنی فقط تا وقتی دیده می‌شوند که انیمیشن هنوز لود نشده باشد
        davePlaceholder.setVisible(!crazyDaveActor.hasClip());
        pennyPlaceholder.setVisible(!pennyActor.hasClip());
        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose(); // batch اختصاصی خودِ Stage هم همین‌جا آزاد می‌شود
    }

    // ==================================================================
    //  Actor داخلیِ رسم انیمیشن PAM یک NPC (الگو: همان PamActor پروژه، ساده‌شده برای این‌جا)
    // ==================================================================
    private static class NpcActor extends Actor {
        private final PamPlayer player;
        private final String pamPath;
        private final String clipName;
        private final boolean flipX;
        private final float manualScale;

        private ClipRef clip;
        private Rectangle clipBounds;
        private float stateTime = 0f;
        private boolean loadAttempted = false;

        NpcActor(PamPlayer player, String pamPath, String clipName, boolean flipX, float manualScale) {
            this.player = player;
            this.pamPath = pamPath;
            this.clipName = clipName;
            this.flipX = flipX;
            this.manualScale = manualScale;
        }

        boolean hasClip() {
            return clip != null;
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            if (clip == null && !loadAttempted) {
                loadAttempted = true;
                // مسیر خالی/خراب یا کلیپِ ناموجود نباید بازی را کرش دهد؛ فقط جای‌گیرنده نشان داده می‌شود
                try {
                    if (pamPath != null && !pamPath.isEmpty()) {
                        player.loadSync(pamPath);
                        // نکته: getClip برای کلیپ‌هایی که داخل PAM نیستند exception می‌اندازد (نه null)
                        clip = player.getClip(pamPath, clipName);
                        clipBounds = player.bounds(pamPath, clipName);
                    }
                } catch (Exception e) {
                    System.err.println("[NpcDialogueView] could not load NPC animation '" + pamPath
                            + "' clip '" + clipName + "': " + e.getMessage());
                }
            }
            if (clip != null) {
                stateTime += delta;
            }
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            if (clip == null) return;

            float cellW = getWidth();
            float cellH = getHeight();

            // مقیاس طوری که کل انیمیشن (bounds واقعی‌اش) با کمی حاشیه داخل کادرِ actor جا شود،
            // سپس اسکیلِ دستیِ همین NPC (manualScale) هم ضرب می‌شود تا بشود اندازه‌ی هرکدام را جدا تنظیم کرد
            float scale = 1f;
            if (clipBounds != null && clipBounds.width > 0 && clipBounds.height > 0) {
                float margin = 0.9f;
                scale = Math.min(cellW * margin / clipBounds.width, cellH * margin / clipBounds.height);
            }
            scale *= manualScale;

            Matrix4 oldTransform = batch.getTransformMatrix().cpy();
            Matrix4 newTransform = oldTransform.cpy();
            newTransform.translate(getX() + cellW / 2f, getY() + cellH / 2f, 0);
            newTransform.scale(flipX ? -scale : scale, scale, 1f);
            batch.setTransformMatrix(newTransform);

            Color oldColor = batch.getColor().cpy();
            Color tint = getColor(); // تینتِ روشن/تیره‌ی گوینده/شنونده
            batch.setColor(tint.r, tint.g, tint.b, tint.a * parentAlpha);

            player.draw(batch, clip, stateTime, 0, 0, true);

            batch.setColor(oldColor);
            batch.setTransformMatrix(oldTransform);
        }
    }
}

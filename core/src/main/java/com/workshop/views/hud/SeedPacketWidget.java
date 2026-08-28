package com.workshop.views.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.animators.PlantAnimator;
import com.workshop.views.inputHandlers.GameInputHandler;

/**
 * ویجت پاکت گیاه — چون اسکین pvz-skin استایل مخصوص پاکت ندارد، یک Button سفارشی است:
 *  - پس‌زمینه: درا‌ویبل TenPatch اسکین (PACKET_BG_DRAWABLE)؛ اگر در اطلس نبود -> فالبک تیره
 *  - آیکون: انیمیشن idle خودِ گیاه که مستقیم از فایل PAM (نه PNG) در draw() رسم می‌شود؛
 *    اگر PAM گیاه لود نشده باشد فالبک = نام گیاه با Label اسکین
 *  - هزینه‌ی خورشید: Label اسکین پایین پاکت | کول‌داون: Label اسکین وسط پاکت | بوست: نشان "B"
 *  - زرد وقتی انتخاب شده؛ در کول‌داون دیگر تیره نمی‌شود — عدد تایمر کول‌داون روی پاکت خوانده می‌شود
 */
public class SeedPacketWidget extends Button {

    // کلید درا‌ویبل TenPatch اسکین برای پس‌زمینه‌ی پاکت
    // to do: اگر ظاهرش برای پاکت مناسب نبود، کلید دیگری از بخش «TenPatch Drawables» ریدمی امتحان کنید
    private static final String PACKET_BG_DRAWABLE = "image_ui_generic_guaranteed_bg_10";

    private static final float PADDING = 6f;
    private static final float COST_LABEL_HEIGHT = 24f;
    private static final float BOOST_LABEL_SIZE = 24f;

    //to do: اگر آیکون PAM روی پاکت کوچک/بزرگ به نظر رسید، همین عدد را کم/زیاد کنید — فقط وقتی
    // بومِ گیاه ثبت نشده باشد به‌عنوانِ فالبک استفاده می‌شود (پایین را ببینید)
    private static final float PACKET_ICON_SCALE = 0.55f;

    // فیکسِ باگ: قبلاً همین یک ضریبِ ثابت برای «بومِ خامِ» PAM همه‌ی گیاهان اعمال می‌شد، ولی بومِ
    // خامِ هر PAM اندازه‌ی متفاوتی دارد (آیکونِ پاکت برخلافِ خودِ گیاهِ روی زمینِ بازی هیچ
    // نرمالایزیِ تایل‌محوری ندارد)، پس بعضی گیاهانِ با بومِ بزرگ‌تر از پاکت بیرون می‌زدند. حالا
    // اسکیلِ هر پاکت بر اساسِ بومِ واقعیِ idle همان گیاه (PlantAnimator.getPlantBounds) محاسبه
    // می‌شود تا داخلِ کادرِ آیکون (با درنظرگرفتنِ فضای لیبلِ هزینه‌ی خورشید در پایین) جا شود
    private static final float ICON_TARGET_PADDING = 8f;
    private static final float MAX_ICON_SCALE = 1f;

    private final PlantType type;
    private final PlantType iconType;   // برای Imitater = گیاه کپی‌شده؛ وگرنه همان type
    private final boolean grayscaleIcon;
    private final GameHud hud;
    private final PlantAnimator plantAnimator;
    private final boolean usePamIcon;   // آیا PAM این گیاه لود شده و آیکون متحرک رسم شود؟
    private final float iconScale;      // اسکیلِ مخصوصِ همینِ گیاه، طوری که داخلِ کادرِ آیکون جا شود
    private float iconAnimTime = 0f;    // زمان انیمیشن idle آیکون، جدا برای هر پاکت
    private final Label costLabel;
    private final Label cooldownLabel;
    private final Label boostLabel;

    public SeedPacketWidget(final PlantType type, final GameHud hud) {
        // نکته: buildStyle باید static باشد؛ جاوا اجازه نمی‌دهد قبل از super(...)
        // به متد یا فیلد instance دسترسی داشته باشیم، ولی آرگومان‌های کانستراکتور مجازند
        super(buildStyle(hud.getSkin(), hud.getPacketBackgroundFallback()));
        this.type = type;
        this.hud = hud;
        this.iconType = resolveIconType(type);
        this.grayscaleIcon = (type == PlantType.IMITATER && this.iconType != type);
        float size = GameHud.SEED_PACKET_SIZE;
        Skin skin = hud.getSkin();

        // آیکون پاکت = انیمیشن idle خودِ گیاه از فایل PAM (نه PNG)؛ به‌صورت Actor فرزند و
        // قبل از لیبل‌ها اضافه می‌شود تا زیر متن هزینه و عدد تایمر کول‌داون بماند
        // (ترتیب رسم فرزندها = ترتیب افزودن)؛ اگر PAM گیاه لود نشده باشد، نام گیاه فالبک است
        plantAnimator = hud.getPlantAnimator();
        usePamIcon = plantAnimator != null && plantAnimator.hasAnimationFor(iconType);
        iconScale = computeIconScale(size);
        if (usePamIcon) {
            PamIconActor iconActor = new PamIconActor();
            iconActor.setBounds(0, 0, size, size);
            addActor(iconActor);
        } else {
            Label nameLabel = new Label(iconType.getPlantName(), skin, "secondary");
            nameLabel.setAlignment(Align.center);
            nameLabel.setWrap(true);
            nameLabel.setBounds(2f, COST_LABEL_HEIGHT, size - 4f, size - COST_LABEL_HEIGHT - BOOST_LABEL_SIZE - 2f);
            addActor(nameLabel);
        }

        // هزینه‌ی خورشید لازم برای کاشت، پایین پاکت (طبق داک)
        // Imitater هزینهٔ گیاه کپی‌شده را نشان می‌دهد
        costLabel = new Label(String.valueOf(iconType.getSunCost()), skin);
        costLabel.setAlignment(Align.center);
        costLabel.setBounds(0, 0, size, COST_LABEL_HEIGHT);
        addActor(costLabel);

        // زمان باقی‌مانده‌ی کول‌داون، وسط پاکت (طبق داک باید مشخص باشد)
        cooldownLabel = new Label("", skin, "medium_outline");
        cooldownLabel.setAlignment(Align.center);
        cooldownLabel.setBounds(0, size / 2f - 16f, size, 32f);
        addActor(cooldownLabel);

        // نشان بوست‌شدن (طبق داک باید مشخص باشد)
        boostLabel = new Label("B", skin, "medium_outline");
        boostLabel.setAlignment(Align.center);
        boostLabel.setBounds(size - BOOST_LABEL_SIZE - 2f, size - BOOST_LABEL_SIZE - 2f,
                BOOST_LABEL_SIZE, BOOST_LABEL_SIZE);
        addActor(boostLabel);

        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                hud.notifySeedPacketClicked(type);
            }
        });
    }

    private static PlantType resolveIconType(PlantType type) {
        if (type != PlantType.IMITATER) return type;
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData != null && gameData.getImitaterCopiedType() != null) {
            return gameData.getImitaterCopiedType();
        }
        return type;
    }

    // اسکیلِ آیکونِ این گیاهِ خاص را طوری حساب می‌کند که اندازه‌ی واقعیِ بومِ idle آن (که برای هر
    // گیاه فرق دارد) دقیقاً داخلِ کادرِ آیکونِ پاکت جا شود؛ فضای لیبلِ هزینه‌ی خورشید در پایینِ پاکت
    // از ارتفاعِ کادر کم می‌شود تا آیکون رویش نیفتد
    private float computeIconScale(float size) {
        if (plantAnimator == null) return PACKET_ICON_SCALE;

        Rectangle bounds = plantAnimator.getPlantBounds(iconType);
        if (bounds == null || bounds.width <= 0 || bounds.height <= 0) return PACKET_ICON_SCALE;

        float targetWidth = size - ICON_TARGET_PADDING * 2f;
        float targetHeight = size - COST_LABEL_HEIGHT - ICON_TARGET_PADDING;

        float fitScale = Math.min(targetWidth / bounds.width, targetHeight / bounds.height);
        return Math.min(fitScale, MAX_ICON_SCALE);
    }

    // استایل پاکت: فقط پس‌زمینه از اسکین — static تا بتوان در آرگومان super صدایش زد
    private static ButtonStyle buildStyle(Skin skin, Drawable fallbackBackground) {
        ButtonStyle style = new ButtonStyle();
        Drawable background = skin.has(PACKET_BG_DRAWABLE, Drawable.class)
                ? skin.get(PACKET_BG_DRAWABLE, Drawable.class)
                : fallbackBackground; //to do: اگر کلید بالا در اطلس اسکین نبود، از ریدمی کلید دیگری بردارید
        style.up = background;
        style.down = background;
        return style;
    }

    // رنگ پاکت هر فریم: فقط زرد=انتخاب‌شده؛ دیگر تیره‌کردن در کول‌داون/کمبود خورشید نیست —
    // وضعیت کول‌داون با عدد تایمرِ روی پاکت خوانده می‌شود (به درخواست کاربر)
    @Override
    public void draw(Batch batch, float parentAlpha) {
        GameInputHandler inputHandler = hud.getInputHandler();
        boolean selected = inputHandler != null
                && inputHandler.getMode() == GameInputHandler.Mode.PLANT
                && inputHandler.getSelectedPlantType() == type;

        setColor(selected ? GameHud.SELECTED_TINT : Color.WHITE);

        super.draw(batch, parentAlpha);
    }

    // آیکون متحرک PAM گیاه — چون یک Actor فرزند است، در مختصات محلی خودِ پاکت رسم می‌شود
    // و چون قبل از لیبل‌ها افزوده شده، زیر متن هزینه و عدد تایمر کول‌داون می‌ماند
    private class PamIconActor extends Actor {
        @Override
        public void draw(Batch batch, float parentAlpha) {
            Color c = SeedPacketWidget.this.getColor();
            batch.setColor(c.r, c.g, c.b, c.a * parentAlpha);
            plantAnimator.drawPlant(batch, iconType, "idle", iconAnimTime,
                    getX() + getWidth() / 2f, getY() + getHeight() * 0.58f, iconScale, grayscaleIcon);
            batch.setColor(Color.WHITE);
        }
    }

    // متن کول‌داون و نشان بوست هر فریم زنده به‌روز می‌شوند
    @Override
    public void act(float delta) {
        super.act(delta);
        iconAnimTime += delta; // جلو بردن انیمیشن idle آیکون PAM
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        costLabel.setText(String.valueOf(iconType.getSunCost()));
        float remaining = hud.remainingCooldownSeconds(type, gameData);
        cooldownLabel.setText(remaining > 0.05f ? String.format("%.1f", remaining) : "");

        boolean boosted = gameData.getBoostedPlantTypes() != null
                && gameData.getBoostedPlantTypes().contains(type);
        boostLabel.setVisible(boosted);
    }
}

package com.workshop.views.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.views.inputHandlers.GameInputHandler;

/**
 * ویجت پاکت گیاه — چون اسکین pvz-skin استایل مخصوص پاکت ندارد، یک Button سفارشی است:
 *  - پس‌زمینه: درا‌ویبل TenPatch اسکین (PACKET_BG_DRAWABLE)؛ اگر در اطلس نبود -> فالبک تیره
 *  - آیکون: تکسچر مخصوص هر گیاه به‌عنوان Image فرزند (ButtonStyle معمولی imageUp ندارد؛
 *    imageUp فقط مال ImageButton.ImageButtonStyle است)؛ فالبک: نام گیاه با Label اسکین
 *  - هزینه‌ی خورشید: Label اسکین پایین پاکت | کول‌داون: Label اسکین وسط پاکت | بوست: نشان "B"
 *  - تیره‌وکدر وقتی غیرقابل‌کاشت است، زرد وقتی انتخاب شده — هر فریم در draw() به‌روز می‌شود
 */
public class SeedPacketWidget extends Button {

    // کلید درا‌ویبل TenPatch اسکین برای پس‌زمینه‌ی پاکت
    // to do: اگر ظاهرش برای پاکت مناسب نبود، کلید دیگری از بخش «TenPatch Drawables» ریدمی امتحان کنید
    private static final String PACKET_BG_DRAWABLE = "image_ui_generic_guaranteed_bg_10";

    private static final float PADDING = 6f;
    private static final float COST_LABEL_HEIGHT = 24f;
    private static final float BOOST_LABEL_SIZE = 24f;

    private final PlantType type;
    private final GameHud hud;
    private final Label costLabel;
    private final Label cooldownLabel;
    private final Label boostLabel;

    public SeedPacketWidget(final PlantType type, final GameHud hud) {
        // نکته: buildStyle باید static باشد؛ جاوا اجازه نمی‌دهد قبل از super(...)
        // به متد یا فیلد instance دسترسی داشته باشیم، ولی آرگومان‌های کانستراکتور مجازند
        super(buildStyle(hud.getSkin(), hud.getPacketBackgroundFallback()));
        this.type = type;
        this.hud = hud;
        float size = GameHud.SEED_PACKET_SIZE;
        Skin skin = hud.getSkin();

        // آیکون گیاه به‌عنوان Image فرزند؛ تا وقتی فایل آیکون گذاشته نشده، نام گیاه نمایش داده می‌شود
        Texture icon = hud.packetIconFor(type);
        if (icon != null) {
            Image iconImage = new Image(icon);
            iconImage.setBounds(PADDING, PADDING, size - 2 * PADDING, size - 2 * PADDING);
            addActor(iconImage);
        } else {
            Label nameLabel = new Label(type.getPlantName(), skin, "secondary");
            nameLabel.setAlignment(Align.center);
            nameLabel.setWrap(true);
            nameLabel.setBounds(2f, COST_LABEL_HEIGHT, size - 4f, size - COST_LABEL_HEIGHT - BOOST_LABEL_SIZE - 2f);
            addActor(nameLabel);
        }

        // هزینه‌ی خورشید لازم برای کاشت، پایین پاکت (طبق داک)
        costLabel = new Label(String.valueOf(type.getSunCost()), skin);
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

    // رنگ پاکت هر فریم: زرد=انتخاب‌شده، تیره‌وکدر=غیرقابل‌کاشت (کول‌داون یا کمبود خورشید)
    @Override
    public void draw(Batch batch, float parentAlpha) {
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        GameInputHandler inputHandler = hud.getInputHandler();
        boolean selected = inputHandler != null
                && inputHandler.getMode() == GameInputHandler.Mode.PLANT
                && inputHandler.getSelectedPlantType() == type;
        boolean plantable = gameData != null && hud.isPlantableNow(type, gameData);

        if (selected) setColor(GameHud.SELECTED_TINT);
        else if (!plantable) setColor(GameHud.DISABLED_TINT);
        else setColor(Color.WHITE);

        super.draw(batch, parentAlpha);
    }

    // متن کول‌داون و نشان بوست هر فریم زنده به‌روز می‌شوند
    @Override
    public void act(float delta) {
        super.act(delta);
        CurrentGameData gameData = CurrentGameData.getCurrentGameData();
        if (gameData == null) return;

        float remaining = hud.remainingCooldownSeconds(type, gameData);
        cooldownLabel.setText(remaining > 0.05f ? String.format("%.1f", remaining) : "");

        boolean boosted = gameData.getBoostedPlantTypes() != null
                && gameData.getBoostedPlantTypes().contains(type);
        boostLabel.setVisible(boosted);
    }
}

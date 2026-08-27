package com.workshop.net.payload;

/**
 * واکنش‌های داخل مسابقه‌ی دونفره: پیامِ متنیِ آماده / ایموجی / استیکرِ متحرک.
 * سرور بدون خواندنِ محتوا فقط به حریف رله می‌کند (مثل VersusAction و GameSnapshot)،
 * پس گیرنده همیشه «حریف» است و نیازی به فیلد فرستنده نیست.
 */
public class ReactionPayload {
    public static final String KIND_TEXT = "TEXT";       // پیام متنی آماده
    public static final String KIND_EMOJI = "EMOJI";     // ایموجی ثابت (کاراکتر یونیکد)
    public static final String KIND_STICKER = "STICKER"; // استیکر متحرک (شناسه‌ی استیکر)

    public String kind;   // یکی از KIND_* ها
    public String value;  // KIND_TEXT → خودِ متن | KIND_EMOJI → کاراکتر ایموجی | KIND_STICKER → شناسه‌ی استیکر

    public ReactionPayload() {
    }

    public static ReactionPayload of(String kind, String value) {
        ReactionPayload payload = new ReactionPayload();
        payload.kind = kind;
        payload.value = value;
        return payload;
    }
}

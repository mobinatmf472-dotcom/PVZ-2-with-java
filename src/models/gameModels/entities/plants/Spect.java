package models.gameModels.entities.plants;

//import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.annotations.SerializedName;
import models.gameModels.entities.plants.actions.ActionInfoSpec;
import models.gameModels.enums.PlantTag;

public class Spect {
    private int id;
    private String name;
    private String category;

    // ۱. دیتای خام را به صورت String از JSON لود می‌کنیم تا مچ نشدن نام‌ها ارور ندهد
   @SerializedName("tags")
    private List<String> rawTags;

    private int cost;
    @SerializedName("base_hp")
    private int maxHp;
   @SerializedName("damage")
    private int baseDamage;
    @SerializedName("action_interval")
    private double interVal;
    private double recharge;
    @SerializedName("base_ability")
    private ActionInfoSpec baseAbilityInfo;

    @SerializedName("upgrades")
    private List<UpgradeSpec> upgrades;

    public int getId() { return this.id; }
    public String getName() { return this.name; }
    public String getCategory() { return this.category; }
    public int getCost() { return this.cost; }
    public int getMaxHp() { return this.maxHp; }
    public int getBaseDamage() { return this.baseDamage; }
    public double getInterVal() { return this.interVal; }
    public double getRecharge() { return this.recharge; }
    public ActionInfoSpec getBaseAbilityInfo() { return this.baseAbilityInfo; }
    public List<UpgradeSpec> getUpgrades() { return this.upgrades; }

    /**
     * 🌟 متد تبدیل‌کننده رشته‌های متنی به مقادیر واقعی Enum بدون خطر کرش در لودر
     */
    public List<PlantTag> getTags() {
        List<PlantTag> plantTags = new ArrayList<>();
        if (rawTags == null) return plantTags;

        for (String tagStr : rawTags) {
            // تبدیل متن به Enum (بسته به متد سازنده Enum شما دارد، فرضا از valueOf یا متد کاستوم استفاده می‌شود)
            try {
                // اگر متد customfromString دارید از آن استفاده کنید، در غیر این صورت:
                String upperTag = tagStr.trim().toUpperCase().replace("-", "_");
                plantTags.add(PlantTag.valueOf(upperTag));
            } catch (IllegalArgumentException e) {
                // تگ ناشناخته یا تعریف نشده در سیستم، بدون کرش کردن نادیده گرفته می‌شود
                System.err.println("Warning: Unknown plant tag from json: " + tagStr);
            }
        }
        return plantTags;
    }

    public UpgradeSpec getUpgradeForLevel(int targetLevel) {
        if (this.upgrades == null) {
            return null;
        }
        for (UpgradeSpec u : this.upgrades) {
            if (u != null && u.level == targetLevel) { // بررسی امنیتی نال نبودن شیء u
                return u;
            }
        }
        return null;
    }
}

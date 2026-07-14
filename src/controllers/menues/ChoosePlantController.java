package controllers.menues;

import models.Game;
import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.gameModels.CurrentGameData;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.SpecialLevelType;

import java.util.ArrayList;
import java.util.List;

public class ChoosePlantController extends Menu {
    @Override
    public String exit() {
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }

    private int maxSlots = 8; // طبق داکیومنت، به صورت پیش‌فرض ۸ جای خالی وجود دارد
    private List<PlantType> selectedPlants = new ArrayList<>();
    // 🌟 حالا از نوع اینام PlantType (قبلا String بود)
    private List<PlantType> boostedPlantTypes = new ArrayList<>();

    // متدی برای تغییر ظرفیت در صورتی که مرحله خاصی جای کمتری بخواهد
    public void setMaxSlots(int maxSlots) {
        this.maxSlots = maxSlots;
    }

    /** 🌟 آیا مرحله فعلی ویژه «گیاهان زندانی» است؟ (نوع اول: از هر خانواده فقط یک گیاه) */
    private boolean isLockedPlantsLevel() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null || player.getRamApp() == null) return false;
        Game game = player.getRamApp().getCurrentGame();
        return game != null && game.getSpecialLevelType() == SpecialLevelType.LOCKED_PLANTS;
    }

    /**
     * اگر خانوادهٔ این گیاه به خاطر انتخاب قبلی قفل شده باشد،
     * گیاهی که از همان خانواده انتخاب شده را برمی‌گرداند (وگرنه null).
     */
    private PlantType getFamilyLocker(PlantType target) {
        if (!isLockedPlantsLevel()) return null;
        for (PlantType selected : selectedPlants) {
            if (selected != target && selected.getFamily() == target.getFamily()) {
                return selected;
            }
        }
        return null;
    }

    public String showAllPlants() {
        Player player = GeneralApp.getCurrentPlayer();
        List<PlantType> opened = (player != null) ? player.getOpenedPlants() : null;

        // Show ALL plants (locked and unlocked). Unlocked = present in the player's opened plants.
        StringBuilder sb = new StringBuilder("--- All Plants ---\n");
        for (PlantType p : PlantType.values()) {
            boolean unlocked = opened != null && opened.contains(p);
            sb.append("- ").append(p.getPlantName())
                    .append(" (Sun: ").append(p.getSunCost()).append(")")
                    .append(unlocked ? " [UNLOCKED]" : " [LOCKED]");

            // 🌟 گیاهان زندانی: نمایش قفل بودن اعضای خانواده‌ای که قبلا ازش انتخاب شده
            PlantType locker = unlocked ? getFamilyLocker(p) : null;
            if (locker != null) {
                sb.append(" [").append(p.getFamily())
                        .append(" family taken by '").append(locker.getPlantName()).append("']");
            }
            sb.append("\n");
        }
        return sb.toString().trim();
    }

    public String showAvailablePlants() {
        // Available plants = the player's unlocked plants
        Player player = GeneralApp.getCurrentPlayer();
        List<PlantType> opened = (player != null) ? player.getOpenedPlants() : null;

        if (opened == null || opened.isEmpty()) {
            return "Error: You haven't unlocked any plants yet!";
        }

        StringBuilder sb = new StringBuilder("--- Available (Unlocked) Plants ---\n");
        for (PlantType p : opened) {
            sb.append("- ").append(p.getPlantName())
                    .append(" (Sun: ").append(p.getSunCost()).append(")");
            if (selectedPlants.contains(p)) sb.append(" [SELECTED]");

            // نمایش برچسب بوست در صورت فعال بودن
            if (boostedPlantTypes.contains(p)) {
                sb.append(" [BOOSTED]");
            }
            sb.append("\n");
        }
        sb.append("Selected: ").append(selectedPlants.size()).append("/").append(maxSlots).append(" slots used");
        return sb.toString();
    }

    public String addPlant(String type) {
        if (selectedPlants.size() >= maxSlots) {
            return "Error: Your seed slots are full! (Maximum " + maxSlots + " slots)";
        }

        Player player = GeneralApp.getCurrentPlayer();
        PlantType targetPlant = null;

        // بررسی اینکه گیاه وجود دارد و آنلاک شده است
        if (player.getOpenedPlants() != null) {
            for (PlantType p : player.getOpenedPlants()) {
                if (p.getPlantName().equalsIgnoreCase(type.trim())) {
                    targetPlant = p;
                    break;
                }
            }
        }

        if (targetPlant == null) {
            return "Error: Plant '" + type + "' does not exist or is locked.";
        }

        // بررسی اینکه گیاه از قبل انتخاب نشده باشد
        if (selectedPlants.contains(targetPlant)) {
            return "Error: Plant '" + type + "' is already selected.";
        }

        // 🌟 گیاهان زندانی (نوع اول): با انتخاب یک گیاه از یک خانواده، بقیه اعضای همان خانواده قفل می‌شوند
        PlantType locker = getFamilyLocker(targetPlant);
        if (locker != null) {
            return "Error: Plant '" + targetPlant.getPlantName() + "' is locked! You already picked '"
                    + locker.getPlantName() + "' from the " + targetPlant.getFamily() + " family.";
        }

        selectedPlants.add(targetPlant);
        return "Plant '" + targetPlant.getPlantName() + "' added successfully.";
    }

    public String removePlant(String type) {
        for (int i = 0; i < selectedPlants.size(); i++) {
            if (selectedPlants.get(i).getPlantName().equalsIgnoreCase(type.trim())) {
                String name = selectedPlants.get(i).getPlantName();
                selectedPlants.remove(i);
                return "Plant '" + name + "' removed from selection.";
            }
        }
        return "Error: Plant '" + type + "' is not in your selected list.";
    }

    public String boostPlant(String type) {
        Player player = GeneralApp.getCurrentPlayer();
        PlantType targetPlant = null;

        // فقط گیاهانی قابل بوست هستند که آنلاک شده باشند
        if (player.getOpenedPlants() != null) {
            for (PlantType p : player.getOpenedPlants()) {
                if (p.getPlantName().equalsIgnoreCase(type.trim())) {
                    targetPlant = p;
                    break;
                }
            }
        }

        if (targetPlant == null) {
            return "Error: Plant does not exist or is locked.";
        }

        if (boostedPlantTypes.contains(targetPlant)) {
            return "Error: This plant is already boosted.";
        }

        // بررسی موجودی الماس برای بوست کردن (هزینه ۲ الماس طبق تصویر)
        if (player.getGem() < 2) {
            return "Error: You need 2 Gems to boost a plant.";
        }

        // کسر هزینه و اعمال بوست
        player.setGem(player.getGem() - 2);
        boostedPlantTypes.add(targetPlant);
        return "Plant '" + targetPlant.getPlantName() + "' boosted successfully! (-2 Gems)";
    }

    public String startGame() {
        if (selectedPlants.isEmpty()) {
            return "Error: You must select at least one plant to start the game.";
        }

        Player player = GeneralApp.getCurrentPlayer();

        // فرض می‌کنیم در منوی قبلی (Map) مرحله انتخاب شده و در RamApp ذخیره شده است
        Game currGame = player.getRamApp().getCurrentGame();

        if (currGame == null) {
            return "Error: No level selected. Please go back to map.";
        }

        // 🌟 Reuse the CurrentGameData built in Chapter.buildLevel — waves, tiles and zombies are wired to it.
        // Creating a second instance here made zombies spawn on an invisible copy of the board!
        CurrentGameData gameData = currGame.getCurrentGameData();
        if (gameData == null) {
            gameData = new CurrentGameData(currGame);
            currGame.setCurrentGameData(gameData);
        }

        // 🌟 تزریق گیاهان انتخاب‌شده و بوست‌شده به قلب بازی
        gameData.setChosenPlants(new ArrayList<>(selectedPlants));
        gameData.setBoostedPlantTypes(new ArrayList<>(boostedPlantTypes));

        // ذخیره دیتای بازی در رمِ بازیکن برای دسترسی در موتور بازی (GameEngine)
        GeneralApp.getInstance().setCurrentGameData(gameData);

        // انتقال به منوی گیم‌پلی
        GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_PLAY);

        // Selections and boosts belong to this single game only
        int selectedCount = selectedPlants.size();
        selectedPlants = new ArrayList<>();
        boostedPlantTypes = new ArrayList<>();

        return "Game started successfully with " + selectedCount + " plants!";
    }
}

package controllers.menues;

import models.Game;
import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.gameChapters.mminiGameChapters.MiniGameManager;
import models.gameModels.CurrentGameData;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.SpecialLevelType;
import models.gameStrategies.miniGames.Zombotany;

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

    /** Allowed plant list of the CURRENT level (defined per chapter+level in the Chapter subclasses) */
    private List<PlantType> getLevelAllowedPlants() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null || player.getRamApp() == null) return new ArrayList<>();
        Game game = player.getRamApp().getCurrentGame();
        if (game == null || game.getAllowedPlants() == null) return new ArrayList<>();
        return game.getAllowedPlants();
    }

    /** Available = allowed in this level AND unlocked by the player */
    private List<PlantType> getAvailablePlants() {
        Player player = GeneralApp.getCurrentPlayer();
        // Score game: ALL plants of the game are available (no unlock requirement)
        if (player != null && player.getRamApp() != null
                && player.getRamApp().getCurrentGame() != null
                && player.getRamApp().getCurrentGame().isScoreGame()) {
            return new ArrayList<>(getLevelAllowedPlants());
        }
        List<PlantType> opened = (player != null) ? player.getOpenedPlants() : null;
        List<PlantType> available = new ArrayList<>();
        if (opened == null) return available;
        List<PlantType> allowed = getLevelAllowedPlants();
        for (PlantType p : opened) {
            if (allowed.contains(p)) available.add(p);
        }
        return available;
    }

    public String showAllPlants() {
        Player player = GeneralApp.getCurrentPlayer();
        List<PlantType> opened = (player != null) ? player.getOpenedPlants() : null;

        if (opened == null || opened.isEmpty()) {
            return "Error: You haven't unlocked any plants yet!";
        }

        // "All plants" = every plant the PLAYER has unlocked so far
        List<PlantType> allowed = getLevelAllowedPlants();
        StringBuilder sb = new StringBuilder("--- All Plants (Unlocked) ---\n");
        for (PlantType p : opened) {
            sb.append("- ").append(p.getPlantName())
                    .append(" (Sun: ").append(p.getSunCost()).append(")");
            if (!allowed.contains(p)) sb.append(" [NOT ALLOWED IN THIS LEVEL]");
            sb.append("\n");
        }
        return sb.toString().trim();
    }

    public String showAvailablePlants() {
        // "Available plants" = allowed in this level AND unlocked by the player
        List<PlantType> available = getAvailablePlants();

        if (available.isEmpty()) {
            return "Error: None of your unlocked plants are allowed in this level!";
        }

        StringBuilder sb = new StringBuilder("--- Available Plants (Allowed In This Level & Unlocked) ---\n");
        for (PlantType p : available) {
            sb.append("- ").append(p.getPlantName())
                    .append(" (Sun: ").append(p.getSunCost()).append(")");
            if (selectedPlants.contains(p)) sb.append(" [SELECTED]");
            if (boostedPlantTypes.contains(p)) sb.append(" [BOOSTED]");

            PlantType locker = getFamilyLocker(p);
            if (locker != null) {
                sb.append(" [").append(p.getFamily())
                        .append(" family taken by '").append(locker.getPlantName()).append("']");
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

        // The player may ONLY pick plants that are allowed in this level AND unlocked
        PlantType targetPlant = null;
        for (PlantType p : getAvailablePlants()) {
            if (p.getPlantName().equalsIgnoreCase(type.trim())) {
                targetPlant = p;
                break;
            }
        }

        if (targetPlant == null) {
            boolean existsInGame = false;
            for (PlantType p : PlantType.values()) {
                if (p.getPlantName().equalsIgnoreCase(type.trim())) { existsInGame = true; break; }
            }
            if (!existsInGame) {
                return "Error: Plant '" + type + "' does not exist!";
            }
            return "Error: Plant '" + type + "' is not available! It must be unlocked AND allowed in this level.";
        }

        if (selectedPlants.contains(targetPlant)) {
            return "Error: Plant '" + type + "' is already selected.";
        }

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
        // Boost only makes sense for plants the player can actually take into this level
        PlantType targetPlant = null;
        for (PlantType p : getAvailablePlants()) {
            if (p.getPlantName().equalsIgnoreCase(type.trim())) {
                targetPlant = p;
                break;
            }
        }

        if (targetPlant == null) {
            boolean existsInGame = false;
            for (PlantType p : PlantType.values()) {
                if (p.getPlantName().equalsIgnoreCase(type.trim())) { existsInGame = true; break; }
            }
            if (!existsInGame) {
                return "Error: Plant '" + type + "' does not exist!";
            }
            return "Error: Plant '" + type + "' is not available! It must be unlocked AND allowed in this level.";
        }

        if (boostedPlantTypes.contains(targetPlant)) {
            return "Error: This plant is already boosted.";
        }

        if (GeneralApp.getCurrentPlayer().getGem() < 2) {
            return "Error: You need 2 Gems to boost a plant.";
        }

        GeneralApp.getCurrentPlayer().setGem(GeneralApp.getCurrentPlayer().getGem() - 2);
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
        // Unused shop-bought plant foods enter the game with the player and
        // become the in-game plant food storage (max 3).
        if (player != null && player.getFoodEffectsHave() > 0) {
            gameData.setPlantFoodCount(Math.min(3, player.getFoodEffectsHave()));
            player.setFoodEffectsHave(0);
            new services.PlayerSessionService().persistCurrentPlayer();
        }

        // ذخیره دیتای بازی در رمِ بازیکن برای دسترسی در موتور بازی (GameEngine)
        GeneralApp.getInstance().setCurrentGameData(gameData);
        gameData.setSunAmount(200);

        // انتقال به منوی گیم‌پلی
        if (currGame.getGameStrategy() instanceof Zombotany) GeneralApp.getInstance().setCurrentMenu(MenuMode.ZOMBOTANY_MENU);
        else GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_PLAY);

        // Selections and boosts belong to this single game only
        int selectedCount = selectedPlants.size();
        selectedPlants = new ArrayList<>();
        boostedPlantTypes = new ArrayList<>();

        return "Game started successfully with " + selectedCount + " plants!";
    }
}

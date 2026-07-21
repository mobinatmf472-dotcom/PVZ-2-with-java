package controllers.menues;

import models.Game;
import models.GeneralApp;
import models.Player;
import models.enums.MenuMode;
import models.gameModels.CurrentGameData;
import models.gameModels.enums.PlantType;
import models.gameModels.enums.SpecialLevelType;
import models.gameStrategies.miniGames.Zombotany;

import java.util.ArrayList;
import java.util.List;
import models.enums.messages.ChoosePlantMenuMessages;

public class ChoosePlantController extends Menu {
    @Override
    public String exit() {
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }

    private int maxSlots = 8; // طبق داکیومنت، به صورت پیش‌فرض ۸ جای خالی وجود دارد
    private List<PlantType> selectedPlants = new ArrayList<>();
    // 🌟 حالا از نوع اینام PlantType (قبلا String بود)
    private List<PlantType> boostedPlantTypes = new ArrayList<>();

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
        for (PlantType plantType : opened) {
            if (allowed.contains(plantType)) available.add(plantType);
        }
        return available;
    }

    public String showAllPlants() {
        Player player = GeneralApp.getCurrentPlayer();
        List<PlantType> opened = (player != null) ? player.getOpenedPlants() : null;

        if (opened == null || opened.isEmpty()) {
            return ChoosePlantMenuMessages.NO_UNLOCKED_PLANTS.getFormatted();
        }

        // "All plants" = every plant the PLAYER has unlocked so far
        List<PlantType> allowed = getLevelAllowedPlants();
        StringBuilder sb = new StringBuilder("--- All Plants (Unlocked) ---\n");
        for (PlantType plantType : opened) {
            sb.append("- ").append(plantType.getPlantName())
                    .append(" (Sun: ").append(plantType.getSunCost()).append(")");
            if (!allowed.contains(plantType)) sb.append(" [NOT ALLOWED IN THIS LEVEL]");
            sb.append("\n");
        }
        return sb.toString().trim();
    }

    public String showAvailablePlants() {
        // "Available plants" = allowed in this level AND unlocked by the player
        List<PlantType> available = getAvailablePlants();

        if (available.isEmpty()) {
            return ChoosePlantMenuMessages.NONE_ALLOWED_IN_LEVEL.getFormatted();
        }

        StringBuilder sb = new StringBuilder("--- Available Plants (Allowed In This Level & Unlocked) ---\n");
        for (PlantType plantType : available) {
            sb.append("- ").append(plantType.getPlantName())
                    .append(" (Sun: ").append(plantType.getSunCost()).append(")");
            if (selectedPlants.contains(plantType)) sb.append(" [SELECTED]");
            if (boostedPlantTypes.contains(plantType)) sb.append(" [BOOSTED]");

            PlantType locker = getFamilyLocker(plantType);
            if (locker != null) {
                sb.append(" [").append(plantType.getFamily())
                        .append(" family taken by '").append(locker.getPlantName()).append("']");
            }
            sb.append("\n");
        }
        sb.append("Selected: ").append(selectedPlants.size()).append("/").append(maxSlots).append(" slots used");
        return sb.toString();
    }

    public String addPlant(String type) {
        if (selectedPlants.size() >= maxSlots) {
            return ChoosePlantMenuMessages.SLOTS_FULL.getFormatted(maxSlots);
        }

        // The player may ONLY pick plants that are allowed in this level AND unlocked
        PlantType targetPlant = null;
        for (PlantType plantType : getAvailablePlants()) {
            if (plantType.getPlantName().equalsIgnoreCase(type.trim())) {
                targetPlant = plantType;
                break;
            }
        }

        if (targetPlant == null) {
            boolean existsInGame = false;
            for (PlantType plantType : PlantType.values()) {
                if (plantType.getPlantName().equalsIgnoreCase(type.trim())) { existsInGame = true; break; }
            }
            if (!existsInGame) {
                return ChoosePlantMenuMessages.PLANT_NOT_FOUND.getFormatted(type);
            }
            return ChoosePlantMenuMessages.PLANT_NOT_AVAILABLE.getFormatted(type);
        }

        if (selectedPlants.contains(targetPlant)) {
            return ChoosePlantMenuMessages.PLANT_ALREADY_SELECTED.getFormatted(type);
        }

        PlantType locker = getFamilyLocker(targetPlant);
        if (locker != null) {
            return ChoosePlantMenuMessages.FAMILY_LOCKED.getFormatted(targetPlant.getPlantName(), locker.getPlantName(), targetPlant.getFamily());
        }

        selectedPlants.add(targetPlant);
        return ChoosePlantMenuMessages.PLANT_ADDED.getFormatted(targetPlant.getPlantName());
    }

    public String removePlant(String type) {
        for (int index = 0; index < selectedPlants.size(); index++) {
            if (selectedPlants.get(index).getPlantName().equalsIgnoreCase(type.trim())) {
                String name = selectedPlants.get(index).getPlantName();
                selectedPlants.remove(index);
                return ChoosePlantMenuMessages.PLANT_REMOVED.getFormatted(name);
            }
        }
        return ChoosePlantMenuMessages.PLANT_NOT_IN_SELECTION.getFormatted(type);
    }

    public String boostPlant(String type) {
        // Boost only makes sense for plants the player can actually take into this level
        PlantType targetPlant = null;
        for (PlantType plantType : getAvailablePlants()) {
            if (plantType.getPlantName().equalsIgnoreCase(type.trim())) {
                targetPlant = plantType;
                break;
            }
        }

        if (targetPlant == null) {
            boolean existsInGame = false;
            for (PlantType plantType : PlantType.values()) {
                if (plantType.getPlantName().equalsIgnoreCase(type.trim())) { existsInGame = true; break; }
            }
            if (!existsInGame) {
                return ChoosePlantMenuMessages.PLANT_NOT_FOUND.getFormatted(type);
            }
            return ChoosePlantMenuMessages.PLANT_NOT_AVAILABLE.getFormatted(type);
        }

        if (boostedPlantTypes.contains(targetPlant)) {
            return ChoosePlantMenuMessages.ALREADY_BOOSTED.getFormatted();
        }

        if (GeneralApp.getCurrentPlayer().getGem() < 2) {
            return ChoosePlantMenuMessages.NEED_TWO_GEMS_TO_BOOST.getFormatted();
        }

        GeneralApp.getCurrentPlayer().setGem(GeneralApp.getCurrentPlayer().getGem() - 2);
        boostedPlantTypes.add(targetPlant);
        return ChoosePlantMenuMessages.PLANT_BOOSTED.getFormatted(targetPlant.getPlantName());
    }

    public String startGame() {
        if (selectedPlants.isEmpty()) {
            return ChoosePlantMenuMessages.SELECT_AT_LEAST_ONE.getFormatted();
        }

        Player player = GeneralApp.getCurrentPlayer();

        // فرض می‌کنیم در منوی قبلی (Map) مرحله انتخاب شده و در RamApp ذخیره شده است
        Game currGame = player.getRamApp().getCurrentGame();

        if (currGame == null) {
            return ChoosePlantMenuMessages.NO_LEVEL_SELECTED.getFormatted();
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
        // Shop-bought plant foods enter the game's 3 storage slots and never
        // carry over between games (even unused ones die with the game).
        if (gameData.absorbPurchasedPlantFood(player)) {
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

        return ChoosePlantMenuMessages.GAME_STARTED.getFormatted(selectedCount);
    }
}

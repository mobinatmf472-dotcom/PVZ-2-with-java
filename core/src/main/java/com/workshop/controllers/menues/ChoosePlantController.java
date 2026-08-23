package com.workshop.controllers.menues;

import com.workshop.models.Game;
import com.workshop.models.GeneralApp;
import com.workshop.models.Player;
import com.workshop.models.enums.MenuMode;
import com.workshop.models.gameModels.CurrentGameData;
import com.workshop.models.gameModels.enums.PlantType;
import com.workshop.models.gameModels.enums.SpecialLevelType;
import com.workshop.models.gameStrategies.miniGames.Zombotany;

import java.util.ArrayList;
import java.util.List;
import com.workshop.models.enums.messages.ChoosePlantMenuMessages;

public class ChoosePlantController extends Menu {
    @Override
    public String exit() {
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }

    private int maxSlots = 8;
    private List<PlantType> selectedPlants = new ArrayList<>();
    private List<PlantType> boostedPlantTypes = new ArrayList<>();

    private boolean imitaterPendingCopy = false;
    private PlantType imitaterCopiedType = null;

    public boolean isImitaterPendingCopy() {
        return imitaterPendingCopy;
    }

    public List<PlantType> getSelectedPlants() {
        return new ArrayList<>(selectedPlants);
    }

    public List<PlantType> getBoostedPlants() {
        return new ArrayList<>(boostedPlantTypes);
    }

    public int getMaxSlots() {
        return maxSlots;
    }

    public PlantType getImitaterCopiedType() {
        return imitaterCopiedType;
    }

    public String copyImitater(String type) {
        if (!imitaterPendingCopy) {
            return ChoosePlantMenuMessages.IMITATER_NOT_PENDING.getFormatted();
        }

        String trimmed = type.trim();

        if (trimmed.equalsIgnoreCase(PlantType.IMITATER.getPlantName())) {
            return ChoosePlantMenuMessages.IMITATER_COPY_SELF.getFormatted();
        }

        PlantType chosen = null;
        for (PlantType pt : selectedPlants) {
            if (pt != PlantType.IMITATER && pt.getPlantName().equalsIgnoreCase(trimmed)) {
                chosen = pt;
                break;
            }
        }

        if (chosen == null) {
            return ChoosePlantMenuMessages.IMITATER_COPY_NOT_SELECTED.getFormatted(type);
        }

        imitaterCopiedType = chosen;
        imitaterPendingCopy = false;
        return ChoosePlantMenuMessages.IMITATER_COPY_SUCCESS.getFormatted(chosen.getPlantName());
    }

    private boolean isLockedPlantsLevel() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null || player.getRamApp() == null) return false;
        Game game = player.getRamApp().getCurrentGame();
        return game != null && game.getSpecialLevelType() == SpecialLevelType.LOCKED_PLANTS;
    }

    // lock for that kinda family
    public PlantType getFamilyLocker(PlantType target) {
        if (!isLockedPlantsLevel()) return null;
        for (PlantType selected : selectedPlants) {
            if (selected != target && selected.getFamily() == target.getFamily()) {
                return selected;
            }
        }
        return null;
    }

    private List<PlantType> getLevelAllowedPlants() {
        Player player = GeneralApp.getCurrentPlayer();
        if (player == null || player.getRamApp() == null) return new ArrayList<>();
        Game game = player.getRamApp().getCurrentGame();
        if (game == null || game.getAllowedPlants() == null) return new ArrayList<>();
        return game.getAllowedPlants();
    }

    public List<PlantType> getAvailablePlants() {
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
        if (selectedPlants.size() >= maxSlots)
            return ChoosePlantMenuMessages.SLOTS_FULL.getFormatted(maxSlots);
        PlantType targetPlant = findAvailablePlant(type);
        if (targetPlant == null) {
            for (PlantType plantType : PlantType.values())
                if (plantType.getPlantName().equalsIgnoreCase(type.trim()))
                    return ChoosePlantMenuMessages.PLANT_NOT_AVAILABLE.getFormatted(type);
            return ChoosePlantMenuMessages.PLANT_NOT_FOUND.getFormatted(type);
        }
        if (selectedPlants.contains(targetPlant))
            return ChoosePlantMenuMessages.PLANT_ALREADY_SELECTED.getFormatted(type);
        PlantType locker = getFamilyLocker(targetPlant);
        if (locker != null)
            return ChoosePlantMenuMessages.FAMILY_LOCKED.getFormatted(
                    targetPlant.getPlantName(), locker.getPlantName(), targetPlant.getFamily());
        selectedPlants.add(targetPlant);
        if (targetPlant == PlantType.IMITATER) {
            boolean hasOthers = selectedPlants.stream().anyMatch(pt -> pt != PlantType.IMITATER);
            if (!hasOthers) {
                selectedPlants.remove(targetPlant);
                return ChoosePlantMenuMessages.IMITATER_NO_PLANTS_TO_COPY.getFormatted();
            }
            imitaterPendingCopy = true;
            return ChoosePlantMenuMessages.IMITATER_NEEDS_COPY.getFormatted();
        }
        return ChoosePlantMenuMessages.PLANT_ADDED.getFormatted(targetPlant.getPlantName());
    }
    private PlantType findAvailablePlant(String type) {
        for (PlantType plantType : getAvailablePlants())
            if (plantType.getPlantName().equalsIgnoreCase(type.trim())) return plantType;
        return null;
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
        Game currGame = player.getRamApp().getCurrentGame();

        if (currGame == null) {
            return ChoosePlantMenuMessages.NO_LEVEL_SELECTED.getFormatted();
        }

        CurrentGameData gameData = currGame.getCurrentGameData();
        if (gameData == null) {
            gameData = new CurrentGameData(currGame);
            currGame.setCurrentGameData(gameData);
        }

        gameData.setChosenPlants(new ArrayList<>(selectedPlants));
        gameData.setBoostedPlantTypes(new ArrayList<>(boostedPlantTypes));

        if (gameData.absorbPurchasedPlantFood(player)) {
            new com.workshop.services.PlayerSessionService().persistCurrentPlayer();
        }

        GeneralApp.getInstance().setCurrentGameData(gameData);
        gameData.setSunAmount(50);
        gameData.setInitialSunAmount(50);

        if (imitaterPendingCopy) {
            return ChoosePlantMenuMessages.IMITATER_NOT_PENDING.getFormatted();
        }

        if (selectedPlants.contains(PlantType.IMITATER) && imitaterCopiedType != null) {
            gameData.setImitaterCopiedType(imitaterCopiedType);
        }

//        if (currGame.getGameStrategy() instanceof Zombotany) GeneralApp.getInstance()
//                .setCurrentMenu(MenuMode.ZOMBOTANY_MENU);
//        else GeneralApp.getInstance().setCurrentMenu(MenuMode.GAME_PLAY);

        int selectedCount = selectedPlants.size();
        selectedPlants = new ArrayList<>();
        boostedPlantTypes = new ArrayList<>();
        imitaterPendingCopy = false;
        imitaterCopiedType = null;

        return ChoosePlantMenuMessages.GAME_STARTED.getFormatted(selectedCount);
    }
}

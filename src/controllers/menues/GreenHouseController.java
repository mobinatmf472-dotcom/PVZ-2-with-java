package controllers.menues;

import models.GeneralApp;
import models.Pot;
import models.gameModels.entities.plants.Plant;

import java.util.List;

public class GreenHouseController {
    private static List<Pot> pots;
    private static  int coolDown;

    public static String doThePlant(int x, int y){
        if (pots.get(y*5 + x).getPlant() != null) {
            return "it is full";
        }
        int rand = (int)(100 * Math.random());

        if(rand % 2 == 0){
            Plant plant = new Plant(); // factor marigold
            pots.get(y*5 + x).setPlant(plant);
        }else {
            List<Plant> plants = GeneralApp.getCurrentPlayer().getOpenedPlants();
            int index = (int) (Math.random() * 100) % plants.size();

            Plant plant = new Plant();// factor that plant
            pots.get(y*5 + x).setPlant(plant);
        }

    }

    public static void showGreenhouse(){
        for (int i = 0; i < pots.size(); i++) {
            pots.get(i).show();
        }
    }

    public static void grow (int x, int y) {
        Pot pot = pots.get(y*5 + x);


    }

    private static void update(){
        for (int i = 0; i < pots.size(); i++) {
            pots.get(i).update();
        }
    }

}

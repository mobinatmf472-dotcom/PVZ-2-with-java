package controllers.menues;

import models.GeneralApp;
import models.Product;
import models.enums.MenuMode;

import java.util.List;

public class ShopMenuController extends Menu{
    @Override
    void exit() {
        GeneralApp.getCurrentPlayer().getRamApp().setCurrentMenu(MenuMode.GREEN_HOUSE_MENU);
    }

    private List<Product> temporaryProducts;
    private List<Product> primitiveProducts;

    public void processTheProducts () {
        //make pot product
        for (int i = 0; i < )
    }

    public void showShopList (){
        for (int i = 0; i < primitiveProducts.size(); i++) {
            primitiveProducts.get(i).show();
        }
    }

    public void showDailyShop(){
        for (int i = 0; i < temporaryProducts.size(); i++) {
            temporaryProducts.get(i).show();
        }
    }

    public String buyProduct(int id, int count){

    }
}

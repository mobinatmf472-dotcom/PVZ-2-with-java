package com.workshop.controllers.menues;

import models.enums.MenuMode;
import services.NewsService;

import java.util.List;

public class NewsMenuController extends Menu {

    private final NewsService newsService = new NewsService();

    public List<String> getUnreadNews() {
        return newsService.fetchUnreadNews();
    }

    public List<String> getAllNews() {
        return newsService.fetchAllNews();
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.MAIN_MENU);
    }
}

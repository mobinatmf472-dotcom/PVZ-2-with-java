package controller.menus;

import service.menus.NewsService;

import java.util.List;

public class NewsMenuController {
    private NewsService newsService;

    public List<String> getUnreadNews() { return newsService.fetchUnreadNews(); }
    public List<String> getAllNews() { return newsService.fetchAllNews(); }
}

package controllers.menues;

import services.NewsService;

import java.util.List;

public class NewsMenuController {
    private NewsService newsService;

    public List<String> getUnreadNews() { return newsService.fetchUnreadNews(); }
    public List<String> getAllNews() { return newsService.fetchAllNews(); }
}

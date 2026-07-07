package controllers.menues;

import models.News;
import services.NewsService;

import java.util.List;

public class NewsMenuController {
    private NewsService newsService;

    public void readNews (News mentioned){}
    public List<String> getUnreadNews() { return newsService.fetchUnreadNews(); }
    public List<String> getAllNews() { return newsService.fetchAllNews(); }
}

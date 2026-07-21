package services;

import models.News;

import java.util.ArrayList;
import java.util.List;

public class NewsService {
    private List<News> allNews = new ArrayList<>();
    private List<News> unreadNews = new ArrayList<>();

    public List<String> fetchUnreadNews() {
        List<News> temp = new ArrayList<>(unreadNews);
        unreadNews.clear();
        List<String> stringBuilder = new ArrayList<>();
        for (int i = 0; i < unreadNews.size(); i++) {
            stringBuilder.add(unreadNews.get(i).getNews() + "\n");
        }
        return stringBuilder;
    }
    public List<String> fetchAllNews() {
        List<String> temp = new ArrayList<>();
        for (int i = 0; i < allNews.size(); i++) {
            temp.add(allNews.get(i).getNews());
        }

        return temp;
    }
}

package com.workshop.services;

import com.workshop.models.News;

import java.util.ArrayList;
import java.util.List;

public class NewsService {
    private List<News> allNews = new ArrayList<>();
    private List<News> unreadNews = new ArrayList<>();

    public List<String> fetchUnreadNews() {
        List<News> temp = new ArrayList<>(unreadNews);
        unreadNews.clear();
        List<String> stringBuilder = new ArrayList<>();
        for (int index = 0; index < unreadNews.size(); index++) {
            stringBuilder.add(unreadNews.get(index).getNews() + "\n");
        }
        return stringBuilder;
    }
    public List<String> fetchAllNews() {
        List<String> temp = new ArrayList<>();
        for (int index = 0; index < allNews.size(); index++) {
            temp.add(allNews.get(index).getNews());
        }

        return temp;
    }
}

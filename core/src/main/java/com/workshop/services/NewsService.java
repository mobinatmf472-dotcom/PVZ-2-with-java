package com.workshop.services;

import com.workshop.models.News;

import java.util.ArrayList;
import java.util.List;


public class NewsService {


    private static final List<News> ALL_NEWS = new ArrayList<>();

    private static boolean seeded = false;

    public NewsService() {
        seedDefaultsOnce();
    }


    private static synchronized void seedDefaultsOnce() {
        if (seeded) return;
        seeded = true;
        addNews("Welcome back!", "Your garden missed you. Log in daily to collect free coins.");
        addNews
            ("New minigames", "Vase Breaker, I Zombie and Wall-nut Bowling are now playable from the minigames menu.");
        addNews("Shop update", "Daily offers refresh every 24 hours. Check the DAILY tab in the store.");
        markAllRead();
    }


    public static synchronized News addNews(String title, String body) {
        News item = new News(title, body);
        ALL_NEWS.add(0, item);
        return item;
    }

    public static synchronized News addNews(String body) {
        return addNews(null, body);
    }


    public static synchronized List<News> getNewsItems() {
        return new ArrayList<>(ALL_NEWS);
    }


    public static synchronized int getUnreadCount() {
        int count = 0;
        for (News item : ALL_NEWS) {
            if (!item.isRead()) count++;
        }
        return count;
    }


    public static synchronized void markAllRead() {
        for (News item : ALL_NEWS) {
            item.setRead(true);
        }
    }


    public List<String> fetchUnreadNews() {
        List<String> result = new ArrayList<>();
        for (News item : getNewsItems()) {
            if (!item.isRead()) result.add(item.getNews());
        }
        return result;
    }

    public List<String> fetchAllNews() {
        List<String> result = new ArrayList<>();
        for (News item : getNewsItems()) {
            result.add(item.getNews());
        }
        return result;
    }
}

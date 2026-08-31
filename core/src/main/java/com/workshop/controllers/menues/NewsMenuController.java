package com.workshop.controllers.menues;

import com.workshop.models.News;
import com.workshop.models.enums.MenuMode;
import com.workshop.services.NewsService;

import java.util.List;

public class NewsMenuController extends Menu {

    private final NewsService newsService = new NewsService();

    public List<String> getUnreadNews() {
        return newsService.fetchUnreadNews();
    }

    public List<String> getAllNews() {
        return newsService.fetchAllNews();
    }

    /** ‫خبرها به صورتِ مدل (برای نمایشِ عنوان و وضعیتِ خوانده‌شده).‬ */
    public List<News> getNewsItems() {
        return NewsService.getNewsItems();
    }

    /** ‫شمارشِ خوانده‌نشده‌ها بدونِ مصرف‌کردن (برای بجِ روی دکمهٔ News).‬ */
    public int getUnreadCount() {
        return NewsService.getUnreadCount();
    }

    /** ‫فقط وقتی منوی News واقعا باز شد، خبرها خوانده‌شده می‌شوند.‬ */
    public void markAllRead() {
        NewsService.markAllRead();
    }

    /** ‫افزودنِ خبرِ جدیدِ خوانده‌نشده (برای تستِ دستی یا رویدادهای بازی).‬ */
    public void publish(String title, String body) {
        NewsService.addNews(title, body);
    }

    @Override
    public String exit() {
        return exitTo(MenuMode.GAME_CHAPTER_MENU);
    }
}

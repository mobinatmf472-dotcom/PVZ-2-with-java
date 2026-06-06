package service.menus;

import java.util.ArrayList;
import java.util.List;

public class NewsService {
    private List<String> allNews = new ArrayList<>();
    private List<String> unreadNews = new ArrayList<>();

    public void addNews(String message) { /* اضافه کردن خبر جدید و روشن کردن علامت قرمز منوی اصلی */ }
    public List<String> fetchUnreadNews() {
        List<String> temp = new ArrayList<>(unreadNews);
        unreadNews.clear(); // طبق داک خوانده شده فرض می‌شوند
        return temp;
    }
    public List<String> fetchAllNews() { return allNews; }
}

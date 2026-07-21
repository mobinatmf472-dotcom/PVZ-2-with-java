package services;

import java.util.ArrayList;
import java.util.List;

public class NewsService {
    private List<String> allNews = new ArrayList<>();
    private List<String> unreadNews = new ArrayList<>();

    public List<String> fetchUnreadNews() {
        List<String> temp = new ArrayList<>(unreadNews);
        unreadNews.clear();
        return temp;
    }
    public List<String> fetchAllNews() { return allNews; }
}

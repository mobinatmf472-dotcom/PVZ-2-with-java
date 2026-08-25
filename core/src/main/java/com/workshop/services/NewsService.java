package com.workshop.services;

import com.workshop.models.News;

import java.util.ArrayList;
import java.util.List;

/**
 * ‫انبارهٔ خبرها.‬
 * <p>
 * ‫مشکل قبلی (خبرِ unread علامتِ تعجب را می‌آورد ولی داخل منوی News دیده نمی‌شد) دو ریشه داشت:‬
 * <ol>
 *   <li>‫لیست‌ها فیلدِ نمونه‌ای بودند و هر بار که یک NewsMenuController ساخته می‌شد، یک NewsService‬
 *       ‫تازهٔ خالی هم ساخته می‌شد؛ پس خبری که جایی اضافه شده بود، جای دیگر دیده نمی‌شد.‬</li>
 *   <li>{@code fetchUnreadNews()} ‫لیستِ unread را پاک می‌کرد (مصرف‌کننده بود) و خبرِ خوانده‌نشده را‬
 *       ‫به لیستِ کل (allNews) منتقل نمی‌کرد؛ پس فقط برای شمارشِ بج مصرف می‌شد و بعد ناپدید.‬</li>
 * </ol>
 * ‫حالا یک لیستِ مشترکِ static وجود دارد، خوانده‌نشده‌ها فقط یک پرچم (flag) روی همان خبرند، و‬
 * ‫«خوانده‌شدن» فقط وقتی رخ می‌دهد که منوی News واقعا باز شود (markAllRead).‬
 */
public class NewsService {

    /** ‫مشترک بینِ همهٔ نمونه‌ها؛ وگرنه هر کنترلرِ تازه، انبارِ خالیِ خودش را می‌ساخت.‬ */
    private static final List<News> ALL_NEWS = new ArrayList<>();

    private static boolean seeded = false;

    public NewsService() {
        seedDefaultsOnce();
        addNews("hey man", "fuck you");
    }

    /**
     * ‫چند خبرِ پیش‌فرض تا منوی News هیچ‌وقت قابِ خالی نباشد. فقط یک‌بار در طولِ اجرای بازی.‬
     */
    private static synchronized void seedDefaultsOnce() {
        if (seeded) return;
        seeded = true;
        addNews("Welcome back!", "Your garden missed you. Log in daily to collect free coins.");
        addNews("New minigames", "Vase Breaker, I Zombie and Wall-nut Bowling are now playable from the minigames menu.");
        addNews("Shop update", "Daily offers refresh every 24 hours. Check the DAILY tab in the store.");
        markAllRead();
    }

    /** ‫افزودنِ خبرِ جدید؛ پیش‌فرض خوانده‌نشده (unread) است تا بج را روشن کند.‬ */
    public static synchronized News addNews(String title, String body) {
        News item = new News(title, body);
        ALL_NEWS.add(0, item);
        return item;
    }

    public static synchronized News addNews(String body) {
        return addNews(null, body);
    }

    /** ‫همهٔ خبرها (خوانده‌شده و نشده) به صورتِ مدل؛ برای نمایش در منو.‬ */
    public static synchronized List<News> getNewsItems() {
        return new ArrayList<>(ALL_NEWS);
    }

    /** ‫شمارشِ خوانده‌نشده‌ها بدونِ مصرف‌کردنِ آن‌ها (فقط نگاه می‌کند).‬ */
    public static synchronized int getUnreadCount() {
        int count = 0;
        for (News item : ALL_NEWS) {
            if (!item.isRead()) count++;
        }
        return count;
    }

    /** ‫همهٔ خبرها را خوانده‌شده علامت می‌زند (بدونِ حذف از لیست).‬ */
    public static synchronized void markAllRead() {
        for (News item : ALL_NEWS) {
            item.setRead(true);
        }
    }

    /**
     * ‫خوانده‌نشده‌ها به صورتِ متن.‬
     * <p>
     * ‫دیگر لیست را پاک نمی‌کند؛ خبرِ خوانده‌نشده همچنان در منوی News دیده می‌شود.‬
     */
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

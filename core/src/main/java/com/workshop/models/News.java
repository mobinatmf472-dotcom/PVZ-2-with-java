package com.workshop.models;

/**
 * ‫یک خبر در منوی News.‬
 * <p>
 * ‫قبلا این کلاس فقط یک فیلدِ خصوصیِ بدون setter و بدون سازنده داشت، یعنی از بیرون هیچ راهی برای‬
 * ‫ساختن یک خبرِ واقعی وجود نداشت و لیست خبرها همیشه خالی می‌ماند. حالا سازنده و وضعیت‬
 * ‫خوانده‌شده/خوانده‌نشده دارد تا هم بشود خبر اضافه کرد و هم بشود آن را «خوانده‌شده» علامت زد‬
 * ‫(بدون این‌که از لیست حذف شود).‬
 */
public class News {

    private String news;
    private String title;
    private boolean read;

    public News() {
    }

    public News(String news) {
        this(null, news);
    }

    public News(String title, String news) {
        this.title = title;
        this.news = news;
    }

    public String getNews() {
        return news;
    }

    public void setNews(String news) {
        this.news = news;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}

package com.workshop.models;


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

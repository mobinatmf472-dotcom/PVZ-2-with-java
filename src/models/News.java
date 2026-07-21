package models;

public class News {
    private String news;
    private boolean isRead;

    public String getNews() {
        return news;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public boolean isRead() {
        return isRead;
    }
}

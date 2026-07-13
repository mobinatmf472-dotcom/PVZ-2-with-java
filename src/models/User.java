package models;

public class User {

   /* String nickName, password, username, email;
    Player player;
    Chapter currChapter;

    */
   private String username;
    private String passwordHash; // رمز عبور به صورت هش شده ذخیره می‌شود
    private String nickname;
    private String email;
    private String gender;

    // بخش سوال امنیتی
    private int securityQuestionNumber;
    private String securityAnswer;

    // ==========================================
    // دارایی‌های کاربر (سکه، الماس، گلدان) — طبق داک
    // ==========================================
    private int coins = 0;
    private int diamonds = 0;
    private int pots = 0; // گلدان (pot) که زامبی‌ها ممکن است درپ کنند

    // کانستراکتور
    public User(String username, String passwordHash, String nickname, String email, String gender) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        this.email = email;
        this.gender = gender;
    }

    // Getters & Setters
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNickname() { return nickname; }
    public String getEmail() { return email; }
    public int getSecurityQuestionNumber() { return securityQuestionNumber; }
    public void setSecurityQuestionNumber(int num) { this.securityQuestionNumber = num; }
    public String getSecurityAnswer() { return securityAnswer; }
    public void setSecurityAnswer(String answer) { this.securityAnswer = answer; }

    // ==========================================
    // مدیریت سکه (Coin)
    // ==========================================
    public int getCoins() { return coins; }

    public void setCoins(int coins) { this.coins = Math.max(0, coins); }

    public void addCoins(int amount) {
        if (amount > 0) this.coins += amount;
    }

    /** خرج کردن سکه؛ اگر موجودی کافی نباشد false برمی‌گرداند و چیزی کم نمی‌شود. */
    public boolean spendCoins(int amount) {
        if (amount < 0 || coins < amount) return false;
        this.coins -= amount;
        return true;
    }

    // ==========================================
    // مدیریت الماس (Diamond)
    // ==========================================
    public int getDiamonds() { return diamonds; }

    public void setDiamonds(int diamonds) { this.diamonds = Math.max(0, diamonds); }

    public void addDiamonds(int amount) {
        if (amount > 0) this.diamonds += amount;
    }

    /** خرج کردن الماس؛ اگر موجودی کافی نباشد false برمی‌گرداند و چیزی کم نمی‌شود. */
    public boolean spendDiamonds(int amount) {
        if (amount < 0 || diamonds < amount) return false;
        this.diamonds -= amount;
        return true;
    }

    // ==========================================
    // مدیریت گلدان (Pot)
    // ==========================================
    public int getPots() { return pots; }

    public void setPots(int pots) { this.pots = Math.max(0, pots); }

    public void addPots(int amount) {
        if (amount > 0) this.pots += amount;
    }

    public boolean spendPots(int amount) {
        if (amount < 0 || pots < amount) return false;
        this.pots -= amount;
        return true;
    }

}

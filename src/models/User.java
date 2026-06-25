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

}

package views;

import controllers.menues.AuthMenuController;
import models.enums.AuthMenuCommands;
import models.GeneralApp;
import models.enums.MenuMode;

import java.util.regex.Matcher;

public class AuthMenuView implements MenuView{
    private AuthMenuController controller = new AuthMenuController();
    @Override
    public void show() {

    }

    @Override
    public void handleCommand(String command) {
        command = command.trim(); // حذف فاصله‌های اضافی اول و آخر دستور

        // ۱. دریافت مچرها برای تمامی دستورات منو از روی اینام
        Matcher registerMatcher = AuthMenuCommands.REGISTER.getMatcher(command);
        Matcher questionMatcher = AuthMenuCommands.PICK_QUESTION.getMatcher(command);
        Matcher loginMenuMatcher = AuthMenuCommands.ENTER_LOGIN_MENU.getMatcher(command);
        Matcher exitMatcher = AuthMenuCommands.EXIT.getMatcher(command);
        Matcher showCurrentMatcher = AuthMenuCommands.SHOW_CURRENT.getMatcher(command);

        // =================================================================
        // بخش اول: مدیریت قفلِ وضعیت (وقتی سیستم منتظر پاسخ به سوال امنیتی است)
        // =================================================================
        if (controller.isWaitingForSecurityQuestion()) {

            // اگر کاربر دستور درست یعنی pick question را وارد کرده بود
            if (questionMatcher.matches()) {
                int questionNum = Integer.parseInt(questionMatcher.group(1));
                String answer = questionMatcher.group(2);
                String answerConfirm = questionMatcher.group(3);

                // ارسال به کنترلر و چاپ مستقیم نتیجه (چه SUCCESS چه متن خطا)
                String result = controller.handleSecurityQuestion(questionNum, answer, answerConfirm);
                System.out.println(result);
                if (result.equals("SUCCESS")) {
                    GeneralApp.getInstance().setCurrentMenu(MenuMode.LOGIN_MENU);
                    System.out.println("Navigating to Login Menu...");
                }
            }
            // اگر وسط فرآیند خواست کلاً از برنامه خارج شود
            else if (exitMatcher.matches()) {
                System.out.println("Exiting program. Goodbye!");
                System.exit(0);
            }
            // کاربر وسط سوال امنیتی است اما یک دستور متفرقه (مثل register مجدد) زده است!
            else {
                System.out.println("Error: You must pick a security question first to complete your registration!");
            }

            return; // خروج از متد؛ چون در وضعیت قفل هستیم، نباید بگذاریم کدهای پایین‌تر اجرا شوند
        }

        // =================================================================
        // بخش دوم: منوی عادی (وقتی کاربر آزاد است هر دستوری بزند)
        // =================================================================
        if (registerMatcher.matches()) {
            // تفکیک گروپ‌ها از رگکس ثبت‌نام بر اساس ترتیب پرانتزها
            String username = registerMatcher.group(1);
            String password = registerMatcher.group(2);
            String passwordConfirm = registerMatcher.group(3);
            String nickname = registerMatcher.group(4);
            String email = registerMatcher.group(5);
            String gender = registerMatcher.group(6);

            // صدا زدن کنترلر
            String result = controller.handleRegistration(username, password, passwordConfirm, nickname, email, gender);
            System.out.println(result); // چاپ پیام خروجی کنترلر

            // اگر ثبت نام اولیه موفق بود، خودِ ویو لیست سوالات امنیتی را از روی اینام چاپ می‌کند
            if (result.equals("SHOW_SECURITY_QUESTIONS")) {
                System.out.println("Please pick a security question from the list:");
                for (models.enums.SecurityQuestion q : models.enums.SecurityQuestion.values()) {
                    System.out.println(q.getNumber() + ". " + q.getQuestionText());
                }
                System.out.println("Format: pick question -q <question_number> -a <answer> -c <answer_confirm>");
            }

        } else if (loginMenuMatcher.matches()) {
            System.out.println(controller.enterLoginMenu());
        } else if (showCurrentMatcher.matches()) {
            System.out.println("current menu is " + GeneralApp.getCurrentMenu().name());
        } else if (exitMatcher.matches()) {
            System.out.println("Exiting program. Goodbye!");
            System.exit(0);

        } else {
            // اگر هیچ‌کدام از دستورات اینام مچ نشد
            System.out.println("Invalid command!");
        }
    }
}

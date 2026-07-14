package views;

import controllers.menues.AuthMenuController;
import models.enums.SecurityQuestion;
import models.enums.commands.AuthMenuCommands;
import models.enums.messages.AuthMenuMessages;
import models.enums.messages.MenuMessages;

public class AuthMenuView implements MenuView {

    private final AuthMenuController controller = new AuthMenuController();

    @Override
    public void show() {
        System.out.println(AuthMenuMessages.HELP.getFormatted());
    }

    @Override
    public void handleCommand(String input) {
        input = input.trim();

        // حالت قفل: منتظر انتخاب سوال امنیتی برای تکمیل ثبت‌نام
        if (controller.isWaitingForSecurityQuestion()) {
            if (AuthMenuCommands.PICK_QUESTION.matches(input)) {
                int questionNum = Integer.parseInt(AuthMenuCommands.PICK_QUESTION.getGroup(input, "question"));
                String answer = AuthMenuCommands.PICK_QUESTION.getGroup(input, "answer");
                String answerConfirm = AuthMenuCommands.PICK_QUESTION.getGroup(input, "answerConfirm");

                String result = controller.handleSecurityQuestion(questionNum, answer, answerConfirm);
                if (result.equals("SUCCESS")) {
                    System.out.println(controller.enterLoginMenu());
                } else {
                    System.out.println(result);
                }
            } else if (AuthMenuCommands.EXIT.matches(input)) {
                System.out.println(controller.exit());
                System.exit(0);
            } else {
                System.out.println(AuthMenuMessages.MUST_PICK_QUESTION.getFormatted());
            }
            return;
        }

        if (AuthMenuCommands.REGISTER.matches(input)) {
            String result = controller.handleRegistration(
                    AuthMenuCommands.REGISTER.getGroup(input, "username"),
                    AuthMenuCommands.REGISTER.getGroup(input, "password"),
                    AuthMenuCommands.REGISTER.getGroup(input, "passwordConfirm"),
                    AuthMenuCommands.REGISTER.getGroup(input, "nickname"),
                    AuthMenuCommands.REGISTER.getGroup(input, "email"),
                    AuthMenuCommands.REGISTER.getGroup(input, "gender"));

            if (result.equals("SHOW_SECURITY_QUESTIONS")) {
                System.out.println(AuthMenuMessages.PICK_QUESTION_HEADER.getFormatted());
                for (SecurityQuestion question : SecurityQuestion.values()) {
                    System.out.println(AuthMenuMessages.QUESTION_ITEM.getFormatted(
                            question.getNumber(), question.getQuestionText()));
                }
                System.out.println(AuthMenuMessages.PICK_QUESTION_FORMAT.getFormatted());
            } else {
                System.out.println(result);
            }
        }
        else if (AuthMenuCommands.ENTER_LOGIN_MENU.matches(input)) {
            System.out.println(controller.enterLoginMenu());
        }
        else if (AuthMenuCommands.SHOW_CURRENT.matches(input)) {
            System.out.println(controller.showCurrentMenu());
        }
        else if (AuthMenuCommands.EXIT.matches(input)) {
            System.out.println(controller.exit());
            System.exit(0);
        }
        else {
            System.out.println(MenuMessages.INVALID_COMMAND.getFormatted());
        }
    }
}

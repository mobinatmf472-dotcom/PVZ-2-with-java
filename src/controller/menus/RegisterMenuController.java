package controller.menus;

import service.menus.AuthService;

public class RegisterMenuController {
    private AuthService authService;

    public RegisterMenuController(AuthService authService) {
        this.authService = authService;
    }

    public String registerUser(String username, String password, String passwordConfirm,
                               String nickname, String email, String gender) {
        // کنترل اولیه منطق (مثلاً تطابق پسورد و تکرار آن)
        // صدا زدن سرویس: authService.saveUser(...)
        return "Register Successful or Error Message";
    }
}

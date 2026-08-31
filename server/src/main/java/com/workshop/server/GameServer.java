package com.workshop.server;

import com.workshop.ObjectDTO.PlayerDTO;
import com.workshop.net.Message;
import com.workshop.net.MessageType;
import com.workshop.net.payload.ForgotPasswordRequest;
import com.workshop.net.payload.LeaderboardResponse;
import com.workshop.net.payload.LoginRequest;
import com.workshop.net.payload.MioPointSubmitRequest;
import com.workshop.net.payload.MioPointSubmitResponse;
import com.workshop.net.payload.ResetPasswordRequest;
import com.workshop.net.payload.UpdateUsernameRequest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * مغز سرور: وضعیت کلی (کاربران آنلاین) اینجا نگه داشته می‌شود و
 * هر پیام ورودی به سرویس مناسب هدایت می‌شود.
 *
 *  - AccountService: همه‌ی کارهای حساب کاربری و دیتای بازیکن‌ها
 *  - onlineUsers: چه کسی الان وصل است (برای دعوت به بازی در فازهای بعد)
 *
 * نکته‌ی مهم: جوابِ هر پیام، id همان پیامِ درخواست را می‌گیرد تا کلاینت
 * بتواند جواب را به درخواستش وصل کند (متد respond این کار را می‌کند).
 */
public class GameServer {

    // نام کاربری -> هندلر اتصالش (بعد از لاگین پر می‌شود)
    private final Map<String, ClientHandler> onlineUsers = new ConcurrentHashMap<>();

    private final AccountService accountService = new AccountService();

    /** سیستم انتخاب رقیب: دعوت کاربر مشخص + صف انتطار بازی تصادفی */
    private final MatchmakingService matchmaking = new MatchmakingService(this, accountService);

    public MatchmakingService getMatchmaking() {
        return matchmaking;
    }

    public boolean isOnline(String username) {
        return username != null && onlineUsers.containsKey(username);
    }

    public ClientHandler getOnlineUser(String username) {
        return onlineUsers.get(username);
    }

    public void onUserLoggedIn(String username, ClientHandler handler) {
        onlineUsers.put(username, handler);
        System.out.println("[SERVER] user online: " + username + " (online=" + onlineUsers.size() + ")");
    }

    public void onUserLoggedOut(String username) {
        if (username != null && onlineUsers.remove(username) != null) {
            matchmaking.onUserOffline(username);
            System.out.println("[SERVER] user logged out: " + username);
        }
    }

    public void onClientDisconnected(ClientHandler handler) {
        String username = handler.getUsername();
        if (username != null) {
            onlineUsers.remove(username);
            matchmaking.onUserOffline(username);
            System.out.println("[SERVER] user offline: " + username);
        }
    }

    /** ورودی مرکزی: هر پیامی که از هر کلاینتی برسد اینجا هدایت می‌شود. */
    public void handle(Message message, ClientHandler sender) {
        if (message == null || message.type == null) return;

        switch (message.type) {
            case PING:
                respond(message, new Message(MessageType.PONG, "hello from server"), sender);
                break;

            // ---------- حساب کاربری ----------
            case CHECK_USERNAME: {
                boolean available = accountService.isUsernameAvailable(message.payload);
                respond(message, new Message(MessageType.CHECK_USERNAME_RES,
                        available ? "available" : "taken"), sender);
                break;
            }

            case REGISTER: {
                PlayerDTO newPlayer = message.payloadAs(PlayerDTO.class);
                PlayerDTO saved = accountService.register(newPlayer);
                if (saved != null) {
                    respond(message, Message.of(MessageType.REGISTER_OK, saved), sender);
                } else {
                    respond(message, new Message(MessageType.REGISTER_FAIL, "username_taken_or_invalid"), sender);
                }
                break;
            }

            case LOGIN: {
                LoginRequest request = message.payloadAs(LoginRequest.class);
                StringBuilder error = new StringBuilder();
                PlayerDTO player = accountService.login(
                        request != null ? request.username : null,
                        request != null ? request.password : null,
                        error);
                if (player != null) {
                    sender.setUsername(player.username);
                    onUserLoggedIn(player.username, sender);
                    respond(message, Message.of(MessageType.LOGIN_OK, player), sender);
                } else {
                    respond(message, new Message(MessageType.LOGIN_FAIL, error.toString()), sender);
                }
                break;
            }

            case LOGOUT:
                onUserLoggedOut(message.payload);
                if (message.payload != null && message.payload.equals(sender.getUsername())) {
                    sender.setUsername(null);
                }
                break; // جواب لازم ندارد

            case SAVE_PROGRESS: {
                PlayerDTO progress = message.payloadAs(PlayerDTO.class);
                boolean saved = accountService.saveProgress(progress);
                if (saved) {
                    respond(message, new Message(MessageType.SAVE_PROGRESS_OK, null), sender);
                } else {
                    respond(message, new Message(MessageType.ERROR, "save_failed"), sender);
                }
                break;
            }

            case FORGOT_PASSWORD_INFO: {
                ForgotPasswordRequest request = message.payloadAs(ForgotPasswordRequest.class);
                int questionNumber = accountService.getSecurityQuestionNumber(
                        request != null ? request.username : null,
                        request != null ? request.email : null);
                if (questionNumber >= 0) {
                    respond(message, new Message(MessageType.FORGOT_PASSWORD_INFO_RES,
                            String.valueOf(questionNumber)), sender);
                } else if (questionNumber == -1) {
                    respond(message, new Message(MessageType.ERROR, "user_not_found"), sender);
                } else {
                    respond(message, new Message(MessageType.ERROR, "wrong_email"), sender);
                }
                break;
            }

            case RESET_PASSWORD: {
                ResetPasswordRequest request = message.payloadAs(ResetPasswordRequest.class);
                boolean done = request != null && accountService.resetPassword(
                        request.username, request.answer, request.newPassword);
                respond(message, new Message(done ? MessageType.RESET_OK : MessageType.RESET_FAIL,
                        done ? null : "wrong_answer_or_user"), sender);
                break;
            }

            case UPDATE_USERNAME: {
                UpdateUsernameRequest request = message.payloadAs(UpdateUsernameRequest.class);
                boolean done = request != null && accountService.updateUsername(
                        request.oldUsername, request.newUsername);
                // اگر کاربر آنلاین است، کلید نقشه‌ی آنلاین‌ها هم به‌روز شود
                if (done) {
                    ClientHandler handler = onlineUsers.remove(request.oldUsername);
                    if (handler != null) {
                        handler.setUsername(request.newUsername);
                        onlineUsers.put(request.newUsername, handler);
                    }
                }
                respond(message, new Message(MessageType.UPDATE_USERNAME_RES,
                        done ? "ok" : "failed"), sender);
                break;
            }

            // ---------- لیدربورد ----------
            case LEADERBOARD_REQ: {
                // نسخه‌ی امن: فقط فیلدهای غیرحساس (بدون passwordHash/securityAnswer) فرستاده می‌شود
                LeaderboardResponse body = new LeaderboardResponse();
                body.players = accountService.loadLeaderboardEntries();
                respond(message, Message.of(MessageType.LEADERBOARD_RES, body), sender);
                break;
            }

            // ---------- بازی امتیازی تحت شبکه (MioPoint) ----------
            case SUBMIT_MIO_POINT: {
                MioPointSubmitRequest request = message.payloadAs(MioPointSubmitRequest.class);
                // نام کاربری از خودِ اتصالِ لاگین‌شده خوانده می‌شود، نه از payload (جلوگیری از جعل امتیاز برای دیگران)
                String username = sender.getUsername();
                MioPointSubmitResponse result = (username == null || request == null)
                        ? null
                        : accountService.submitMioPointScore(username, request.score);
                if (result != null) {
                    respond(message, Message.of(MessageType.SUBMIT_MIO_POINT_RES, result), sender);
                } else {
                    respond(message, new Message(MessageType.ERROR, "submit_score_failed"), sender);
                }
                break;
            }

            // ---------- سیستم انتخاب رقیب ----------
            case INVITE:
                matchmaking.handleInvite(message, sender);
                break;

            case INVITE_REPLY:
                matchmaking.handleInviteReply(message, sender);
                break;

            case RANDOM_MATCH:
                matchmaking.handleRandomMatch(message, sender);
                break;

            case CANCEL_RANDOM_MATCH:
                matchmaking.handleCancelRandomMatch(message, sender);
                break;

            case LEAVE_MATCH:
                matchmaking.handleLeaveMatch(sender.getUsername());
                break; // جواب لازم ندارد

            // ---------- اکشن‌ها و همگام‌سازی مسابقه‌ی دونفره ----------
            case PLACE_ZOMBIE:
            case PLACE_PLANT:
            case STATE_UPDATE:
                // رله‌ی مستقیم به حریف؛ سرور محتوای زمین را نمی‌خواند
                matchmaking.relayToOpponent(sender.getUsername(), message);
                break; // جواب لازم ندارد

            case REACTION:
                // واکنش‌ها (متن/ایموجی/استیکر) — رله‌ی مستقیم به حریف + لاگِ عیب‌یابی: اگر موقعِ
                // فرستادنِ واکنش این خط توی کنسول دیده نشد، یعنی سرورِ در حال اجرا بیلدِ قدیمی است
                System.out.println("[SERVER] relay REACTION from " + sender.getUsername());
                matchmaking.relayToOpponent(sender.getUsername(), message);
                break; // جواب لازم ندارد

            case GAME_OVER:
                matchmaking.handleGameOver(sender.getUsername(), message);
                break; // جواب لازم ندارد

            default:
                // بازی دونفره و واکنش‌ها در قدم‌های بعدی اینجا اضافه می‌شوند
                System.out.println("[SERVER] received " + message.type + " - not implemented yet");
                respond(message, new Message(MessageType.ERROR,
                        "not implemented yet: " + message.type), sender);
        }
    }

    /** جواب با همان id درخواست فرستاده می‌شود تا کلاینت بتواند جواب را تشخیص دهد. */
    void respond(Message request, Message response, ClientHandler sender) {
        response.id = request.id;
        sender.send(response);
    }
}

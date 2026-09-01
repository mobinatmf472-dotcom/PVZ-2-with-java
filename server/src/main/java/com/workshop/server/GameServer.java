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

public class GameServer {

    private final Map<String, ClientHandler> onlineUsers = new ConcurrentHashMap<>();
    private final AccountService accountService = new AccountService();
    private final MatchmakingService matchmaking = new MatchmakingService(this, accountService);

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

    public void handle(Message message, ClientHandler sender) {
        if (message == null || message.type == null) return;

        if (handleMiscMessages(message, sender)) return;
        if (handleAccountMessages(message, sender)) return;
        if (handleMatchmakingMessages(message, sender)) return;
        if (handleGameplayMessages(message, sender)) return;

        System.out.println("[SERVER] received " + message.type + " - not implemented yet");
        respond(message, new Message(MessageType.ERROR, "not implemented yet: " + message.type), sender);
    }

    private boolean handleMiscMessages(Message message, ClientHandler sender) {
        switch (message.type) {
            case PING:
                respond(message, new Message(MessageType.PONG, "hello from server"), sender);
                return true;
            case LEADERBOARD_REQ:
                processLeaderboardReq(message, sender);
                return true;
            case SUBMIT_MIO_POINT:
                processSubmitMioPoint(message, sender);
                return true;
            default:
                return false;
        }
    }

    private boolean handleAccountMessages(Message message, ClientHandler sender) {
        switch (message.type) {
            case CHECK_USERNAME: processCheckUsername(message, sender); return true;
            case REGISTER: processRegister(message, sender); return true;
            case LOGIN: processLogin(message, sender); return true;
            case LOGOUT: processLogout(message, sender); return true;
            case SAVE_PROGRESS: processSaveProgress(message, sender); return true;
            case FORGOT_PASSWORD_INFO: processForgotPasswordInfo(message, sender); return true;
            case RESET_PASSWORD: processResetPassword(message, sender); return true;
            case UPDATE_USERNAME: processUpdateUsername(message, sender); return true;
            default: return false;
        }
    }

    private boolean handleMatchmakingMessages(Message message, ClientHandler sender) {
        switch (message.type) {
            case INVITE: matchmaking.handleInvite(message, sender); return true;
            case INVITE_REPLY: matchmaking.handleInviteReply(message, sender); return true;
            case RANDOM_MATCH: matchmaking.handleRandomMatch(message, sender); return true;
            case CANCEL_RANDOM_MATCH: matchmaking.handleCancelRandomMatch(message, sender); return true;
            case LEAVE_MATCH: matchmaking.handleLeaveMatch(sender.getUsername()); return true;
            default: return false;
        }
    }

    private boolean handleGameplayMessages(Message message, ClientHandler sender) {
        switch (message.type) {
            case PLACE_ZOMBIE:
            case PLACE_PLANT:
            case STATE_UPDATE:
                matchmaking.relayToOpponent(sender.getUsername(), message);
                return true;
            case REACTION:
                System.out.println("[SERVER] relay REACTION from " + sender.getUsername());
                matchmaking.relayToOpponent(sender.getUsername(), message);
                return true;
            case GAME_OVER:
                matchmaking.handleGameOver(sender.getUsername(), message);
                return true;
            default:
                return false;
        }
    }

    private void processCheckUsername(Message message, ClientHandler sender) {
        boolean available = accountService.isUsernameAvailable(message.payload);
        respond(message, new Message(MessageType.CHECK_USERNAME_RES, available ? "available" : "taken"), sender);
    }

    private void processRegister(Message message, ClientHandler sender) {
        PlayerDTO newPlayer = message.payloadAs(PlayerDTO.class);
        PlayerDTO saved = accountService.register(newPlayer);
        if (saved != null) {
            respond(message, Message.of(MessageType.REGISTER_OK, saved), sender);
        } else {
            respond(message, new Message(MessageType.REGISTER_FAIL, "username_taken_or_invalid"), sender);
        }
    }

    private void processLogin(Message message, ClientHandler sender) {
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
    }

    private void processLogout(Message message, ClientHandler sender) {
        onUserLoggedOut(message.payload);
        if (message.payload != null && message.payload.equals(sender.getUsername())) {
            sender.setUsername(null);
        }
    }

    private void processSaveProgress(Message message, ClientHandler sender) {
        PlayerDTO progress = message.payloadAs(PlayerDTO.class);
        boolean saved = accountService.saveProgress(progress);
        if (saved) {
            respond(message, new Message(MessageType.SAVE_PROGRESS_OK, null), sender);
        } else {
            respond(message, new Message(MessageType.ERROR, "save_failed"), sender);
        }
    }

    private void processForgotPasswordInfo(Message message, ClientHandler sender) {
        ForgotPasswordRequest request = message.payloadAs(ForgotPasswordRequest.class);
        int questionNumber = accountService.getSecurityQuestionNumber(
            request != null ? request.username : null,
            request != null ? request.email : null);
        if (questionNumber >= 0) {
            respond(message, new Message(MessageType.FORGOT_PASSWORD_INFO_RES, String.valueOf(questionNumber)), sender);
        } else if (questionNumber == -1) {
            respond(message, new Message(MessageType.ERROR, "user_not_found"), sender);
        } else {
            respond(message, new Message(MessageType.ERROR, "wrong_email"), sender);
        }
    }

    private void processResetPassword(Message message, ClientHandler sender) {
        ResetPasswordRequest request = message.payloadAs(ResetPasswordRequest.class);
        boolean done = request != null && accountService.resetPassword(
            request.username, request.answer, request.newPassword);
        respond(message, new Message(done ? MessageType.RESET_OK : MessageType.RESET_FAIL,
            done ? null : "wrong_answer_or_user"), sender);
    }

    private void processUpdateUsername(Message message, ClientHandler sender) {
        UpdateUsernameRequest request = message.payloadAs(UpdateUsernameRequest.class);
        boolean done = request != null && accountService.updateUsername(
            request.oldUsername, request.newUsername);

        if (done) {
            ClientHandler handler = onlineUsers.remove(request.oldUsername);
            if (handler != null) {
                handler.setUsername(request.newUsername);
                onlineUsers.put(request.newUsername, handler);
            }
        }
        respond(message, new Message(MessageType.UPDATE_USERNAME_RES, done ? "ok" : "failed"), sender);
    }

    private void processLeaderboardReq(Message message, ClientHandler sender) {
        LeaderboardResponse body = new LeaderboardResponse();
        body.players = accountService.loadLeaderboardEntries();
        respond(message, Message.of(MessageType.LEADERBOARD_RES, body), sender);
    }

    private void processSubmitMioPoint(Message message, ClientHandler sender) {
        MioPointSubmitRequest request = message.payloadAs(MioPointSubmitRequest.class);
        String username = sender.getUsername();
        MioPointSubmitResponse result = (username == null || request == null)
            ? null
            : accountService.submitMioPointScore(username, request.score);
        if (result != null) {
            respond(message, Message.of(MessageType.SUBMIT_MIO_POINT_RES, result), sender);
        } else {
            respond(message, new Message(MessageType.ERROR, "submit_score_failed"), sender);
        }
    }

    void respond(Message request, Message response, ClientHandler sender) {
        response.id = request.id;
        sender.send(response);
    }
}

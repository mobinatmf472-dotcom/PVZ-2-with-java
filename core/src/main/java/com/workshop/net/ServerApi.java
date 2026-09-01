package com.workshop.net;

import com.workshop.ObjectDTO.PlayerDTO;
import com.workshop.net.payload.ForgotPasswordRequest;
import com.workshop.net.payload.InviteReply;
import com.workshop.net.payload.InviteRequest;
import com.workshop.net.payload.GameOverPayload;
import com.workshop.net.payload.GameSnapshot;
import com.workshop.net.payload.ReactionPayload;
import com.workshop.net.payload.InviteResult;
import com.workshop.net.payload.VersusAction;
import com.workshop.net.payload.LeaderboardEntry;
import com.workshop.net.payload.LeaderboardResponse;
import com.workshop.net.payload.LoginRequest;
import com.workshop.net.payload.MioPointSubmitRequest;
import com.workshop.net.payload.MioPointSubmitResponse;
import com.workshop.net.payload.ResetPasswordRequest;
import com.workshop.net.payload.UpdateUsernameRequest;

import java.util.Collections;
import java.util.List;


public class ServerApi {

    private static final long TIMEOUT_MS = 5000;

    private static NetworkClient client() {
        return NetworkClient.getInstance();
    }

    public static boolean isConnected() {
        return client().isConnected();
    }

    public static boolean connect(String host, int port) {
        return client().connect(host, port);
    }


    public static Boolean checkUsernameAvailable(String username) {
        Message response = client().request(new Message(MessageType.CHECK_USERNAME, username), TIMEOUT_MS);
        if (response == null || response.type != MessageType.CHECK_USERNAME_RES) return null;
        return "available".equals(response.payload);
    }

    public static class RegisterResult {
        public boolean success;
        public String error;
        public PlayerDTO player;
    }


    public static RegisterResult register(PlayerDTO newPlayer) {
        RegisterResult result = new RegisterResult();
        Message response = client().request(Message.of(MessageType.REGISTER, newPlayer), TIMEOUT_MS);
        if (response == null) {
            result.error = "no_connection";
            return result;
        }
        result.success = response.type == MessageType.REGISTER_OK;
        if (result.success) {
            result.player = response.payloadAs(PlayerDTO.class);
        } else {
            result.error = response.payload;
        }
        return result;
    }

    public static class LoginResult {
        public boolean success;
        public String error;
        public PlayerDTO player;
    }

    public static LoginResult login(String username, String password) {
        LoginResult result = new LoginResult();
        Message response = client().request(
                Message.of(MessageType.LOGIN, new LoginRequest(username, password)), TIMEOUT_MS);
        if (response == null) {
            result.error = "no_connection";
            return result;
        }
        result.success = response.type == MessageType.LOGIN_OK;
        if (result.success) {
            result.player = response.payloadAs(PlayerDTO.class);
        } else {
            result.error = response.payload;
        }
        return result;
    }


    public static void logout(String username) {
        client().sendOnly(new Message(MessageType.LOGOUT, username));
    }


    public static boolean saveProgress(PlayerDTO playerDTO) {
        Message response = client().request(Message.of(MessageType.SAVE_PROGRESS, playerDTO), TIMEOUT_MS);
        return response != null && response.type == MessageType.SAVE_PROGRESS_OK;
    }

    public static class ForgotResult {
        public Integer questionNumber;
        public String error;
    }


    public static ForgotResult fetchSecurityQuestion(String username, String email) {
        ForgotResult result = new ForgotResult();
        Message response = client().request(
                Message.of(MessageType.FORGOT_PASSWORD_INFO, new ForgotPasswordRequest(username, email)), TIMEOUT_MS);
        if (response == null) return result;
        if (response.type == MessageType.FORGOT_PASSWORD_INFO_RES) {
            try {
                result.questionNumber = Integer.parseInt(response.payload);
            } catch (Exception ignored) {
                result.error = "bad_response";
            }
        } else {
            result.error = response.payload;
        }
        return result;
    }


    public static boolean resetPassword(String username, String answer, String newPassword) {
        Message response = client().request(
                Message.of(MessageType.RESET_PASSWORD,
                    new ResetPasswordRequest(username, answer, newPassword)), TIMEOUT_MS);
        return response != null && response.type == MessageType.RESET_OK;
    }


    public static boolean updateUsername(String oldUsername, String newUsername) {
        Message response = client().request(
                Message.of(MessageType.UPDATE_USERNAME,
                    new UpdateUsernameRequest(oldUsername, newUsername)), TIMEOUT_MS);
        return response != null && response.type == MessageType.UPDATE_USERNAME_RES && "ok".equals(response.payload);
    }


    public static List<LeaderboardEntry> fetchLeaderboard() {
        Message response = client().request(new Message(MessageType.LEADERBOARD_REQ, null), TIMEOUT_MS);
        if (response == null || response.type != MessageType.LEADERBOARD_RES) return Collections.emptyList();
        LeaderboardResponse body = response.payloadAs(LeaderboardResponse.class);
        return body != null && body.players != null ? body.players : Collections.emptyList();
    }

    public static InviteResult invite(String targetUsername) {
        Message response = client().request(
                Message.of(MessageType.INVITE, new InviteRequest(targetUsername)), TIMEOUT_MS);
        if (response == null) {
            return new InviteResult(InviteResult.NO_CONNECTION, targetUsername, null);
        }
        if (response.type == MessageType.INVITE_RESULT) {
            InviteResult result = response.payloadAs(InviteResult.class);
            return result != null ? result : new InviteResult("error", targetUsername, null);
        }
        return new InviteResult(response.payload != null ? response.payload : "error", targetUsername, null);
    }

    public static void replyInvite(String inviteId, boolean accepted) {
        client().sendOnly(Message.of(MessageType.INVITE_REPLY, new InviteReply(inviteId, accepted)));
    }

    public static String joinRandomQueue() {
        Message response = client().request(new Message(MessageType.RANDOM_MATCH, null), TIMEOUT_MS);
        if (response == null) return InviteResult.NO_CONNECTION;
        if (response.type == MessageType.MATCH_WAIT) return "waiting";
        return response.payload != null ? response.payload : "error";
    }

    public static void cancelRandomQueue() {
        client().sendOnly(new Message(MessageType.CANCEL_RANDOM_MATCH, null));
    }

    public static void leaveMatch() {
        client().sendOnly(new Message(MessageType.LEAVE_MATCH, null));
    }

    public static void sendPlaceZombie(String zombieType, int row, int col) {
        client().sendOnly(Message.of(MessageType.PLACE_ZOMBIE, VersusAction.zombie(zombieType, row, col)));
    }


    public static void sendPlacePlant(String plantType, int row, int col) {
        client().sendOnly(Message.of(MessageType.PLACE_PLANT, VersusAction.plant(plantType, row, col)));
    }


    public static void sendCollectSun(int row, int col) {
        client().sendOnly(Message.of(MessageType.COLLECT_SUN, VersusAction.tile(row, col)));
    }


    public static void sendGameSnapshot(GameSnapshot snapshot) {
        client().sendOnly(Message.of(MessageType.STATE_UPDATE, snapshot));
    }


    public static void sendReaction(String kind, String value) {
        client().sendOnly(Message.of(MessageType.REACTION, ReactionPayload.of(kind, value)));
    }


    public static void sendGameOver(String winnerUsername, String reason) {
        client().sendOnly(Message.of(MessageType.GAME_OVER, new GameOverPayload(winnerUsername, reason)));
    }

    public static class MioPointSubmitResult {
        public int bestScore;
        public int previousBest;
        public boolean newRecord;
    }

    public static MioPointSubmitResult submitMioPointScore(int score) {
        Message response = client().request(
                Message.of(MessageType.SUBMIT_MIO_POINT, new MioPointSubmitRequest(score)), TIMEOUT_MS);
        if (response == null || response.type != MessageType.SUBMIT_MIO_POINT_RES) return null;
        MioPointSubmitResponse body = response.payloadAs(MioPointSubmitResponse.class);
        if (body == null) return null;
        MioPointSubmitResult result = new MioPointSubmitResult();
        result.bestScore = body.bestScore;
        result.previousBest = body.previousBest;
        result.newRecord = body.newRecord;
        return result;
    }
}

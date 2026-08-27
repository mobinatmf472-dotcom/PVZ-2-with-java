package com.workshop.server;

import com.workshop.net.Message;
import com.workshop.net.MessageType;
import com.workshop.net.payload.InviteIncoming;
import com.workshop.net.payload.InviteReply;
import com.workshop.net.payload.InviteRequest;
import com.workshop.net.payload.InviteResult;
import com.workshop.net.payload.GameOverPayload;
import com.workshop.net.payload.MatchFound;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * سیستم انتخاب رقیب (فاز ۳).
 *
 * دو راه ورود به مینی‌گیم دونفره «من، زامبی» وجود دارد:
 *
 *  1) دعوت کاربر مشخص (INVITE):
 *     - اگر نام کاربری وجود نداشته باشد -> not_found
 *     - اگر وجود دارد ولی آنلاین نیست -> offline
 *     - اگر درگیر دعوت/مسابقه‌ی دیگری است -> busy
 *     - وگرنه برای او INVITE_INCOMING پوش می‌شود (پاپ‌آپ تایید/رد)
 *     - با تایید -> برای هر دو نفر MATCH_FOUND فرستاده می‌شود
 *     - با رد -> برای دعوت‌کننده INVITE_RESULT=rejected فرستاده می‌شود
 *
 *  2) بازی تصادفی (RANDOM_MATCH):
 *     - اگر کسی از قبل در صف باشد، همان دو نفر وارد مسابقه می‌شوند
 *     - وگرنه کاربر در صف منتظر می‌ماند (MATCH_WAIT)
 *
 * تقسیم نقش: دعوت‌کننده (یا نفر دومِ صف) زامبی می‌شود و نفر مقابل گیاه‌ها.
 *
 * همه‌ی متدهای عمومی synchronized هستند چون چند ClientHandler هم‌زمان صدایشان می‌زنند.
 */
public class MatchmakingService {

    /** مهلت جواب دادن به یک دعوت (ثانیه). */
    public static final int INVITE_TIMEOUT_SECONDS = 45;

    private final GameServer server;
    private final AccountService accountService;

    /** inviteId -> دعوت معلق */
    private final Map<String, PendingInvite> pendingInvites = new ConcurrentHashMap<>();

    /** صف انتطار بازی تصادفی (نام کاربری‌ها به ترتیب ورود) */
    private final Deque<String> randomQueue = new ArrayDeque<>();

    /** نام کاربری -> مسابقه‌ی فعالش (برای تشخیص busy و فازهای بعد) */
    private final Map<String, ActiveMatch> matchByUser = new ConcurrentHashMap<>();

    public MatchmakingService(GameServer server, AccountService accountService) {
        this.server = server;
        this.accountService = accountService;
    }

    // ---------------- دعوت کاربر مشخص ----------------

    public synchronized void handleInvite(Message message, ClientHandler sender) {
        cleanupExpiredInvites();

        InviteRequest request = message.payloadAs(InviteRequest.class);
        String from = sender.getUsername();
        String target = (request == null || request.targetUsername == null)
                ? null : request.targetUsername.trim();

        if (from == null) {
            replyInviteResult(message, sender, InviteResult.NOT_LOGGED_IN, target, null);
            return;
        }
        if (target == null || target.isEmpty()) {
            replyInviteResult(message, sender, InviteResult.NOT_FOUND, target, null);
            return;
        }
        if (target.equals(from)) {
            replyInviteResult(message, sender, InviteResult.SELF, target, null);
            return;
        }
        if (accountService.isUsernameAvailable(target)) {
            // اگر نام کاربری آزاد است یعنی چنین کاربری وجود ندارد
            replyInviteResult(message, sender, InviteResult.NOT_FOUND, target, null);
            return;
        }
        if (!server.isOnline(target)) {
            replyInviteResult(message, sender, InviteResult.OFFLINE, target, null);
            return;
        }
        if (isBusy(target) || hasOpenInviteFor(target)) {
            replyInviteResult(message, sender, InviteResult.BUSY, target, null);
            return;
        }
        if (isBusy(from)) {
            replyInviteResult(message, sender, InviteResult.BUSY, target, null);
            return;
        }

        // از صف تصادفی خارج می‌شویم تا دو مسابقه هم‌زمان نگیریم
        randomQueue.remove(from);

        String inviteId = UUID.randomUUID().toString();
        pendingInvites.put(inviteId, new PendingInvite(inviteId, from, target));

        replyInviteResult(message, sender, InviteResult.SENT, target, inviteId);

        ClientHandler targetHandler = server.getOnlineUser(target);
        if (targetHandler != null) {
            targetHandler.send(Message.of(MessageType.INVITE_INCOMING,
                    new InviteIncoming(inviteId, from, INVITE_TIMEOUT_SECONDS)));
        }
        System.out.println("[SERVER] invite " + from + " -> " + target + " (" + inviteId + ")");
    }

    public synchronized void handleInviteReply(Message message, ClientHandler sender) {
        cleanupExpiredInvites();

        InviteReply reply = message.payloadAs(InviteReply.class);
        if (reply == null || reply.inviteId == null) return;

        PendingInvite invite = pendingInvites.remove(reply.inviteId);
        if (invite == null) return; // منقضی شده یا تکراری است

        String responder = sender.getUsername();
        if (responder == null || !responder.equals(invite.toUsername)) return; // جواب از طرف اشتباه

        ClientHandler inviterHandler = server.getOnlineUser(invite.fromUsername);

        if (!reply.accepted) {
            if (inviterHandler != null) {
                inviterHandler.send(Message.of(MessageType.INVITE_RESULT,
                        new InviteResult(InviteResult.REJECTED, invite.toUsername, invite.inviteId)));
            }
            System.out.println("[SERVER] invite rejected by " + invite.toUsername);
            return;
        }

        if (inviterHandler == null) {
            // دعوت‌کننده در فاصله‌ی جواب دادن قطع شده است
            sender.send(Message.of(MessageType.INVITE_RESULT,
                    new InviteResult(InviteResult.EXPIRED, invite.fromUsername, invite.inviteId)));
            return;
        }

        // دعوت‌کننده = زامبی، دعوت‌شده = گیاه‌ها
        startMatch(invite.fromUsername, invite.toUsername, "invite");
    }

    // ---------------- بازی تصادفی ----------------

    public synchronized void handleRandomMatch(Message message, ClientHandler sender) {
        String username = sender.getUsername();
        if (username == null) {
            server.respond(message, new Message(MessageType.ERROR, InviteResult.NOT_LOGGED_IN), sender);
            return;
        }
        if (isBusy(username)) {
            server.respond(message, new Message(MessageType.ERROR, InviteResult.BUSY), sender);
            return;
        }

        // اولین نفرِ معتبر در صف را پیدا می‌کنیم
        while (!randomQueue.isEmpty()) {
            String waiting = randomQueue.peekFirst();
            if (waiting == null || waiting.equals(username) || !server.isOnline(waiting) || isBusy(waiting)) {
                randomQueue.pollFirst();
                if (waiting != null && waiting.equals(username)) {
                    continue; // خودمان دوبار در صف بودیم؛ حذف شد، برو سراغ بعدی
                }
                continue;
            }

            randomQueue.pollFirst();
            server.respond(message, new Message(MessageType.MATCH_WAIT, "matched"), sender);
            // نفری که زودتر در صف بود = گیاه‌ها، تازه‌وارد = زامبی
            startMatch(username, waiting, "random");
            return;
        }

        if (!randomQueue.contains(username)) {
            randomQueue.addLast(username);
        }
        server.respond(message, new Message(MessageType.MATCH_WAIT, "waiting"), sender);
        System.out.println("[SERVER] " + username + " joined random queue (size=" + randomQueue.size() + ")");
    }

    public synchronized void handleCancelRandomMatch(Message message, ClientHandler sender) {
        String username = sender.getUsername();
        if (username != null) {
            randomQueue.remove(username);
            System.out.println("[SERVER] " + username + " left random queue");
        }
        server.respond(message, new Message(MessageType.MATCH_CANCEL_OK, null), sender);
    }

    /** خروج داوطلبانه از مسابقه: هر دو بازیکن آزاد می‌شوند تا بتوانند دوباره دعوت/صف کنند. */
    public synchronized void handleLeaveMatch(String username) {
        if (username == null) return;
        ActiveMatch match = matchByUser.remove(username);
        if (match != null) {
            matchByUser.remove(match.plantsUsername);
            matchByUser.remove(match.zombieUsername);
            System.out.println("[SERVER] match ended by " + username + " id=" + match.matchId);
        }
    }

    // ---------------- رله‌ی پیام‌های داخل مسابقه ----------------

    /** پیام‌های اکشن/اسنپ‌شات را بدون خواندن محتوا به حریفِ داخل همان مسابقه می‌رساند. */
    public void relayToOpponent(String fromUsername, Message message) {
        if (fromUsername == null || message == null) return;
        ActiveMatch match = matchByUser.get(fromUsername);
        if (match == null) return;
        String opponent = match.opponentOf(fromUsername);
        ClientHandler target = opponent != null ? server.getOnlineUser(opponent) : null;
        if (target != null) {
            message.id = null; // به‌عنوان پیام پوش برسد نه جواب یک درخواست
            target.send(message);
        }
    }

    /** پایان مسابقه: رله به حریف + ثبت برد برای برنده + آزادسازی هر دو بازیکن. */
    public synchronized void handleGameOver(String username, Message message) {
        ActiveMatch match = matchByUser.get(username);
        GameOverPayload payload = message != null ? message.payloadAs(GameOverPayload.class) : null;

        String opponent = match != null ? match.opponentOf(username) : null;
        ClientHandler opponentHandler = opponent != null ? server.getOnlineUser(opponent) : null;
        if (opponentHandler != null) {
            message.id = null;
            opponentHandler.send(message);
        }

        // ثبت برد طبق سند: «مینی‌گیم‌های برده‌شده»‌ی کاربرِ برنده یکی زیاد می‌شود.
        // فقط وقتی مسابقه هنوز باز است (match != null)؛ وگرنه با دو پیامِ GAME_OVERِ پشت‌سرهم
        // (مثلاً بردِ طبیعی و ترکِ هم‌زمانِ حریف) برد دو بار ثبت می‌شد
        if (match != null && payload != null && payload.winnerUsername != null) {
            accountService.incrementPassedMinigames(payload.winnerUsername);
        }
        if (match != null) endMatch(match.matchId);
        System.out.println("[SERVER] game over, winner="
                + (payload != null ? payload.winnerUsername : "?"));
    }

    // ---------------- قطع اتصال / خروج ----------------

    /** پاکسازی وقتی کاربری آفلاین می‌شود: خروج از صف، لغو دعوت‌های بازش و پایان مسابقه‌اش. */
    public synchronized void onUserOffline(String username) {
        if (username == null) return;
        randomQueue.remove(username);

        // اگر وسط مسابقه قطع شد، حریف برنده اعلام می‌شود و مسابقه بسته می‌شود
        ActiveMatch activeMatch = matchByUser.remove(username);
        if (activeMatch != null) {
            String opponent = activeMatch.opponentOf(username);
            matchByUser.remove(activeMatch.plantsUsername);
            matchByUser.remove(activeMatch.zombieUsername);
            if (opponent != null) {
                ClientHandler opponentHandler = server.getOnlineUser(opponent);
                if (opponentHandler != null) {
                    opponentHandler.send(Message.of(MessageType.GAME_OVER,
                            new GameOverPayload(opponent, GameOverPayload.REASON_OPPONENT_LEFT)));
                }
                accountService.incrementPassedMinigames(opponent);
            }
        }

        Iterator<Map.Entry<String, PendingInvite>> iterator = pendingInvites.entrySet().iterator();
        while (iterator.hasNext()) {
            PendingInvite invite = iterator.next().getValue();
            if (username.equals(invite.fromUsername) || username.equals(invite.toUsername)) {
                iterator.remove();
                String other = username.equals(invite.fromUsername) ? invite.toUsername : invite.fromUsername;
                ClientHandler otherHandler = server.getOnlineUser(other);
                if (otherHandler != null) {
                    otherHandler.send(Message.of(MessageType.INVITE_RESULT,
                            new InviteResult(InviteResult.EXPIRED, username, invite.inviteId)));
                }
            }
        }
    }

    // ---------------- ابزارهای داخلی ----------------

    /** ساخت مسابقه و اطلاع به هر دو طرف؛ نقشِ زامبی/گیاه کاملاً تصادفی تعیین می‌شود. */
    private void startMatch(String firstUser, String secondUser, String matchType) {
        // طبق خواسته‌ی کاربر: سمتِ هر بازیکن رندوم است (نه اینکه ��عوت‌کننده حتماً زامبی باشد)
        boolean firstIsZombie = Math.random() < 0.5;
        String zombieUser = firstIsZombie ? firstUser : secondUser;
        String plantsUser = firstIsZombie ? secondUser : firstUser;
        String matchId = UUID.randomUUID().toString();
        ActiveMatch match = new ActiveMatch(matchId, plantsUser, zombieUser);
        matchByUser.put(plantsUser, match);
        matchByUser.put(zombieUser, match);

        ClientHandler zombieHandler = server.getOnlineUser(zombieUser);
        ClientHandler plantsHandler = server.getOnlineUser(plantsUser);

        if (zombieHandler != null) {
            zombieHandler.send(Message.of(MessageType.MATCH_FOUND, new MatchFound(
                    matchId, plantsUser, MatchFound.ROLE_ZOMBIE, plantsUser, zombieUser, matchType)));
        }
        if (plantsHandler != null) {
            plantsHandler.send(Message.of(MessageType.MATCH_FOUND, new MatchFound(
                    matchId, zombieUser, MatchFound.ROLE_PLANTS, plantsUser, zombieUser, matchType)));
        }
        System.out.println("[SERVER] match started (" + matchType + "): zombie=" + zombieUser
                + " plants=" + plantsUser + " id=" + matchId);
    }

    /** مسابقه‌ی فعال یک کاربر (فاز بعدی: همگام‌سازی زمین بازی). */
    public ActiveMatch getMatchOf(String username) {
        return username == null ? null : matchByUser.get(username);
    }

    /** پایان مسابقه و آزادسازی دو بازیکن. */
    public synchronized void endMatch(String matchId) {
        if (matchId == null) return;
        matchByUser.entrySet().removeIf(entry -> matchId.equals(entry.getValue().matchId));
    }

    private boolean isBusy(String username) {
        return matchByUser.containsKey(username);
    }

    private boolean hasOpenInviteFor(String username) {
        for (PendingInvite invite : pendingInvites.values()) {
            if (username.equals(invite.toUsername) || username.equals(invite.fromUsername)) return true;
        }
        return false;
    }

    private void cleanupExpiredInvites() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<String, PendingInvite>> iterator = pendingInvites.entrySet().iterator();
        while (iterator.hasNext()) {
            PendingInvite invite = iterator.next().getValue();
            if (now - invite.createdAt > INVITE_TIMEOUT_SECONDS * 1000L) {
                iterator.remove();
                ClientHandler inviter = server.getOnlineUser(invite.fromUsername);
                if (inviter != null) {
                    inviter.send(Message.of(MessageType.INVITE_RESULT,
                            new InviteResult(InviteResult.EXPIRED, invite.toUsername, invite.inviteId)));
                }
            }
        }
    }

    private void replyInviteResult(Message request, ClientHandler sender,
                                   String status, String target, String inviteId) {
        server.respond(request, Message.of(MessageType.INVITE_RESULT,
                new InviteResult(status, target, inviteId)), sender);
    }

    /** یک دعوتِ منتطرِ جواب. */
    private static class PendingInvite {
        final String inviteId;
        final String fromUsername;
        final String toUsername;
        final long createdAt = System.currentTimeMillis();

        PendingInvite(String inviteId, String fromUsername, String toUsername) {
            this.inviteId = inviteId;
            this.fromUsername = fromUsername;
            this.toUsername = toUsername;
        }
    }

    /** یک مسابقه‌ی فعال بین دو بازیکن. */
    public static class ActiveMatch {
        public final String matchId;
        public final String plantsUsername;
        public final String zombieUsername;

        ActiveMatch(String matchId, String plantsUsername, String zombieUsername) {
            this.matchId = matchId;
            this.plantsUsername = plantsUsername;
            this.zombieUsername = zombieUsername;
        }

        public String opponentOf(String username) {
            if (plantsUsername.equals(username)) return zombieUsername;
            if (zombieUsername.equals(username)) return plantsUsername;
            return null;
        }
    }
}

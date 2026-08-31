package com.workshop.services;

import com.workshop.net.Message;
import com.workshop.net.NetworkClient;
import com.workshop.net.ServerApi;
import com.workshop.net.payload.InviteIncoming;
import com.workshop.net.payload.InviteResult;
import com.workshop.net.payload.MatchFound;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * لایه‌ی میانی سیستم انتخاب رقیب سمت کلاینت.
 *
 * دو کار می‌کند:
 *  1) پیام‌های «پوش» سرور (دعوت ورودی، نتیجه‌ی دعوت، شکل‌گرفتن مسابقه) را
 *     از NetworkClient می‌گیرد و در صف‌های جداگانه می‌ریزد تا لایه‌ی گرافیکی بخواند.
 *  2) درخواست‌های شبکه‌ای را روی ترد جداگانه می‌فرستد تا تردِ رندر بازی قفل نشود.
 *
 * متد update() باید هر فریم صدا زده شود (در MultiplayerUi.update() انجام می‌شود).
 */
public class MultiplayerService {

    private static final MultiplayerService INSTANCE = new MultiplayerService();

    public static MultiplayerService getInstance() {
        return INSTANCE;
    }

    private final Queue<InviteIncoming> incomingInvites = new ConcurrentLinkedQueue<>();
    private final Queue<InviteResult> inviteResults = new ConcurrentLinkedQueue<>();
    private final Queue<MatchFound> foundMatches = new ConcurrentLinkedQueue<>();
    /** پیام‌های دیگر (STATE_UPDATE / REACTION / GAME_OVER) برای قدم بعدی */
    private final Queue<Message> gamePushes = new ConcurrentLinkedQueue<>();

    private volatile boolean inRandomQueue = false;

    private MultiplayerService() {
    }

    /** خواندن همه‌ی پیام‌های پوشِ رسیده و دسته‌بندی آنها. */
    public void update() {
        NetworkClient client = NetworkClient.getInstance();
        Message message;
        while ((message = client.pollPush()) != null) {
            route(message);
        }
    }

    private void route(Message message) {
        if (message.type == null) return;
        switch (message.type) {
            case INVITE_INCOMING: {
                InviteIncoming invite = message.payloadAs(InviteIncoming.class);
                if (invite != null) incomingInvites.offer(invite);
                break;
            }
            case INVITE_RESULT: {
                InviteResult result = message.payloadAs(InviteResult.class);
                if (result != null) inviteResults.offer(result);
                break;
            }
            case MATCH_FOUND: {
                MatchFound found = message.payloadAs(MatchFound.class);
                if (found != null) {
                    inRandomQueue = false;
                    foundMatches.offer(found);
                }
                break;
            }
            default:
                gamePushes.offer(message);
        }
    }

    // ---------------- خواندن رویدادها ----------------

    public InviteIncoming pollIncomingInvite() {
        return incomingInvites.poll();
    }

    public InviteResult pollInviteResult() {
        return inviteResults.poll();
    }

    public MatchFound pollMatchFound() {
        return foundMatches.poll();
    }

    /** برای قدم بعدی (همگام‌سازی بازی دونفره). */
    public Message pollGamePush() {
        return gamePushes.poll();
    }

    public boolean isInRandomQueue() {
        return inRandomQueue;
    }

    // ---------------- ارسال درخواست‌ها (غیرهم‌زمان) ----------------

    /** دعوت کاربر مشخص؛ نتیجه در صف inviteResults قرار می‌گیرد. */
    public void sendInviteAsync(final String targetUsername) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                InviteResult result;
                try {
                    result = ServerApi.invite(targetUsername);
                } catch (Exception exception) {
                    result = new InviteResult(InviteResult.NO_CONNECTION, targetUsername, null);
                }
                if (result == null) {
                    result = new InviteResult(InviteResult.NO_CONNECTION, targetUsername, null);
                }
                inviteResults.offer(result);
            }
        }, "invite-sender").start();
    }

    /** تایید/رد دعوتِ دریافتی. */
    public void replyInviteAsync(final String inviteId, final boolean accepted) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    ServerApi.replyInvite(inviteId, accepted);
                } catch (Exception ignored) {
                }
            }
        }, "invite-reply").start();
    }

    /** ورود به صف انتطار؛ وضعیت به‌صورت InviteResult در صف نتایج می‌افتد. */
    public void joinRandomQueueAsync() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String status;
                try {
                    status = ServerApi.joinRandomQueue();
                } catch (Exception exception) {
                    status = InviteResult.NO_CONNECTION;
                }
                inRandomQueue = "waiting".equals(status) || "matched".equals(status);
                inviteResults.offer(new InviteResult(status, null, null));
            }
        }, "random-queue").start();
    }

    /** خروج از صف انتطار. */
    public void cancelRandomQueueAsync() {
        inRandomQueue = false;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    ServerApi.cancelRandomQueue();
                } catch (Exception ignored) {
                }
            }
        }, "random-queue-cancel").start();
    }

    /** برای خروج/لاگ‌اوت: پاک کردن همه‌ی صف‌ها. */
    public void reset() {
        incomingInvites.clear();
        inviteResults.clear();
        foundMatches.clear();
        gamePushes.clear();
        inRandomQueue = false;
    }
}

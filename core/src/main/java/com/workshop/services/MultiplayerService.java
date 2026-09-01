package com.workshop.services;

import com.workshop.net.Message;
import com.workshop.net.NetworkClient;
import com.workshop.net.ServerApi;
import com.workshop.net.payload.InviteIncoming;
import com.workshop.net.payload.InviteResult;
import com.workshop.net.payload.MatchFound;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;


public class MultiplayerService {

    private static final MultiplayerService INSTANCE = new MultiplayerService();

    public static MultiplayerService getInstance() {
        return INSTANCE;
    }

    private final Queue<InviteIncoming> incomingInvites = new ConcurrentLinkedQueue<>();
    private final Queue<InviteResult> inviteResults = new ConcurrentLinkedQueue<>();
    private final Queue<MatchFound> foundMatches = new ConcurrentLinkedQueue<>();

    private final Queue<Message> gamePushes = new ConcurrentLinkedQueue<>();

    private volatile boolean inRandomQueue = false;

    private MultiplayerService() {
    }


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

    public InviteIncoming pollIncomingInvite() {
        return incomingInvites.poll();
    }

    public InviteResult pollInviteResult() {
        return inviteResults.poll();
    }

    public MatchFound pollMatchFound() {
        return foundMatches.poll();
    }

    public Message pollGamePush() {
        return gamePushes.poll();
    }

    public boolean isInRandomQueue() {
        return inRandomQueue;
    }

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

    public void reset() {
        incomingInvites.clear();
        inviteResults.clear();
        foundMatches.clear();
        gamePushes.clear();
        inRandomQueue = false;
    }
}

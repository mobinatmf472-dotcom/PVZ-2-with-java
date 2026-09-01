package com.workshop.views.multiplayer;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.workshop.models.multiplayer.MatchSession;
import com.workshop.net.payload.InviteIncoming;
import com.workshop.net.payload.InviteResult;
import com.workshop.net.payload.MatchFound;
import com.workshop.services.MultiplayerService;
import com.workshop.views.Uimanager;


public class MultiplayerUi {


    public interface Listener {
        void onInviteResult(InviteResult result);

        void onMatchFound(MatchFound match);
    }

    private static Listener listener;
    private static boolean invitePopupOpen = false;

    private MultiplayerUi() {
    }

    public static void setListener(Listener newListener) {
        listener = newListener;
    }

    public static void clearListener(Listener oldListener) {
        if (listener == oldListener) listener = null;
    }


    public static void update() {
        MultiplayerService service = MultiplayerService.getInstance();
        service.update();

        Stage stage = Uimanager.getCurrentStage();

        InviteResult result;
        while ((result = service.pollInviteResult()) != null) {
            if (listener != null) {
                listener.onInviteResult(result);
            } else if (stage != null && isNoteworthy(result.status)) {
                Uimanager.showToast(stage, describe(result), true);
            }
        }

        MatchFound match;
        while ((match = service.pollMatchFound()) != null) {
            handleMatchFound(match, stage);
        }

        InviteIncoming invite;
        while ((invite = service.pollIncomingInvite()) != null) {
            handleIncomingInvite(invite, stage);
        }
    }


    private static void handleIncomingInvite(final InviteIncoming invite, Stage stage) {

        if (stage == null || invitePopupOpen || MatchSession.isInMatch()) {
            MultiplayerService.getInstance().replyInviteAsync(invite.inviteId, false);
            return;
        }

        invitePopupOpen = true;
        Uimanager.showOverlay(stage, "Game Invitation", 460, false, new Uimanager.OverlayContent() {
            @Override
            public void build(Table content, final Runnable close) {
                Skin skin = Uimanager.getSkin();

                Label intro = new Label("You have been invited to a 2-player\nI, Zombie match by:", skin, "medium");
                intro.setAlignment(Align.center);
                content.add(intro).width(400).padBottom(12).row();

                content.add(nameBox(invite.fromUsername)).width(360).padBottom(12).row();

                Label hint = new Label("You will play as Plants, your rival as Zombies.", skin, "secondary");
                hint.setAlignment(Align.center);
                hint.setWrap(true);
                content.add(hint).width(400).padBottom(16).row();

                Table buttons = new Table();
                TextButton accept = new TextButton("Accept", skin, "green");
                TextButton decline = new TextButton("Decline", skin, "brown");
                accept.addListener(click(new Runnable() {
                    @Override
                    public void run() {
                        MultiplayerService.getInstance().replyInviteAsync(invite.inviteId, true);
                        invitePopupOpen = false;
                        close.run();
                    }
                }));
                decline.addListener(click(new Runnable() {
                    @Override
                    public void run() {
                        MultiplayerService.getInstance().replyInviteAsync(invite.inviteId, false);
                        invitePopupOpen = false;
                        close.run();
                    }
                }));
                buttons.add(accept).width(170).height(45).padRight(14);
                buttons.add(decline).width(170).height(45);
                content.add(buttons).row();
            }
        });
    }


    private static void handleMatchFound(final MatchFound match, Stage stage) {
        MatchSession.setCurrent(MatchSession.from(match));
        invitePopupOpen = false;
        if (listener != null) listener.onMatchFound(match);
        if (stage == null) return;

        Uimanager.showOverlay(stage, "Match Found!", 470, false, new Uimanager.OverlayContent() {
            @Override
            public void build(Table content, final Runnable close) {
                Skin skin = Uimanager.getSkin();
                Label intro = new Label("Your rival is ready:", skin, "medium");
                intro.setAlignment(Align.center);
                content.add(intro).width(410).padBottom(10).row();

                content.add(nameBox(match.opponentUsername)).width(380).padBottom(14).row();
                Label roles = new Label("You: " + roleLabel(match.yourRole)
                    + "     Rival: " + roleLabel(oppositeRole(match.yourRole)), skin, "medium");
                roles.setAlignment(Align.center);
                content.add(roles).width(410).padBottom(6).row();

                Label type = new Label("random".equals(match.matchType)
                    ? "Matched from the waiting queue"
                    : "Matched by direct invitation", skin, "secondary");
                type.setAlignment(Align.center);
                content.add(type).width(410).padBottom(18).row();

                Table buttons = new Table();
                TextButton start = new TextButton("Start Match", skin, "green");
                start.addListener(click(new Runnable() {
                    @Override
                    public void run() {
                        close.run();
                        startIZombieMatch();
                    }
                }));
                TextButton notNow = new TextButton("Not Now", skin, "brown");
                notNow.addListener(click(new Runnable() {
                    @Override
                    public void run() {
                        MatchSession.clearCurrent();
                        com.workshop.net.ServerApi.leaveMatch();
                        close.run();
                    }
                }));
                buttons.add(start).width(200).height(50).padRight(12);
                buttons.add(notNow).width(140).height(50);
                content.add(buttons).row();
            }
        });
    }


    private static void startIZombieMatch() {
        Uimanager.setScreen(new com.workshop.views.screens.IZombieVersusScreen(Uimanager.getMain()));
    }


    public static Table nameBox(String username) {
        Skin skin = Uimanager.getSkin();
        Table box = new Table();
        box.setBackground(skin.getDrawable("image_ui_if_bundle_reward1_bg_10"));
        Label name = new Label(username == null || username.isEmpty() ? "-" : username, skin, "big");
        name.setAlignment(Align.center);
        name.setColor(Color.WHITE);
        box.add(name).expandX().center().pad(14);
        return box;
    }

    public static String roleLabel(String role) {
        return MatchFound.ROLE_ZOMBIE.equals(role) ? "Zombies" : "Plants";
    }

    private static String oppositeRole(String role) {
        return MatchFound.ROLE_ZOMBIE.equals(role) ? MatchFound.ROLE_PLANTS : MatchFound.ROLE_ZOMBIE;
    }


    public static String describe(InviteResult result) {
        if (result == null || result.status == null) return "Unknown error.";
        String target = result.targetUsername == null ? "This player" : result.targetUsername;
        switch (result.status) {
            case InviteResult.SENT:
                return "Invitation sent to " + target + ".";
            case InviteResult.REJECTED:
                return target + " declined your invitation.";
            case InviteResult.EXPIRED:
                return "The invitation expired or " + target + " went offline.";
            case InviteResult.NOT_FOUND:
                return "No player found with this username.";
            case InviteResult.OFFLINE:
                return target + " is not online right now.";
            case InviteResult.BUSY:
                return target + " is already busy in another match.";
            case InviteResult.SELF:
                return "You cannot invite yourself.";
            case InviteResult.NOT_LOGGED_IN:
                return "You must be logged in to play online.";
            case InviteResult.NO_CONNECTION:
                return "No connection to the server.";
            case "waiting":
                return "Waiting in the queue for a rival...";
            default:
                return "Something went wrong: " + result.status;
        }
    }


    private static boolean isNoteworthy(String status) {
        return InviteResult.REJECTED.equals(status) || InviteResult.EXPIRED.equals(status);
    }

    private static ClickListener click(final Runnable action) {
        return new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        };
    }
}

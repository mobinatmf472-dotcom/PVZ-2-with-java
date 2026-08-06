package com.workshop.models.gameModels.entities;

import com.workshop.ObjectDTO.LawnMoverDTO;
import com.workshop.models.enums.messages.GameMechanismMessages;
import com.workshop.models.gameModels.Vec2;

import java.util.ArrayList;
import java.util.List;

public class LawnMover extends Entity implements Moveable {

    private int line;
    private double speed;
    private boolean isActive = false;
    private boolean isDestroyed = false;
    private final List<String> killedZombieNames = new ArrayList<>();

    public LawnMover(int line, double speed) {
        this.line = line;
        this.speed = speed;
        this.position = new Vec2(-100f, line * 100f);
    }

    @Override
    public void changePosition(Vec2 distance) {
        if (this.position != null && distance != null) {
            this.position = new Vec2(
                this.position.x + distance.x,
                this.position.y + distance.y
            );
        }
    }

    public void setActive(boolean flag) {
        this.isActive = flag;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    // ظاهر چمن‌زن بر اساس این استیت انتخاب می‌شود (ایستاده / در حال حرکت / نابودشده)
    public com.workshop.models.gameModels.enums.LawnMoverState getState() {
        if (isDestroyed) return com.workshop.models.gameModels.enums.LawnMoverState.DESTROYED;
        return isActive ? com.workshop.models.gameModels.enums.LawnMoverState.RUNNING
                : com.workshop.models.gameModels.enums.LawnMoverState.IDLE;
    }

    public void recordKilledZombie(String zombieName) {
        if (zombieName != null) killedZombieNames.add(zombieName);
    }

    public int getLine() {
        return line;
    }

    @Override
    public String update(float delta) {
        if (isDestroyed || !isActive || this.position == null) {
            return "";
        }

        // `speed` is expressed in the original per-tick units; scaling by
        // delta * TICKS_PER_SECOND turns it into a smooth, frame-rate independent
        // per-second motion without needing to touch every tuned speed value.
        changePosition(new Vec2((float) (speed * com.workshop.models.Game.TICKS_PER_SECOND * delta), 0));

        if (this.position.x > 1000) {
            isDestroyed = true;
            isActive = false;
            postKilledZombiesMessage();
        }

        return "";
    }

    // when the mower finishes its run, report every zombie it killed in one message
    private void postKilledZombiesMessage() {
        StringBuilder message = new StringBuilder();
        message.append(GameMechanismMessages.LAWN_MOWER_TRIGGERED.getFormatted(line));
        for (String zombieName : killedZombieNames) {
            message.append("- ").append(zombieName).append("\n");
        }
        killedZombieNames.clear();
        com.workshop.models.gameModels.CurrentGameData.postMessage(message.toString());
    }

    public double getSpeed() {
        return speed;
    }

    public LawnMoverDTO toDTO() {
        LawnMoverDTO dto = new LawnMoverDTO();

        dto.line = this.line;
        dto.speed = this.speed;
        dto.isActive = this.isActive;
        dto.isDestroyed = this.isDestroyed;

        if (this.position != null) {
            dto.x = this.position.x;
            dto.y = this.position.y;
        }

        return dto;
    }

    public void restoreFromDTO(LawnMoverDTO dto) {
        this.line = dto.line;
        this.speed = dto.speed;
        this.isActive = dto.isActive;
        this.isDestroyed = dto.isDestroyed;

        if (this.position == null) {
            this.position = new Vec2(dto.x, dto.y);
        } else {
            this.position.x = dto.x;
            this.position.y = dto.y;
        }
    }
}

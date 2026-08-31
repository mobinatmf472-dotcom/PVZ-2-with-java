package com.workshop.views.audio;

import com.workshop.models.gameModels.entities.projectile.Projectile;

public final class ProjectileAudioBridge implements Projectile.ProjectileSoundListener {

    private static boolean registered = false;

    private ProjectileAudioBridge() {
    }

    public static void register() {
        if (registered) return;
        Projectile.addSoundListener(new ProjectileAudioBridge());
        registered = true;
    }

    @Override
    public void onProjectileLaunched(Projectile projectile) {
        AudioManager.playSoundVaried(AudioManager.PROJECTILE_LAUNCH_SOUND);
    }

    @Override
    public void onProjectileHit(Projectile projectile) {
        AudioManager.playSoundVaried(AudioManager.PROJECTILE_HIT_SOUND);
    }
}

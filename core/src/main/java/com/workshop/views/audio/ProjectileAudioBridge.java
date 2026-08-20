package com.workshop.views.audio;

import com.workshop.models.gameModels.entities.projectile.Projectile;

/**
 * پلِ ناظرِ صوتیِ پروجکتایل‌ها بینِ مدل و صدا (الگوی Observer برای رعایتِ MVC):
 * ‌
 * مدل ({@link Projectile}) هیچ ارجاعی به AudioManager یا هر چیزی از لایه‌ی View ندارد؛ فقط
 * با پرتاب‌شدن/برخوردکردنِ هر پروجکتایل به ناظرهای ثبت‌شده (Projectile.ProjectileSoundListener)
 * خبر می‌دهد. این کلاس در لایه‌ی View همان ناظر است و تنها جایی است که واقعاً
 * AudioManager را برای افکت‌های صوتیِ پروجکتایل صدا می‌زند.
 * ‌
 * فقط باید یک‌بار در شروعِ بازی {@link #register()} صدا زده شود (مثلاً در Main.create()).
 */
public final class ProjectileAudioBridge implements Projectile.ProjectileSoundListener {

    private static boolean registered = false;

    private ProjectileAudioBridge() {
    }

    /** ثبتِ یک‌باره‌ی این ناظر روی Projectile. فراخوانی‌های بعدی هیچ کاری نمی‌کنند. */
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

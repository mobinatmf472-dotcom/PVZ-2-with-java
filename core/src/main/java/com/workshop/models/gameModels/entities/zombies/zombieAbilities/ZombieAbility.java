package com.workshop.models.gameModels.entities.zombies.zombieAbilities;

public interface ZombieAbility {
     void update(float delta);

     /**
      * زمان پخش انیمیشن کار خاص و cooldown بین دو بار انجام آن را برای همین نمونه تنظیم می‌کند.
      * مقدار {@code NaN} یعنی همان پیش‌فرض کلاس Ability دست‌نخورده بماند.
      * وقتی چند زامبی از یک کلاس Ability مشترک استفاده می‌کنند، هر نوع می‌تواند مقدار جدا داشته باشد.
      */
     default void configureTiming(float actionDurationSeconds, float cooldownSeconds) {
     }

     /**
      * نام کلیپ PAM که همین الان باید برای کار خاص پخش شود.
      * {@code null} یعنی انیماتور از نگاشت پیش‌فرض حالت USING_ABILITY استفاده کند.
      */
     default String getCurrentAnimClipName() {
          return null;
     }
}

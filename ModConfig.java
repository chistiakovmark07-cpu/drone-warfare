package com.silvxer.dronewarfare;

/** Простые настройки. Меняешь значение — пересобираешь мод. */
public final class ModConfig {
    private ModConfig() {}

    /** true = взрыв ломает блоки как TNT, false = только урон по существам + эффекты. */
    public static final boolean EXPLOSION_BREAKS_BLOCKS = false;

    /** Сила взрыва (TNT = 4.0). */
    public static final float EXPLOSION_POWER = 5.0f;

    /** Максимальная скорость, блоков за тик (1.4 = 28 блоков/сек ≈ 100 км/ч в масштабе игры). */
    public static final double MAX_SPEED = 1.4;

    /** Максимальное время полёта в тиках (20 тиков = 1 сек). */
    public static final int MAX_FLIGHT_TICKS = 20 * 180;

    /** Сколько тиков после запуска дрон летит по стартовой траектории (разгон). */
    public static final int LAUNCH_TICKS = 25;
}

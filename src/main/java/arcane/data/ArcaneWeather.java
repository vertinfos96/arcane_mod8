package arcane.data;

/**
 * Метель во время Арканной бури. Флаги выставляет клиент (см. ArcaneClient), а BiomeMixin
 * подменяет осадки на снег — только для отрисовки на клиентском потоке, поэтому на сервере
 * (молнии, тушение огня, наполнение котлов) всё работает как в обычную грозу.
 */
public final class ArcaneWeather {
	private ArcaneWeather() {
	}

	/** Поток клиента (отрисовка). Задаётся при запуске клиента; на выделенном сервере остаётся null. */
	public static volatile Thread clientThread;
	/** Идёт ли сейчас буря в мире клиента. */
	public static volatile boolean clientBlizzard;

	/** true — осадки в этой точке нужно рисовать снегом (в любом биоме, даже в пустыне). */
	public static boolean forceSnow() {
		return clientBlizzard && Thread.currentThread() == clientThread;
	}
}

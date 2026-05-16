package io.tennis_scoreboard.demo.payload;

/**
 * Абстрактный базовый класс для всех "полезных нагрузок", использующих UNION.
 */
public abstract class UnionInjectionPayload implements InjectionPayload {

    protected final int columnCount;

    public UnionInjectionPayload(int columnCount) {
        this.columnCount = columnCount;
    }

    /**
     * @return Готовая строка для UNION-инъекции.
     */
    @Override
    public abstract String get();
}
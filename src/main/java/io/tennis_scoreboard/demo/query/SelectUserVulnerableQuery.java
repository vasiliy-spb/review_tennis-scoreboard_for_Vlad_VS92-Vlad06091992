package io.tennis_scoreboard.demo.query;

import io.tennis_scoreboard.demo.payload.InjectionPayload;

/**
 * Имитирует уязвимый SELECT-запрос, который ищет пользователя по имени.
 */
public class SelectUserVulnerableQuery implements VulnerableQuery {

    private static final String QUERY_PART_1 = "SELECT * FROM demo_users WHERE demo_username = '";
    private static final String QUERY_PART_2 = "'";

    @Override
    public String getNormalQuery(String param) {
        // Экранируем кавычки для "безопасного" примера
        String escapedParam = param.replace("'", "''");
        return QUERY_PART_1 + escapedParam + QUERY_PART_2;
    }

    @Override
    public String getMaliciousQuery(InjectionPayload payload) {
        // Прямая конкатенация - суть уязвимости
        return QUERY_PART_1 + payload.get() + QUERY_PART_2;
    }
}

package io.tennis_scoreboard.demo.query;

import io.tennis_scoreboard.demo.payload.InjectionPayload;

/**
 * Имитирует уязвимый HQL SELECT-запрос, который ищет пользователя по имени.
 * Этот класс генерирует синтаксически корректный HQL.
 */
public class SelectUserHqlVulnerableQuery implements VulnerableQuery {

    private static final String QUERY_PART_1 = "FROM User WHERE username = '";
    private static final String QUERY_PART_2 = "'";

    @Override
    public String getNormalQuery(String param) {
        String escapedParam = param.replace("'", "''");
        return QUERY_PART_1 + escapedParam + QUERY_PART_2;
    }

    @Override
    public String getMaliciousQuery(InjectionPayload payload) {
        // Прямая конкатенация - суть уязвимости
        return QUERY_PART_1 + payload.get() + QUERY_PART_2;
    }
}

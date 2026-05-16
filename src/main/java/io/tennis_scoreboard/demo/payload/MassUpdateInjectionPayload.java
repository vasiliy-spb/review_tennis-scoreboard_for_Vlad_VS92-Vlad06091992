package io.tennis_scoreboard.demo.payload;

/**
 * Формирует "полезную нагрузку" для массового изменения данных (' OR '1'='1').
 */
public class MassUpdateInjectionPayload implements InjectionPayload {

    private static final String VALUE = "' OR '1'='1";

    @Override
    public String get() {
        return VALUE;
    }
}

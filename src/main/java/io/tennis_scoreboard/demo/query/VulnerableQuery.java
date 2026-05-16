package io.tennis_scoreboard.demo.query;

import io.tennis_scoreboard.demo.payload.InjectionPayload;

public interface VulnerableQuery {
    String getNormalQuery(String param);

    String getMaliciousQuery(InjectionPayload payload);
}

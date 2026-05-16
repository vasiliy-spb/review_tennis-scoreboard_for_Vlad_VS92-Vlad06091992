package io.tennis_scoreboard.entity;

public class MatchSet extends MatchComponent {

    // Более уместным было бы разместить класс в пакете 'model'.

    // Можно назвать TennisSet

    public MatchSet(String player1, String player2, int setIndex, String gameSet) {
        super(player1, player2, setIndex,"set" + gameSet);
    }
}

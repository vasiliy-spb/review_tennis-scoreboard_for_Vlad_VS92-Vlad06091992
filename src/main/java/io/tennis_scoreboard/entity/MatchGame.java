package io.tennis_scoreboard.entity;

public class MatchGame extends MatchComponent {

    // Более уместным было бы разместить класс в пакете 'model'.

    // Можно назвать TennisGame

    public MatchGame(String player1, String player2, int gameIndex, String gameName ) {
        super(player1, player2, gameIndex, "game" + gameName);
    }
}

package io.tennis_scoreboard.entity;

public class MatchTieBreak extends MatchGame {

    // Более уместным было бы разместить класс в пакете 'model'.

    // Можно назвать просто TieBreak

    // Счёт в тай-брейке в реальности сильно отличается от счёта в гейме, поэтому это должны быть два не связанных друг с другом иерархией класса.

    public MatchTieBreak(String player1, String player2, int gameIndex, String gameName) {
        super(player1, player2, gameIndex, "tai-break" + gameName);
    }
}

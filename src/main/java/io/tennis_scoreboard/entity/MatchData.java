package io.tennis_scoreboard.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.UUID;

public class MatchData {

    // Более уместным было бы разместить класс в пакете 'model'.

    // Поля с именами игроков используют числительные в виде цифр (`player1`, `player2`), тогда как поля для счёта, именуются словами (`playerOneSetScore`, `playerTwoSetScore`).
        // Стоит привести именование к единому стилю, используя либо только цифры, либо только слова.
        // Использование слов (например, `firstPlayer` и `secondPlayer`) даёт несколько преимуществ перед использованием цифр:
        //
        //  - Визуальное различие и читаемость: Имена `firstPlayer` и `secondPlayer` визуально отличаются друг от друга сильнее, чем `player1` и `player2`.
        //  Это снижает вероятность их перепутать при быстром просмотре кода. Кроме того, такие имена читаются более естественно, как обычный текст.
        //
        //  - Эффективность работы в IDE: При вводе `first...`, IntelliJ IDEA однозначно предложит подсказку `firstPlayer`.
        //  При вводе `player...` IDE предложит оба варианта (`player1`, `player2`), что требует дополнительного действия для выбора нужного.
        //
        //  - Удобство поиска: Искать по кодовой базе переменную тоже `firstPlayer` может быть проще, чем `player1` (по причине, из предыдущего пункта).

    private boolean isFinished = false;

    // В классе должны сначала объявляться поля, затем конструкторы и только после него методы.
    public String getWinner() {
        return winner;
    }
    private String winner;

    // В проекте есть класс Player, поэтому "чистые" названия player лучше оставить полям и переменным именно этого типа,
        // а для строк (String) выбирать более подходящие имена, например playerName.
    // Объекты MatchData всегда создаются с заданными именами игроков, поэтому не нужно инициализировать эти поля пустыми строками при объявлении.
    private String player1 = "";

    // В проекте есть класс Player, поэтому "чистые" названия player лучше оставить полям и переменным именно этого типа,
        // а для строк (String) выбирать более подходящие имена, например playerName.
    // Объекты MatchData всегда создаются с заданными именами игроков, поэтому не нужно инициализировать эти поля пустыми строками при объявлении.
    private String player2 = "";

    private int playerOneSetScore = 0;
    private int playerTwoSetScore = 0;

    // Стоит использовать классы через их интерфейсы — List<MatchGame> matchGames = new ArrayList<>();
    private ArrayList<MatchGame> matchGames = new ArrayList<>();

    // Стоит использовать классы через их интерфейсы — List<MatchSet> matchSets = new ArrayList<>();
    private ArrayList<MatchSet> matchSets = new ArrayList<>();


    public MatchData(UUID matchId, String playerOneName, String playerTwoName) {
        this.matchId = matchId;
        this.player1 = playerOneName;
        this.player2 = playerTwoName;
        matchGames.add(new MatchGame(playerOneName, playerTwoName, 0, String.valueOf(0)));
        matchSets.add(new MatchSet(playerOneName, playerTwoName, 0, String.valueOf(0)));

    }

    public UUID getMatchId() {
        return matchId;
    }

    private UUID matchId;

    public String getPlayer1() {
        return player1;
    }

    public String getPlayer2() {
        return player2;
    }

    public MatchGame getCurrentGame() {

        // Нет необходимости сортировать геймы по индексу — в ArrayList они всегда упорядочены по порядку добавления.
        matchGames.sort(Comparator.comparing(MatchGame::getIndex));
        return matchGames.get(matchGames.size() - 1);
    }

    public MatchSet getCurrentSet() {

        // Нет необходимости сортировать сеты по индексу — в ArrayList они всегда упорядочены по порядку добавления.
        matchSets.sort(Comparator.comparing(MatchSet::getIndex));
        return matchSets.get(matchSets.size() - 1);
    }


    public void addNewGame() {

        // От использования индекса в объектах моделей можно отказаться без ущерба для логики.
        int index = matchGames.size();
        matchGames.add(new MatchGame(player1, player2, index, String.valueOf(index)));
    }

    public void addTieBreak() {

        // От использования индекса в объектах моделей можно отказаться без ущерба для логики.
        int index = matchGames.size();
        matchGames.add(new MatchTieBreak(player1, player2, index, String.valueOf(index)));
    }

    public void addNewSet() {

        // От использования индекса в объектах моделей можно отказаться без ущерба для логики.
        int index = matchSets.size();
        matchSets.add(new MatchSet(player1, player2, index, String.valueOf(index)));
    }

    public void updateOnePlayerSetScore() {

        // Можно записать так playerOneSetScore += 1; или так playerOneSetScore++;
        playerOneSetScore = playerOneSetScore + 1;
    }

    public void updateTwoPlayerSetScore() {

        // Можно записать так playerTwoSetScore += 1; или так playerTwoSetScore++;
        playerTwoSetScore = playerTwoSetScore + 1;
    }

    // В названии метода числительное написано буквами, а внутри метода используются числа. Лучше выбрать и использовать один подход.
    public int getPlayerTwoGameScore() {
        MatchSet currentMatchSet = getCurrentSet();

        // Нет необходимости объявлять переменную, чтобы сразу вернуть её значение из метода. Можно сразу return currentMatchSet.getPlayer2Points();
        Integer player2Points = currentMatchSet.getPlayer2Points();
        return player2Points;
    }

    // В названии метода числительное написано буквами, а внутри метода используются числа. Лучше выбрать и использовать один подход.
    public int getPlayerOneGameScore() {
        MatchSet currentMatchSet = getCurrentSet();

        // Нет необходимости объявлять переменную, чтобы сразу вернуть её значение из метода. Можно сразу return currentMatchSet.getPlayer1Points();
        Integer player1Points = currentMatchSet.getPlayer1Points();
        return player1Points;
    }

    public int getPlayerTwoSetScore() {
        return playerTwoSetScore;
    }

    public int getPlayerOneSetScore() {
        return playerOneSetScore;
    }

    // Доменная модель не должна содержать логику своего преобразования в DTO. Эта логика должна быть в маппере.
    public MatchViewData getMatchViewData() {

        MatchGame currentMatchGame = getCurrentGame();

        Integer player1Points = currentMatchGame.getPlayer1Points();
        Integer player2Points = currentMatchGame.getPlayer2Points();
        Boolean isTaiBreak = currentMatchGame instanceof MatchTieBreak;

        // Можно использовать конструктор вместо Строителя.
        return new MatchViewData
                .Builder()
                .matchId(UUID.fromString(matchId.toString()))
                .firstPlayerName(currentMatchGame.player1)
                .secondPlayerName(currentMatchGame.player2)
                .firstPlayerSetCount(getPlayerOneSetScore())
                .secondPlayerSetCount(getPlayerTwoSetScore())
                .playerOneGame(getPlayerOneGameScore())
                .playerOnePoint(player1Points)
                .playerSecondGame(getPlayerTwoGameScore())
                .playerSecondPoint(player2Points)
                .setIsTaiBreak(isTaiBreak)
                .setIsFinished(getIsFinished())
                .setWinner(getWinner())
                .build();
    }

    public boolean getIsFinished() {
        return isFinished;
    }

    public void setFinished(String winner) {
        isFinished = true;
        this.winner = winner;
    }
}

package io.tennis_scoreboard.entity;

public abstract class MatchComponent {

    // Более уместным было бы разместить класс в пакете 'model'.

    // Отсутствуют явно указанные модификаторы доступа.

    // Класс способствует тому, чтобы все классы доменных моделей были анемичными моделями —
        // он является лишь контейнером для данных, а вся логика находится в сервисном слое.
        // Если бы у класса вместо простых сеттеров были методы, совершающие необходимую работу над полями,
        // это больше соответствовало бы ООП стилю и обязанности класса (в роли доменной модели).
        // Также, эту часть логики было бы легче тестировать.
        // (см. файл "Анемичная vs Богатая модель предметной области.md" в этом же пакете)

    // Неинформативное имя поля.
    // В этом поле нет (не должно быть) необходимости — оно не отражает никакой аспект доменной области
    String name;

    // Этот флаг не может быть null, поэтому нет необходимости использовать обёртку (Boolean) — больше подходит примитивный тип (boolean).
    Boolean isFinished = false;

    // В классе должны сначала объявляться поля, затем конструкторы и только после него методы.
    public String getWinner() {
        return winner;
    }

    String winner = null;

    // В проекте есть класс Player, поэтому "чистые" названия player лучше оставить полям и переменным именно этого типа,
        // а для строк (String) выбирать более подходящие имена, например playerName.
    String player1;

    // В проекте есть класс Player, поэтому "чистые" названия player лучше оставить полям и переменным именно этого типа,
        // а для строк (String) выбирать более подходящие имена, например playerName.
    String player2;

    // Значение счёта не может быть null, поэтому нет необходимости использовать обёртку (Integer) — больше подходит примитивный тип (int).
    Integer player1Points = 0;

    // Значение счёта не может быть null, поэтому нет необходимости использовать обёртку (Integer) — больше подходит примитивный тип (int).
    Integer player2Points = 0;

    // Неинформативное имя поля
    // Индекс не может быть null, поэтому нет необходимости использовать обёртку (Integer) — больше подходит примитивный тип (int).
    // Индекс используется для (избыточной) сортировки объектов в ArrayList. Он не нужен, так как в ArrayList объекты всегда упорядочены по порядку добавления.
    Integer index;

    public MatchComponent(String player1, String player2, int index,String name ) {
        this.player1 = player1;
        this.player2 = player2;
        this.index = index;
        this.name = name;
    }

    public Integer getPlayer1Points() {
        return player1Points;
    }

    // Сеттеры
    public void setPlayer1Points(Integer player1Points) {
        this.player1Points = player1Points;
    }

    public Integer getPlayer2Points() {
        return player2Points;
    }

    public void setPlayer2Points(Integer player2Points) {
        this.player2Points = player2Points;
    }

    public void finished(String player){
        isFinished = true;
        winner = player;
    }

    public Integer getIndex() {
        return index;
    }

    public Boolean getFinished() {
        return isFinished;
    }
}

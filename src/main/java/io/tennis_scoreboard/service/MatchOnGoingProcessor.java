package io.tennis_scoreboard.service;

import io.tennis_scoreboard.entity.MatchGame;
import io.tennis_scoreboard.entity.MatchData;
import io.tennis_scoreboard.entity.MatchSet;
import io.tennis_scoreboard.entity.MatchTieBreak;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MatchOnGoingProcessor {

    // TODO: Класс нарушает Принцип единственной ответственности (SRP).
        // (см. файл "service.md" в этом же пакете)

    // У поля отсутствует явный модификатор доступа.
    // TODO: Веб-приложения по своей природе являются многопоточными.
            // Поэтому стоит использовать потокобезопасную реализацию `Map`, специально предназначенную для многопоточной среды.
            // Лучшим выбором здесь является `java.util.concurrent.ConcurrentHashMap`.
    Map<UUID, MatchData> matchDataMap = new HashMap<>();

    // Пустой публичный конструктор без параметров можно не писать в коде, если он единственный в классе — в таком случае в java он будет по умолчанию.
    public MatchOnGoingProcessor() {}

    // TODO: Существование этого геттера нарушает один из ключевых принципов ООП — инкапсуляцию.
        // Этот геттер возвращает прямую ссылку на внутреннее состояние сервиса (на саму `HashMap`). Это означает, что любой внешний код может получить эту карту и делать с ней всё что угодно:
        // Очистить всю карту: `processor.getMatchDataMap().clear();`
        // Удалить из неё любой матч: `processor.getMatchDataMap().remove(someUuid);`
        // Добавить некорректные данные: `processor.getMatchDataMap().put(someUuid, null);`
        //
        // Как только сервис отдаёт наружу свою внутреннюю структуру данных, он больше не может гарантировать свою корректную работу.
        // Любая часть приложения может сломать его состояние, что приведёт к трудноуловимым ошибкам и `NullPointerException`.
        // Сервис должен быть "чёрным ящиком". Он должен предоставлять только высокоуровневые, осмысленные операции (эти методы уже есть в классе), скрывая детали своей реализации.
    public Map<UUID, MatchData> getMatchDataMap() {
        return matchDataMap;
    }

    public MatchData getMatchData(UUID uuid) {
        return matchDataMap.get(uuid);
    }

    // Метод должен сам создавать ID матча и возвращать его, а не принимать его в качестве аргумента.
    public void startMatch(UUID uuid, String playerOneName, String playerTwoName) {

        // Если нет конфликта имён, то к полю можно обращаться без this
        this.matchDataMap.put(uuid, new MatchData(uuid, playerOneName, playerTwoName));
    }

    // TODO: Класс содержит в себе всю бизнес-логику по подсчёту очков, геймов и сетов.
        // Объекты, которыми он оперирует (`MatchData` и реализации `MatchComponent`), являются "анемичными" моделями —
        // простыми контейнерами данных практически без собственного поведения. Сервис напрямую читает и записывает их поля.
        // Это главная архитектурная проблема этой части логики. По этим причинам:
        //
        //  - Нарушение инкапсуляции: Данные (в моделях) и поведение (в `MatchOnGoingProcessor`) полностью разделены.
            //  Любой другой сервис может так же напрямую изменить счёт матча, и объект `MatchData` не сможет себя защитить.
        //  - Процедурный стиль: Вместо объектно-ориентированного подхода, где объекты сами управляют своим состоянием
            //  (и начисление очков происходит в духе `currentGame.setPlayer1Points(currentGame.getPlayer1Points() + 1)`), получается процедурный код,
            //  который манипулирует внешними структурами данных.
        //  - Жёсткая связанность (Tight Coupling) и низкая связность (Low Cohesion):
            //  Сервис тесно связан с внутренним устройством `MatchData`. При этом логика,
            //  относящаяся к одному понятию (счёт), размазана по разным классам (модели и сервису).
        //  - Сложность тестирования: Чтобы протестировать один конкретный сценарий (например, переход от "ровно" к "преимуществу"),
            //  нужно разбираться во множестве `if` и переходов по методам. Это сложно и хрупко.
        //
        // Как исправить: Провести рефакторинг классов моделей с переходом к "богатой" доменной модели.

    // TODO: Сервис слишком много знает о внутреннем устройстве класса MatchData, а также полностью управляет внутренним состоянием реализаций MatchComponent,
        // что повышает связанность кода и делает его сложнее в поддержке и рефакторинге.
        // Решение — реализация методов для работы с собственными данными в классах доменной модели.
        // Также имеет смысл перейти на реализацию в ООП стиле — провести детальную декомпозицию предметной области,
        // выделить соответствующие абстракции и наделить их нужным состоянием и поведением.

    // Составные условия из `if` требуют усилий для понимания. Сложные логические выражения ухудшают читаемость кода
        // и увеличивают вероятность ошибки при их написании или изменении. Лучше выносить такие условия
        // в отдельный `private`-метод с понятным названием, которое описывает бизнес-правило.

    // Все "магические" числа лучше вынести в именованные константы.

    private void updateScoreInGame(MatchData matchData, String player) {
        MatchGame currentGame = matchData.getCurrentGame();

        // TODO: Класс "кодирует" счёт в гейме, что способствует процедурному стилю. Поскольку в гейме особый счёт,
            // ООП подходом было бы создать специальный enum с константами ZERO, FIFTEEN, THIRTY, FORTY, ADVANTAGE для хранения счёта в гейме.
        if (player.equals("playerOne")) {
            currentGame.setPlayer1Points(currentGame.getPlayer1Points() + 1);
        }
        if (player.equals("playerTwo")) {
            currentGame.setPlayer2Points(currentGame.getPlayer2Points() + 1);
        }

        MatchSet currentSet = matchData.getCurrentSet();
        String winner;

        // Лучше давать переменным более информативные имена
        Integer one = currentGame.getPlayer1Points();
        Integer two = currentGame.getPlayer2Points();

        boolean isTaiBreak = currentGame instanceof MatchTieBreak;

        // Лучше назвать winnerPoints и loserPoints
        int max = Math.max(one, two);
        int spread = Math.abs(one - two);

        // Вместо вложенных if лучше писать 'if (внешнее условие && внутреннее условие)', а также выносить их во вспомогательный метод
        // Стоит удалять комментарии (вроде того, что указан в следующей строке) из кода перед тем, как выполнять коммит
        //в рамках сета стартуем новую игру

        // TODO: Тернарный оператор внутри условия if.
            // Тернарный оператор был создан для того, чтобы вернуть одно из двух значений и присвоить его переменной.
            // Использовать тернарный оператор для переключения логики внутри условия if — это изобретательная идея, но плохая практика.
            // Это чрезвычайно запутывает логику, ухудшает читаемость кода и создаёт избыточную когнитивную нагрузку.
        if (isTaiBreak ?  (max >= 7 && spread > 1): (max >= 4 && spread > 1) ) {
            if (max == one) {
                winner = matchData.getPlayer1();
                currentSet.setPlayer1Points(currentSet.getPlayer1Points() + 1);
            } else {
                winner = matchData.getPlayer2();
                currentSet.setPlayer2Points(currentSet.getPlayer2Points() + 1);

            }
            currentGame.finished(winner);

            // Вместо вложенных if лучше писать 'if (внешнее условие && внутреннее условие)', а также выносить их во вспомогательный метод
            if(!isTaiBreak) {
                int firstPlayerWinsGamesCount = currentSet.getPlayer1Points();
                int secondPlayerWinsGamesCount = currentSet.getPlayer2Points();

                if (firstPlayerWinsGamesCount == 6 && secondPlayerWinsGamesCount == 6) {
                    matchData.addTieBreak();
                } else {
                    matchData.addNewGame();
                }
            }

        }

    }

    private void updateGamesInSet(MatchData matchData) {
        MatchSet currentSet = matchData.getCurrentSet();
        MatchGame currentGame = matchData.getCurrentGame();

        // Лучше давать переменным более информативные имена
        Integer one = currentSet.getPlayer1Points();
        Integer two = currentSet.getPlayer2Points();

        boolean isTaiBreak = currentGame instanceof MatchTieBreak;

        // Лучше назвать winnerPoints и loserPoints
        int max = Math.max(one, two);
        int spread = Math.abs(one - two);

        // Вместо вложенных if лучше писать 'if (внешнее условие && внутреннее условие)', а также выносить их во вспомогательный метод
        if ( (isTaiBreak && currentGame.getFinished()) ||  (max >= 6 && spread > 1)) {
            String winner;
            if (max == one) {
                winner = matchData.getPlayer1();
                currentSet.setPlayer1Points(currentSet.getPlayer1Points() + 1);
                matchData.updateOnePlayerSetScore();
            } else {
                winner = matchData.getPlayer2();
                matchData.updateTwoPlayerSetScore();
                currentSet.setPlayer2Points(currentSet.getPlayer2Points() + 1);
            }
            matchData.getCurrentSet().finished(winner);
            matchData.addNewSet();
            if(isTaiBreak) {
                matchData.addNewGame();
            }
        }
    }

    private void updateMatchStatus(MatchData matchData){

        // Опечатка в названии frst —> first
        // Лучше давать переменным более информативные имена.
        // Здесь называются first и second, а в других методах one и two — лучше использовать одинаковые названия.
        int frst = matchData.getPlayerOneSetScore();
        int second = matchData.getPlayerTwoSetScore();

        // Лучше назвать winnerPoints и loserPoints
        int spread = Math.abs(frst - second);
        int max = Math.max(frst, second);

        // Вместо вложенных if лучше писать 'if (внешнее условие && внутреннее условие)', а также выносить их во вспомогательный метод
        if (max > 1 && spread > 0) {
            if (max == frst) {
                matchData.setFinished(matchData.getPlayer1());
            } else {
                matchData.setFinished(matchData.getPlayer2());
            }
        }

    }


    public void updateMatchProgress(UUID matchId, String player) {
        MatchData matchData = this.matchDataMap.get(matchId);
        updateScoreInGame(matchData, player);
        updateGamesInSet(matchData);
        updateMatchStatus(matchData);

    }
}

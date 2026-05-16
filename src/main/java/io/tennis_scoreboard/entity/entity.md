## entity

- Поля игроков используют числительные в виде цифр (`player1`, `player2`), тогда как в другом месте приложения (в сервисе) внутренние переменные, обозначающие тех же игроков, именуются словами (`firstPlayer`, `secondPlayer`).

```java
public class MatchEntity implements BaseEntity<Integer> {
    // ...
    private PlayerEntity player1;

    // ...
    private PlayerEntity player2;

    // ...
}

/**
 * В FinishedMatchesPersistenceServiceImpl
 */
@Override
public void saveMatch(MatchDto matchDto) {
    PlayerEntity firstPlayer = ...

    PlayerEntity secondPlayer = ...

    PlayerEntity winner = ...

    MatchEntity matchEntity = MatchEntity.builder()
            .player1(firstPlayer)
            .player2(secondPlayer)
            .winner(winner)
            .build();

    // ...
}
```

Отсутствие единого, последовательного стиля именования может затруднять чтение кода. Разработчику приходится тратить дополнительное время и умственные усилия, чтобы убедиться, что `player1` и `firstPlayer` являются обозначениями одной и той же сущности. Это создаёт ненужную когнитивную нагрузку.

Также непоследовательное именование повышает риск случайных ошибок, особенно при копировании/вставке кода или при работе с большим количеством схожих переменных, когда легко перепутать один стиль с другим.

Стоит привести именование к единому стилю, используя либо только цифры, либо только слова.

Например, так:

```java
public class MatchEntity implements BaseEntity<Integer> {
    // ...
    private PlayerEntity firstPlayer;

    // ...
    private PlayerEntity secondPlayer;

    // ...
}
```

Использование слов (например, `firstPlayer` и `secondPlayer`) даёт несколько преимуществ перед использованием цифр:

  - Визуальное различие и читаемость: Имена `firstPlayer` и `secondPlayer` визуально отличаются друг от друга сильнее, чем `player1` и `player2`. Это снижает вероятность их перепутать при быстром просмотре кода. Кроме того, такие имена читаются более естественно, как обычный текст.

  - Эффективность работы в IDE: При вводе `first...`, IntelliJ IDEA однозначно предложит подсказку `firstPlayer`. При вводе `player...` IDE предложит оба варианта (`player1`, `player2`), что требует дополнительного действия для выбора нужного.

  - Удобство поиска: Искать по кодовой базе переменную тоже `firstPlayer` может быть проще, чем `player1` (по причине, из предыдущего пункта).

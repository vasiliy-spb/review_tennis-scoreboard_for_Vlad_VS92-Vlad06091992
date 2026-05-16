package io.tennis_scoreboard.dao;

import io.tennis_scoreboard.entity.MatchData;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;

public class MatchDao {

    // TODO: Нет интерфейса для этого класса. (см. файл "dao.md" в этом же пакете)

    // В блоках `catch` вызов `transaction.rollback()` не обёрнут в `try-catch`.
        // Если во время отката транзакции произойдёт ещё одно исключение (например, из-за проблем с сетевым соединением с БД),
        // это новое исключение "замаскирует" исходную ошибку, которая инициировала откат. В логах останется только ошибка отката,
        // и разработчик не сможет узнать, что послужило первопричиной сбоя, что сильно усложняет отладку.
        // Стоит обернуть `transaction.rollback()` в собственный блок `try-catch` и, в случае ошибки,
        // добавить новое исключение к исходному с помощью `originalException.addSuppressed(rollbackException)`.

    // TODO: Проблема N+1 запросов в методе выборки матчей.
        // Метод `getAllMatches` выполняет HQL-запросы вида `"FROM Match ..."`.
        // Сущность `Match` должна иметь связи `@ManyToOne` с `Player` (после приведение классов Entity в соответствие с ТЗ), поэтому при выполнении такого запроса
        // Hibernate сначала будет получать список матчей (1 запрос), а затем он будет выполнять по 2 дополнительных `SELECT` запроса
        // для каждого матча, чтобы получить связанных с ним игроков. Если на странице 5 матчей,
        // это приведёт к 11 запросам вместо одного.

    private final SessionFactory sessionFactory;

    // Нарушение Принципа Инверсии Зависимостей (Dependency Inversion Principle). SessionFactory лучше принимать в конструктор
        // в качестве аргумента, а не получать в нём из утилитного класса.
    public MatchDao() {
        this.sessionFactory = HibernateUtil.getSessionFactory();
    }

    // Параметры limit и offset метод должен принимать в качестве аргументов. Заниматься вычислением должен слой сервисов.
    // Можно назвать более распространённым названием findAll
    // Этот метод можно выполнять без транзакции
    public List<Match> getAllMatches(String name, String page) {
        Session session = sessionFactory.getCurrentSession();

        try {

            // Эту переменную` лучше перенести в контроллер, а здесь принимать в качестве аргумента, так как в идеале это значение приходит с фронтенда. DAO слой должен быть независим от деталей представления. Количество элементов на странице — это деталь UI. Если в будущем нужно будет дать пользователю возможность выбирать размер страницы, придётся менять DAO слой, хотя его бизнес-логика не изменится.
            int limit = 5;

            // Дважды парсится одна и та же строка — Integer.parseInt(page). Результат парсинга стоило бы сохранить в переменную.
            // Код слепо верит, что параметр page всегда будет строкой, содержащей число.
                // Если Integer.parseInt() выбросит NumberFormatException, приложение прервёт выполнение и вернёт ошибку 500.
                // Вызов Integer.parseInt() должен выполняться в try-catch и находиться как можно ближе ко входу этих данных в приложение.
            // MatchDao — это слой доступа к данным. Его единственная задача — выполнять запросы к БД, принимая на вход уже готовые, валидные данные (например, int offset, int limit).
                // Преобразование строкового параметра запроса (page) в число и вычисление offset — это бизнес-логика. Это вычисление должно происходить выше — в слое сервисов.
            int offset = Integer.parseInt(page) == 1 ? 0 : (Integer.parseInt(page) - 1) * limit;

            session.beginTransaction();

            // Ключевые слова в тексте HQL-запроса (`from`, `where`) написаны в нижнем регистре.
                // Хотя это и не влияет на работоспособность, написание ключевых слов SQL/HQL в верхнем регистре (`UPPERCASE`) является общепринятым стандартом.
                // Это значительно улучшает читаемость запросов, так как визуально отделяет синтаксические конструкции языка от имён сущностей и полей.

            // Текст HQL запроса удобнее читать, когда он логично разбит на строки, даже если он короткий.
                // Для визуального разделения запросов на строки лучше использовать текстовые блоки

            // Лучше вынести текст HQL запроса в `private static final` константу и дать ей понятное имя.

            // Вместо условной логики для определения типа запроса в этом методе должно быть два метода для получения выборки списка матчей с фильтром по имени и без него.
            // TODO: Составление запроса путём конкатенации строк создаёт уязвимость — возможность провести HQL инъекцию
                // (см. файл "src/main/java/io/tennis_scoreboard/dao/HQL-Injection.md" в этом же пакете, а также интерактивную консольную демонстрацию в пакете `src/main/java/io/tennis_scoreboard/demo`)
            // Нет явно указанной сортировки (ORDER BY)
            String query = name.isEmpty() ? "from Match" : "from Match where winner = '" + name + "'";
            List<Match> playerEntities = session.createQuery(query, Match.class)
                    .setFirstResult(offset)
                    .setMaxResults(limit)
                    .getResultList();
            session.getTransaction().commit();
            return playerEntities;

            // TODO: Ловится слишком общее исключение. (см. файл "dao.md" в этом же пакете)
        } catch (Exception e) {

            // Перед откатом транзакции надо проверить, что она активна (isActive())
            session.getTransaction().rollback();

            // TODO: Лучше создать специальное исключение и выбрасывать его. (см. файл "dao.md" в этом же пакете)
            throw new RuntimeException("Failed to get all players", e);
        }
    }

    // Метод должен принимать объект JPA Entity, а не доменную модель матча (см. файл ""Типы моделей" в веб-приложении.md" в этом же пакете)
    public void addMatch(MatchData matchData) {
        Session session = sessionFactory.getCurrentSession();

        try {
            session.beginTransaction();

            Match match = new Match();

            // Для создания объекта завершённого матча лучше использовать конструктор с необходимыми параметрами, вместо установки полей через сеттеры.
            match.setId(matchData.getMatchId());
            match.setPlayerOne(matchData.getPlayer1());
            match.setPlayerTwo(matchData.getPlayer2());
            match.setWinner(matchData.getWinner());

            session.merge(match);
            session.getTransaction().commit();

            // TODO: Ловится слишком общее исключение. (см. файл "dao.md" в этом же пакете)
        } catch (Exception e) {
            session.getTransaction().rollback();

            // TODO: Лучше создать специальное исключение и выбрасывать его. (см. файл "dao.md" в этом же пакете)
            throw new RuntimeException("Failed to create match: " + e);
        } finally {

            // Закрывать сессию вручную не нужно.
                // Использование sessionFactory.getCurrentSession() означает, что управление жизненным циклом сессии делегировано фреймворку.
                // Ручное вмешательство в этот процесс с помощью session.close() является анти-паттерном.
            session.close();
        }
    }
}
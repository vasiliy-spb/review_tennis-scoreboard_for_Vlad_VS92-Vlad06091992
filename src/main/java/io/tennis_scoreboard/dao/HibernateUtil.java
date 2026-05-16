package io.tennis_scoreboard.dao;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    // Более уместным было бы разместить класс в пакете 'util'.

    // TODO: В текущей реализации отсутствует метод для закрытия `SessionFactory` при остановке приложения.
        // `SessionFactory` владеет важными ресурсами, включая пул соединений с базой данных.
        // Если эти ресурсы не освободить корректно, это может привести к утечкам памяти и проблемам с подключением к БД,
        // особенно в окружениях, которые не управляют жизненным циклом приложения автоматически.
        //
        // Стоит добавить статический метод `shutdown()` (покажу в примере к следующему пункту),
        // который будет закрывать `SessionFactory` и вызывать его при завершении работы приложения (например, в `contextDestroyed` для `ServletContextListener`).
        // Такой подход гарантирует, что все ресурсы, удерживаемые Hibernate, будут освобождены при остановке приложения
        // и предотвращает потенциальные утечки и ошибки, связанные с "висячими" соединениями.

    // TODO: Если configuration.buildSessionFactory() выбросит исключение (например, база данных недоступна при старте приложения),
        // оно будет перехвачено, e.printStackTrace() выведет его в консоль, а sessionFactory останется null.
        // Приложение продолжит работать и любая попытка вызвать getSessionFactory() приведёт к NullPointerException
        // в совершенно другой части кода, далеко от первопричины. Диагностировать такую проблему крайне сложно.

    private static SessionFactory sessionFactory = null;

    static {
        try {
            Configuration configuration = new Configuration();


            String dbUrl = System.getenv("DB_URL");
            String dbUser = System.getenv("DB_USER");
            String dbPassword = System.getenv("DB_PASSWORD");
            String dbShowSql = System.getenv("DB_SHOW_SQL");
            String dbDdlAuto = System.getenv("DB_DDL_AUTO");


            configuration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
            configuration.setProperty("hibernate.connection.url", dbUrl);
            configuration.setProperty("hibernate.connection.username", dbUser);
            configuration.setProperty("hibernate.connection.password", dbPassword);
            configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
            configuration.setProperty("hibernate.current_session_context_class", "thread");
            configuration.setProperty("hibernate.format_sql", "true");

            if (dbShowSql != null) {
                configuration.setProperty("hibernate.show_sql", dbShowSql);
            } else {
                configuration.setProperty("hibernate.show_sql", "true");
            }

            if (dbDdlAuto != null) {
                configuration.setProperty("hibernate.hbm2ddl.auto", dbDdlAuto);
            } else {
                // По ТЗ должно быть create или create-drop
                configuration.setProperty("hibernate.hbm2ddl.auto", "update");
            }
            configuration.addAnnotatedClass(Match.class);
            configuration.addAnnotatedClass(Player.class);

            sessionFactory = configuration.buildSessionFactory();
        } catch (Exception e) {

            // Лучше логировать исключение, а не выводить весть stack trace
            e.printStackTrace();
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}
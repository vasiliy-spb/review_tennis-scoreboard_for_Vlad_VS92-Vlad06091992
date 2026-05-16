package io.tennis_scoreboard.demo.attack;

import io.tennis_scoreboard.demo.DatabaseManager;
import io.tennis_scoreboard.demo.DemoMessages;
import io.tennis_scoreboard.demo.User;
import io.tennis_scoreboard.demo.payload.ColumnDiscoveryPayload;
import io.tennis_scoreboard.demo.payload.OrderByInjectionPayload;
import io.tennis_scoreboard.demo.payload.TableDiscoveryPayload;
import io.tennis_scoreboard.demo.query.SelectUserVulnerableQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;

public class ReconnaissanceAttack implements Attack {

    private static final int CORRECT_COLUMN_COUNT = 4;
    private static final String TARGET_TABLE = "DEMO_USERS";

    @Override
    public String getName() {
        return "Провести разведку БД";
    }

    @Override
    public void execute(SessionFactory sf, Scanner scanner) {
        System.out.println(DemoMessages.RECON_HEADER);
        System.out.println(DemoMessages.RECON_MAIN_GOAL);
        System.out.println(DemoMessages.RECON_PROBLEM);
        System.out.println(DemoMessages.RECON_PLAN);

        System.out.print(DemoMessages.PRESS_ENTER_TO_CONTINUE);
        scanner.nextLine();

        System.out.println(DemoMessages.RECON_STEP_1_HEADER);
        System.out.println(DemoMessages.RECON_STEP_1_GOAL);
        System.out.println(DemoMessages.RECON_STEP_1_TECHNIQUE);

        System.out.print(DemoMessages.RECON_STEP_1_START_PROMPT);
        scanner.nextLine();

        int columnCount = performColumnCounting(sf, scanner);
        if (columnCount == 0) {
            System.out.println("Атака прервана.");
            return;
        }

        System.out.print("\nНажмите Enter, чтобы перейти к поиску таблиц...");
        scanner.nextLine();
        performTableDiscovery(sf, columnCount, scanner);

        System.out.print("\n\nНажмите Enter, чтобы перейти к поиску столбцов в найденной таблице...\n\n");
        scanner.nextLine();
        performColumnDiscovery(sf, columnCount, scanner);

        System.out.println("\n--- Разведывательная миссия успешно завершена! ---");
    }

    private int performColumnCounting(SessionFactory sf, Scanner scanner) {
        System.out.println("\n--- Мини-сценарий 1: Подсчёт столбцов ---");
        SelectUserVulnerableQuery vulnerableQuery = new SelectUserVulnerableQuery();

        while (true) {
            System.out.print(DemoMessages.RECON_PROMPT_ORDER_BY);
            String input = scanner.nextLine();

            if ("п".equalsIgnoreCase(input) || "p".equalsIgnoreCase(input)) {
                break;
            }

            int num;
            try {
                num = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(DemoMessages.INPUT_NOT_A_NUMBER);
                continue;
            }
            if (num < 1) {
                System.out.println("Число должно быть положительным.");
                continue;
            }

            OrderByInjectionPayload payload = new OrderByInjectionPayload(num);
            String sql = vulnerableQuery.getMaliciousQuery(payload);
            System.out.println("Выполняемый SQL: " + sql);

            DatabaseManager.setHibernateLoggingLevel(Level.OFF);
            try (Session session = sf.openSession()) {
                session.createNativeQuery(sql, User.class).list();
                System.out.println(">>> УСПЕХ: `ORDER BY " + num + "` сработал.");
            } catch (Exception e) {
                System.out.println(">>> ОШИБКА: `ORDER BY " + num + "` не сработал.");
            } finally {
                DatabaseManager.setHibernateLoggingLevel(Level.SEVERE);
            }
            System.out.println();
        }

        System.out.print(DemoMessages.RECON_PROMPT_CONFIRM_COUNT);
        int finalAnswer;
        try {
            finalAnswer = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println(DemoMessages.INPUT_NOT_A_NUMBER);
            System.out.println(DemoMessages.RECON_CONFIRMATION_FAILURE);
            return 0;
        }

        if (finalAnswer == CORRECT_COLUMN_COUNT) {
            System.out.println(DemoMessages.RECON_CONFIRMATION_SUCCESS);
            return CORRECT_COLUMN_COUNT;
        } else {
            System.out.println(DemoMessages.RECON_CONFIRMATION_FAILURE);
            return performColumnCounting(sf, scanner);
        }
    }

    private void performTableDiscovery(SessionFactory sf, int columnCount, Scanner scanner) {
        System.out.println(DemoMessages.RECON_TABLE_DISCOVERY_HEADER);
        System.out.println(DemoMessages.RECON_TABLE_DISCOVERY_GOAL);
        System.out.println(DemoMessages.RECON_TABLE_DISCOVERY_HOW_TO);

        System.out.print(DemoMessages.RECON_TABLE_DISCOVERY_PROMPT);
        scanner.nextLine();

        SelectUserVulnerableQuery vulnerableQuery = new SelectUserVulnerableQuery();
        TableDiscoveryPayload payload = new TableDiscoveryPayload(columnCount);
        String sql = vulnerableQuery.getMaliciousQuery(payload);
        System.out.println("\nВыполняемый SQL-запрос:");
        System.out.println(sql);

        try (Session session = sf.openSession()) {
            List<Object[]> results = session.createNativeQuery(sql, Object[].class).list();
            System.out.println("\n>>> РЕЗУЛЬТАТ АТАКИ: Найдены таблицы:");
            for (Object[] row : results) {
                String tableName = (String) row[1];
                String tableSchema = (String) row[2];

                if ("INFORMATION_SCHEMA".equalsIgnoreCase(tableSchema)) {
                    continue;
                }

                String highlight = "";
                if (TARGET_TABLE.equalsIgnoreCase(tableName)) {
                    highlight = "  <-- НАША ЦЕЛЬ!";
                }
                System.out.println("    - Таблица: '" + tableName + "' (в схеме: '" + tableSchema + "')" + highlight);
            }
        }
        System.out.printf(DemoMessages.RECON_TABLE_DISCOVERY_CONCLUSION, TARGET_TABLE);
    }

    private void performColumnDiscovery(SessionFactory sf, int columnCount, Scanner scanner) {
        System.out.println(DemoMessages.RECON_COLUMN_DISCOVERY_HEADER);
        System.out.printf(DemoMessages.RECON_COLUMN_DISCOVERY_GOAL, TARGET_TABLE);
        System.out.printf(DemoMessages.RECON_COLUMN_DISCOVERY_HOW_TO, TARGET_TABLE, TARGET_TABLE);

        System.out.print(DemoMessages.RECON_COLUMN_DISCOVERY_PROMPT);
        scanner.nextLine();

        SelectUserVulnerableQuery vulnerableQuery = new SelectUserVulnerableQuery();
        ColumnDiscoveryPayload payload = new ColumnDiscoveryPayload(columnCount, TARGET_TABLE);
        String sql = vulnerableQuery.getMaliciousQuery(payload);
        System.out.println("\nВыполняемый SQL-запрос:");
        System.out.println(sql);

        try (Session session = sf.openSession()) {
            List<Object[]> results = session.createNativeQuery(sql, Object[].class).list();
            System.out.println("\n>>> РЕЗУЛЬТАТ АТАКИ: Таблица '" + TARGET_TABLE + "' содержит столбцы:");
            for (Object[] row : results) {
                String columnName = (String) row[1];
                System.out.println("    - " + columnName);
            }
        }

        while (true) {
            System.out.print(DemoMessages.RECON_COLUMN_DISCOVERY_INTERACTIVE_PROMPT);
            String userInput = scanner.nextLine().trim();
            if ("DEMO_PASSWORD".equalsIgnoreCase(userInput)) {
                System.out.println(DemoMessages.RECON_COLUMN_DISCOVERY_INTERACTIVE_SUCCESS);
                break;
            } else {
                System.out.println("\nНе совсем. Посмотрите на список ещё раз. Какое название наиболее вероятно для столбца с паролями?");
            }
        }
    }
}

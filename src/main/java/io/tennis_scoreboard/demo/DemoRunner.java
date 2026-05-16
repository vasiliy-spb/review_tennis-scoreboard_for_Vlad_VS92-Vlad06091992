package io.tennis_scoreboard.demo;

import io.tennis_scoreboard.demo.attack.*;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Стартер демонстрации
 */
public class DemoRunner {

    public static void main(String[] args) {
        java.util.logging.Logger.getLogger("org.hibernate").setLevel(java.util.logging.Level.SEVERE);

        Scanner scanner = new Scanner(System.in);
        List<Attack> attacks = List.of(
                new ReconnaissanceAttack(),
                new AccountTakeoverAttack(),
                new HqlUpdateAttack(),
                new PrivilegeEscalationAttack()
        );

        System.out.println(DemoMessages.WELCOME_MESSAGE);

        System.out.println("\n(Подождите, идёт настройка Hibernate...)");
        SessionFactory sessionFactory = DatabaseManager.setupSessionFactory();

        System.out.println(DemoMessages.SEPARATOR);
        System.out.println(DemoMessages.STAGE_1_HEADER);
        System.out.println(DemoMessages.STAGE_1_SUBHEADER);
        System.out.print(DemoMessages.PROMPT_LOGIN);
        String studentUsername = scanner.nextLine();
        System.out.print(DemoMessages.PROMPT_PASSWORD);
        String studentPassword = scanner.nextLine();

        boolean isRegistered = DatabaseManager.registerUserVulnerable(sessionFactory, studentUsername, studentPassword);

        if (isRegistered) {
            System.out.println(DemoMessages.REGISTRATION_SUCCESS);
            DatabaseManager.offerLoginOption(sessionFactory, scanner);
        } else {
            System.out.println(DemoMessages.REGISTRATION_FAILURE);
            sessionFactory.close();
            scanner.close();
            return;
        }

        System.out.println(DemoMessages.SEPARATOR);
        System.out.println(DemoMessages.STAGE_2_HEADER);
        System.out.println(DemoMessages.STAGE_2_SUBHEADER);
        DatabaseManager.seedWithStandardUsers(sessionFactory);
        System.out.println(DemoMessages.STAGE_2_CONCLUSION);

        System.out.print(DemoMessages.PRESS_ENTER_TO_CONTINUE);
        scanner.nextLine();

        boolean attackerExit = false;
        while (!attackerExit) {
            System.out.println(DemoMessages.SEPARATOR);
            System.out.println(DemoMessages.STAGE_3_HEADER);
            System.out.println(DemoMessages.STAGE_3_SUBHEADER);

            for (int i = 0; i < attacks.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + attacks.get(i).getName());
            }
            System.out.println("  0. Перейти к следующему этапу");
            System.out.print(DemoMessages.PROMPT_CHOICE);

            String choice = scanner.nextLine();
            int choiceIndex;
            try {
                choiceIndex = Integer.parseInt(choice);
            } catch (NumberFormatException e) {
                System.out.println(DemoMessages.INVALID_INPUT);
                continue;
            }

            if (choiceIndex == 0) {
                attackerExit = true;
            } else if (choiceIndex > 0 && choiceIndex <= attacks.size()) {
                attacks.get(choiceIndex - 1).execute(sessionFactory, scanner);
            } else {
                System.out.println(DemoMessages.INVALID_INPUT);
            }
        }

        System.out.println(DemoMessages.SEPARATOR);
        System.out.println(DemoMessages.STAGE_4_HEADER);
        System.out.println(DemoMessages.STAGE_4_SUBHEADER);

        System.out.print(DemoMessages.LOGIN_PROMPT_USERNAME);
        String loginAttempt = scanner.nextLine();
        System.out.print(DemoMessages.LOGIN_PROMPT_PASSWORD);
        String passwordAttempt = scanner.nextLine();

        Optional<User> loginResult = DatabaseManager.loginUserSafe(sessionFactory, loginAttempt, passwordAttempt);

        if (loginResult.isPresent()) {
            System.out.println("\n>>> РЕЗУЛЬТАТ: УСПЕХ! Вы вошли в систему. Это неожиданный результат. Возможно, вы пропустили несколько демонстрационных атак.");
        } else {
            System.out.println(DemoMessages.LOGIN_FAILURE_CONCLUSION);
        }

        System.out.println(DemoMessages.SEPARATOR);
        System.out.println("[ЭТАП 5/5] ЗАВЕРШЕНИЕ");
        System.out.println(DemoMessages.DISCLAIMER);
        System.out.println("Демонстрация завершена.");
        sessionFactory.close();
        scanner.close();
    }
}

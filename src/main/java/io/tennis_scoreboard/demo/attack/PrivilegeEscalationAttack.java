package io.tennis_scoreboard.demo.attack;

import io.tennis_scoreboard.demo.DatabaseManager;
import io.tennis_scoreboard.demo.DemoMessages;
import io.tennis_scoreboard.demo.User;
import io.tennis_scoreboard.demo.payload.InjectionPayload;
import io.tennis_scoreboard.demo.payload.PrivilegeEscalationPayload;
import io.tennis_scoreboard.demo.query.SelectUserVulnerableQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Scanner;

public class PrivilegeEscalationAttack implements Attack {

    @Override
    public String getName() {
        return "Повышение привилегий (Native SQL)";
    }

    @Override
    public void execute(SessionFactory sf, Scanner scanner) {
        System.out.println(DemoMessages.ESCALATION_HEADER);
        System.out.println(DemoMessages.ESCALATION_GOAL);
        System.out.println(DemoMessages.ESCALATION_TECHNIQUE);

        DatabaseManager.displayUsersAsTable(sf, "Состояние ролей ДО атаки:", false);

        System.out.println(DemoMessages.ESCALATION_PROMPT_VICTIM);

        List<User> users = DatabaseManager.getAllUsers(sf);
        for (int i = 0; i < users.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + users.get(i).getUsername());
        }
        User victim;
        while (true) {
            System.out.print(DemoMessages.PROMPT_CHOICE);
            String choice = scanner.nextLine();
            try {
                int victimIndex = Integer.parseInt(choice) - 1;
                if (victimIndex >= 0 && victimIndex < users.size()) {
                    victim = users.get(victimIndex);
                    break;
                } else {
                    System.out.println(DemoMessages.INVALID_INPUT);
                }
            } catch (NumberFormatException e) {
                System.out.println(DemoMessages.INVALID_INPUT);
            }
        }

        InjectionPayload payload = new PrivilegeEscalationPayload(victim.getUsername());

        SelectUserVulnerableQuery vulnerableQuery = new SelectUserVulnerableQuery();
        String maliciousSql = vulnerableQuery.getMaliciousQuery(payload);

        System.out.println(DemoMessages.TAKEOVER_FINAL_SQL_INFO);
        System.out.println("    " + maliciousSql);

        System.out.print("\nНажмите Enter, чтобы выполнить атаку...");
        scanner.nextLine();

        try (Session session = sf.openSession()) {
            session.createNativeQuery(maliciousSql, User.class).list();
            System.out.println(">>> Атака выполнена!");
        } catch (Exception e) {
            System.out.println(">>> Атака не удалась: " + e.getMessage());
            return;
        }

        DatabaseManager.displayUsersAsTable(sf, "\nСостояние ролей ПОСЛЕ атаки:", false);
        System.out.printf(DemoMessages.ESCALATION_CONCLUSION, victim.getUsername());

        DatabaseManager.offerLoginOption(sf, scanner);
    }
}
package io.tennis_scoreboard.demo;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.logging.Level;

public class DatabaseManager {

    private static final List<String> PREDEFINED_NAMES = List.of(
            "alice", "bob", "charlie", "diana", "edward", "fiona", "george"
    );

    public static void setHibernateLoggingLevel(Level level) {
        java.util.logging.Logger.getLogger("org.hibernate").setLevel(level);
    }

    public static SessionFactory setupSessionFactory() {
        Configuration configuration = new Configuration();
        configuration.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        configuration.setProperty("hibernate.connection.url", "jdbc:h2:mem:oop_demo_advanced;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        configuration.setProperty("hibernate.connection.username", "sa");
        configuration.setProperty("hibernate.connection.password", "");
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        configuration.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        configuration.setProperty("hibernate.show_sql", "false");
        configuration.setProperty("hibernate.format_sql", "true");
        configuration.addAnnotatedClass(User.class);

        return configuration.buildSessionFactory();
    }

    public static void seedWithStandardUsers(SessionFactory sf) {
        try (Session session = sf.openSession()) {
            Transaction transaction = session.beginTransaction();
            for (String name : PREDEFINED_NAMES) {
                Query<User> query = session.createQuery("FROM User WHERE lower(username) = :name", User.class);
                query.setParameter("name", name.toLowerCase());
                if (query.list().isEmpty()) {
                    session.persist(new User(name, "password_for_" + name, "USER"));
                }
            }
            transaction.commit();
        }
    }

    public static List<User> getAllUsers(SessionFactory sf) {
        try (Session session = sf.openSession()) {
            return session.createQuery("FROM User", User.class).list();
        }
    }

    public static boolean registerUserVulnerable(SessionFactory sf, String username, String password) {
        try (Session session = sf.openSession()) {
            String hqlCheck = "FROM User u WHERE lower(u.username) = lower('" + username + "')";
            if (!session.createQuery(hqlCheck, User.class).list().isEmpty()) {
                return false;
            }
            Transaction tx = session.beginTransaction();
            session.persist(new User(username, password, "STUDENT"));
            tx.commit();
            return true;
        } catch (Exception e) {
            System.err.println("    [!!!] Произошла критическая ошибка при регистрации: " + e.getMessage());
            return false;
        }
    }

    public static Optional<User> loginUserSafe(SessionFactory sf, String username, String password) {
        try (Session session = sf.openSession()) {
            String hql = "FROM User u WHERE lower(u.username) = :uname AND u.password = :pass";
            Query<User> query = session.createQuery(hql, User.class);
            query.setParameter("uname", username.toLowerCase());
            query.setParameter("pass", password);
            return query.uniqueResultOptional();
        }
    }

    public static void displayUsersAsTable(List<User> users, String message, boolean showPasswords) {
        System.out.println("\n" + message);
        if (users.isEmpty()) {
            System.out.println("    (база данных пуста)");
            return;
        }

        int maxIdWidth = "ID".length();
        int maxUsernameWidth = "USERNAME".length();
        int maxPasswordWidth = "PASSWORD".length();
        int maxRoleWidth = "ROLE".length();

        for (User user : users) {
            if (String.valueOf(user.getId()).length() > maxIdWidth) {
                maxIdWidth = String.valueOf(user.getId()).length();
            }
            if (user.getUsername().length() > maxUsernameWidth) {
                maxUsernameWidth = user.getUsername().length();
            }
            String password = showPasswords ? user.getPassword() : "[ЗАЩИЩЕНО]";
            if (password.length() > maxPasswordWidth) {
                maxPasswordWidth = password.length();
            }
            if (user.getRole().length() > maxRoleWidth) {
                maxRoleWidth = user.getRole().length();
            }
        }

        String format = "| %-" + maxIdWidth + "s | %-" + maxUsernameWidth + "s | %-" + maxPasswordWidth + "s | %-" + maxRoleWidth + "s |%n";
        String separator = "+" + "-".repeat(maxIdWidth + 2) + "+" + "-".repeat(maxUsernameWidth + 2) + "+" + "-".repeat(maxPasswordWidth + 2) + "+" + "-".repeat(maxRoleWidth + 2) + "+%n";

        System.out.printf(separator);
        System.out.printf(format, "ID", "USERNAME", "PASSWORD", "ROLE");
        System.out.printf(separator);

        for (User user : users) {
            String password = showPasswords ? user.getPassword() : "[ЗАЩИЩЕНО]";
            System.out.printf(format, user.getId(), user.getUsername(), password, user.getRole());
        }
        System.out.printf(separator);
    }

    public static void displayUsersAsTable(SessionFactory sf, String message, boolean showPasswords) {
        List<User> users = getAllUsers(sf);

        displayUsersAsTable(users, message, showPasswords);
    }

    public static void promptForLogin(SessionFactory sf, Scanner scanner) {
        System.out.println(DemoMessages.LOGIN_FORM_HEADER);
        System.out.print(DemoMessages.LOGIN_PROMPT_USERNAME);
        String username = scanner.nextLine();
        System.out.print(DemoMessages.LOGIN_PROMPT_PASSWORD);
        String password = scanner.nextLine();

        Optional<User> user = loginUserSafe(sf, username, password);
        if (user.isPresent()) {
            System.out.printf(DemoMessages.LOGIN_FORM_SUCCESS, user.get().getUsername(), user.get().getRole());
            System.out.println();
        } else {
            System.out.println(DemoMessages.LOGIN_FORM_FAILURE);
        }
    }

    public static void offerLoginOption(SessionFactory sf, Scanner scanner) {
        while (true) {
            System.out.println(DemoMessages.LOGIN_MINI_MENU_HEADER);
            System.out.println(DemoMessages.LOGIN_MINI_MENU_CHOICE_1);
            System.out.println(DemoMessages.LOGIN_MINI_MENU_CHOICE_0);
            System.out.print(DemoMessages.PROMPT_CHOICE);
            String choice = scanner.nextLine();

            if ("1".equals(choice)) {
                promptForLogin(sf, scanner);
            } else if ("0".equals(choice)) {
                break;
            } else {
                System.out.println(DemoMessages.INVALID_INPUT);
            }
        }
    }
}


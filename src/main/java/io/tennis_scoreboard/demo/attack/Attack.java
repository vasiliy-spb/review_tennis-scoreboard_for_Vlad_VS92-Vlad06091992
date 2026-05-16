package io.tennis_scoreboard.demo.attack;

import org.hibernate.SessionFactory;

import java.util.Scanner;

public interface Attack {

    String getName();

    void execute(SessionFactory sf, Scanner scanner);
}
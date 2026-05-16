package io.tennis_scoreboard.servlets;

import io.tennis_scoreboard.service.MatchOnGoingProcessor;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.UUID;

@WebServlet("/new-match")
public class NewMatchServlet extends HttpServlet {

    // Все строковые литералы лучше вынести в `private static final` константы с понятными именами.
        // Именованная константа делает код более семантически понятным.

    // Отсутствует явный модификатор доступа
    MatchOnGoingProcessor matchOnGoingProcessor;

    @Override
    public void init() {
        // Для получения объектов из контекста можно использовать "естественные константы" — Service.class.getSimpleName() или Service.class.getName()
         matchOnGoingProcessor = (MatchOnGoingProcessor) getServletContext().getAttribute("matchOnGoingProcessor");
    }

    // Метод переопределяет метод родительского класса, поэтому должен быть помечен аннотацией @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        RequestDispatcher requestDispatcher = request.getRequestDispatcher("/WEB-INF/views/jsp/new-match.jsp");
        requestDispatcher.forward(request, response);
    }


    // Метод переопределяет метод родительского класса, поэтому должен быть помечен аннотацией @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {

        // В проекте есть класс Player, поэтому "чистые" названия player лучше оставить полям и переменным именно этого типа,
            // а для строк (String) выбирать более подходящие имена, например playerName.
       String player1 = request.getParameter("playerEntity1");

       // В проекте есть класс Player, поэтому "чистые" названия player лучше оставить полям и переменным именно этого типа,
            // а для строк (String) выбирать более подходящие имена, например playerName.
       String player2 = request.getParameter("playerEntity2");

        PrintWriter out = response.getWriter();


        // Блоки отладочного кода нужно удалять перед выполнением коммита.
        if(player1.equals("ваня")){
            response.setStatus(400);
            out.print("Абшибка");
            request.setAttribute("message", "нихуя себ");
            response.sendRedirect("/tennis_scoreboard/new-match" );
            return;
        }

        // Сервлет не должен заниматься бизнес-логикой (генерировать ID для матча) — это обязанность сервиса.
            // (см. файл "Принцип разделения ответственности (Separation of Concerns).md" в этом же пакете)
        // Более подходящим было бы название matchId.
        UUID newGameId = UUID.randomUUID();
        matchOnGoingProcessor.startMatch(newGameId, player1, player2);

        response.sendRedirect( request.getContextPath() + "/match-score" + '/' + newGameId);
    }



}
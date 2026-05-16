package io.tennis_scoreboard.servlets;

import io.tennis_scoreboard.dao.MatchDao;
import io.tennis_scoreboard.entity.MatchData;
import io.tennis_scoreboard.entity.MatchViewData;
import io.tennis_scoreboard.service.MatchOnGoingProcessor;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/match-score/*") // TODO: По ТЗ id матча должен передаваться как параметр, а не быть частью самого URL. Стоит изменить аннотацию сервлета с @WebServlet("/match-score/*") на @WebServlet("/match-score")
public class MatchScoreServlet extends HttpServlet {

    // У полей отсутствуют явные модификаторы доступа.

    // TODO: Сервлет берёт на себя лишнюю ответственность — оркестрирует взаимодействие между несколькими компонентами и занимается бизнес-логикой,
        // хотя его задача — только принимать HTTP-запросы и делегировать их обработку. Это нарушает принцип единственной ответственности (SRP)
        // и делает код сервлета более сложным и трудным для тестирования.
        // Сервлет должен быть "тонким контроллером", делегирующим всю бизнес-логику одному фасадному сервису.
        // (см. файл "Архитектурный анти-паттерн: "Толстый контроллер" (Fat Controller).md" в этом же пакете)

    // TODO: Сервлет работает с доменной моделью `MatchData` и слоем DAO (`MatchDao`).
        // Это нарушает границы между слоями приложения и Принцип разделения ответственности
        // (см. файл "Принцип разделения ответственности (Separation of Concerns).md" в этом же пакете).
        // Сервлет не должен работать с доменными моделями и DAO — ему это не нужно для выполнения его задачи.

    // Все строковые литералы лучше вынести в `private static final` константы с понятными именами.
        // Именованная константа делает код более семантически понятным.

    MatchOnGoingProcessor matchOnGoingProcessor;

    // Сервлет не должен зависеть от DAO — это смешивает слои (см. файл "Принцип разделения ответственности (Separation of Concerns).md" в этом же пакете)
    MatchDao matchDao;

    @Override
    public void init() {
        // Для получения объектов из контекста можно использовать "естественные константы" — Service.class.getSimpleName() или Service.class.getName()
        matchOnGoingProcessor = (MatchOnGoingProcessor) getServletContext().getAttribute("matchOnGoingProcessor");
        matchDao = (MatchDao) getServletContext().getAttribute("matchDao");
    }

    // Метод переопределяет метод родительского класса, поэтому должен быть помечен аннотацией @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {

        // TODO: ID матча должен быть параметром запроса и получаться через request.getParameter()
        String matchId = request.getPathInfo().substring(1);

        // TODO: Сервлет не должен работать с доменными моделями
        MatchData matchData = matchOnGoingProcessor.getMatchData(UUID.fromString(matchId));
        MatchViewData matchViewData = matchData.getMatchViewData();
        RequestDispatcher requestDispatcher = request.getRequestDispatcher("/WEB-INF/views/jsp/match-score.jsp");

        request.setAttribute("matchViewData", matchViewData);
        requestDispatcher.forward(request, response);
    }

    // Метод переопределяет метод родительского класса, поэтому должен быть помечен аннотацией @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {

        // TODO: ID матча должен быть параметром запроса и получаться через request.getParameter()
        String matchId = request.getPathInfo().substring(1);
        BufferedReader reader = request.getReader();
        String player = "";
        String line;

        // Логика line.contains("playerOne") ненадёжна, так как просто ищет подстроку. Если в теле запроса по какой-то причине
            // окажутся оба слова (playerOne и playerTwo), результат будет непредсказуемым — логика выберет того, кто встретился в тексте последним.
        // ТЗ подразумевает стандартную отправку HTML-формы, когда данные приходят в виде пар "ключ=значение" (например, winningPlayer=playerOne).
            // Для получения таких данных в сервлетах предназначен метод request.getParameter("имя_ключа").
        while ((line = reader.readLine()) != null) {

            if (line.contains("playerOne")) {
                player = "playerOne";
            }

            if (line.contains("playerTwo")) {
                player = "playerTwo";
            }
        }

        // Нет обработки исключения при парсинге ID (метод UUID.fromString может выбрасывать IllegalArgumentException)
        UUID uuid = UUID.fromString(matchId);
        matchOnGoingProcessor.updateMatchProgress(uuid, player);

        // TODO: Сервлет не должен работать с доменными моделями
        MatchData matchData = matchOnGoingProcessor.getMatchData(uuid);

        // TODO: Сервлет не должен заниматься бизнес-логикой. Это обязанность сервисного слоя.
        if(matchData.getIsFinished()){
            matchDao.addMatch(matchData);
        }

        // TODO: Текущий код конструирует URL вида: /context-path/match-score/match_uuid. Это URL, где ID является частью пути (path-параметр).
            // ТЗ требует URL вида: /context-path/match-score?uuid=match_uuid. То есть URL, где ID является параметром запроса (query-параметр).
            response.sendRedirect(request.getContextPath() + "/match-score" + '/' + matchId);
    }
}
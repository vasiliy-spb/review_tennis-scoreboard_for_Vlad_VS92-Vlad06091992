package io.tennis_scoreboard.servlets;

import io.tennis_scoreboard.dao.Match;
import io.tennis_scoreboard.dao.MatchDao;
import io.tennis_scoreboard.service.MatchOnGoingProcessor;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@WebServlet("/results") // По ТЗ страница сыгранных матчей - `/matches`
public class ResultsServlet extends HttpServlet {

    // У полей отсутствуют явные модификаторы доступа.

    // TODO: Сервлет берёт на себя лишнюю ответственность — оркестрирует взаимодействие между несколькими компонентами и занимается бизнес-логикой,
        // хотя его задача — только принимать HTTP-запросы и делегировать их обработку. Это нарушает принцип единственной ответственности (SRP)
        // и делает код сервлета более сложным и трудным для тестирования.
        // Сервлет должен быть "тонким контроллером", делегирующим всю бизнес-логику одному фасадному сервису.
        // (см. файл "Архитектурный анти-паттерн: "Толстый контроллер" (Fat Controller).md" в этом же пакете)

    // Все строковые литералы лучше вынести в `private static final` константы с понятными именами.
        // Именованная константа делает код более семантически понятным.

    // TODO: Сервлет передаёт в слой представления JPA сущности (`List<Match> matches`).
        // Передача Entity объектов в JSP не является хорошей практикой.
        // Это может привести к проблемам производительности (например, ленивая загрузка)
        // и безопасности (например, случайная передача чувствительных данных).
        // Кроме того, это связывает слой представления с моделью данных.
        // Лучше использовать DTO (Data Transfer Object) для передачи данных в представление.
        // DTO позволяют контролировать, какие именно данные передаются.

    // TODO: Сервлет работает с JPA Entity (`List<Match> matches`) и слоем DAO (`MatchDao`).
        // Это нарушает границы между слоями приложения и Принцип разделения ответственности
        // (см. файл "Принцип разделения ответственности (Separation of Concerns).md" в этом же пакете).
        // Сервлет не должен работать с JPA Entity и DAO — эта логика должна быть скрыта за сервисом.

    MatchOnGoingProcessor matchOnGoingProcessor;
    MatchDao matchDao;

    @Override
    public void init() {
        matchOnGoingProcessor = (MatchOnGoingProcessor) getServletContext().getAttribute("matchOnGoingProcessor");
        matchDao = (MatchDao) getServletContext().getAttribute("matchDao");
    }

    // Метод переопределяет метод родительского класса, поэтому должен быть помечен аннотацией @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String name = request.getParameter("name") != null ? request.getParameter("name") : "";
        String page = request.getParameter("page");

        // Тело блока if всегда нужно оборачивать в {}
        if (name == null) name = "";
        String number = page == null ? "1" : page;

        // TODO: Сервлет не должен работать с Entity — эта логика должна быть в сервисе
        List<Match> matches = matchDao.getAllMatches(name, number);
        RequestDispatcher requestDispatcher = request.getRequestDispatcher("/WEB-INF/views/jsp/results.jsp");

        // Сервлет не должен передавать JPA Entity во View
        request.setAttribute("matches", matches);
        requestDispatcher.forward(request, response);
    }

    // TODO: Этот сервлет должен обрабатывать только GET-запросы. Метод doPost следует полностью удалить.
        // Вся необходимая логика уже есть в doGet, и именно он должен обрабатывать запросы от формы поиска.
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String name = URLEncoder.encode(request.getParameter("name") != null ? request.getParameter("name") : "", StandardCharsets.UTF_8);
        String page = request.getParameter("page");

        if (name == null) name = "";
        String number = page == null ? "1" : page;
        List<Match> matches = matchDao.getAllMatches(name, number);


        request.setAttribute("matches", matches);
        String redirectUrl = request.getContextPath() + "/results?name=" + name + "&page=" + page;
        response.sendRedirect(redirectUrl);
    }
}
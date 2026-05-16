package io.tennis_scoreboard.context;
import io.tennis_scoreboard.dao.MatchDao;
import io.tennis_scoreboard.service.MatchOnGoingProcessor;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;


// Стоит удалять комментарии (вроде того, что указан в следующей строке) из кода перед тем, как выполнять коммит
// Class
@WebListener
public class MyListenerGfg implements ServletContextListener {

    // Опечатка в названии класса MyListenerGfg —> MyListenerCfg

    // Можно подобрать более информативное название, например ContextListener

    // TODO: Класс не реализует метод `contextDestroyed`, который вызывается при остановке приложения.
        // В приложении есть ресурсы, которые требуют явного освобождения (например, `SessionFactory` в Hibernate, которая управляет пулом соединений).
        // Без реализации `contextDestroyed` нет гарантированного способа их закрыть.
        // Это приведёт к утечкам ресурсов, особенно в окружении сервера приложений, где приложение может многократно перезапускаться.

    // Нет явного модификатора доступа
    // Поле класса ServletContext ctx; не нужно. Можно вызывать sce.getServletContext() напрямую в методе.
    ServletContext ctx;

    // Метод переопределяет метод родительского класса, поэтому должен быть помечен аннотацией @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            MatchDao matchDao = new MatchDao();
            MatchOnGoingProcessor matchOnGoingProcessor = new MatchOnGoingProcessor();

            ctx = sce.getServletContext();

            // Для помещения объектов в контекст можно использовать "естественные константы" — Bean.class.getSimpleName() или Bean.class.getName()
            ctx.setAttribute("matchDao", matchDao);
            ctx.setAttribute("matchOnGoingProcessor", matchOnGoingProcessor);
        }

        catch (Exception e) {

            // Если при старте приложения не удалось создать ключевые компоненты, приложение не должно продолжать работать в полумёртвом состоянии.
                // Лучше обернуть исключение в RuntimeException и "уронить" приложение громко. Это сразу даст понять, что что-то пошло не так.

            // Лучше логировать исключение, а не выводить весть stack trace
            e.printStackTrace();
        }
    }
}
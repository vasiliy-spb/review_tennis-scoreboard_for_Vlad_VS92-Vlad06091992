package io.tennis_scoreboard.demo;

public final class DemoMessages {

    private DemoMessages() {
    }

    public static final String DISCLAIMER = """
             —————————————————————————————————————————————————————————————————————————————————————————————
            | ВАЖНОЕ ЗАМЕЧАНИЕ:                                                                           |
            | Вся информация и техники, представленные в этом симуляторе, предназначены                   |
            | строго для образовательных целей. Их задача — продемонстрировать уязвимости,                |
            | чтобы разработчики могли научиться создавать более надёжные и защищённые приложения.        |
            |                                                                                             |
            | Использование этих техник в реальных системах без разрешения владельца является незаконным. |
             —————————————————————————————————————————————————————————————————————————————————————————————
            """;

    public static final String WELCOME_MESSAGE = """
            ============================================================
             ДЕМОНСТРАЦИЯ SQL-ИНЪЕКЦИЙ
            ============================================================

            Это интерактивный симулятор, созданный для наглядной демонстрации опасности SQL и HQL инъекций.

            Симуляция разделена на 5 этапов:
              1. РЕГИСТРАЦИЯ: Создание учётной записи в системе.
              2. НАПОЛНЕНИЕ МИРА: Добавление в базу данных других пользователей для симуляции рабочей среды.
              3. РЕЖИМ АТАКИ: Демонстрация нескольких техник атак.
              4. АНАЛИЗ ПОСЛЕДСТВИЙ: Оценка нанесённого ущерба.
              5. ЗАВЕРШЕНИЕ: Подведение итогов.

            Цель симуляции — на практике понять, как работают уязвимости и почему так важна защита.
                        
            %s
                        
            Давайте начнём.
            """.formatted(DISCLAIMER);
    public static final String SEPARATOR = """
                    
            ------------------------------------------------------------------
            """;
    public static final String STAGE_1_HEADER = "[ЭТАП 1/5] РЕГИСТРАЦИЯ";
    public static final String STAGE_1_SUBHEADER = "Начальный этап: регистрация пользователя в системе.";
    public static final String PROMPT_LOGIN = "Введите логин: ";
    public static final String PROMPT_PASSWORD = "Введите пароль: ";
    public static final String REGISTRATION_SUCCESS = """
                        
            >>> РЕЗУЛЬТАТ: Регистрация прошла успешно!""";
    public static final String REGISTRATION_FAILURE = """
            >>> РЕЗУЛЬТАТ: Регистрация не удалась (возможно, пользователь с таким именем уже существует).""";
    public static final String STAGE_2_HEADER = "[ЭТАП 2/5] НАПОЛНЕНИЕ МИРА";
    public static final String STAGE_2_SUBHEADER = """
            Наполнение базы данных стандартным набором пользователей для симуляции реальной среды...
            """;
    public static final String STAGE_2_CONCLUSION = """
            >>> Мир успешно наполнен стандартными пользователями.
            """;
    public static final String PRESS_ENTER_TO_CONTINUE = """
            Нажмите Enter, чтобы перейти к следующему этапу...""";
    public static final String STAGE_3_HEADER = "[ЭТАП 3/5] РЕЖИМ АТАКИ";
    public static final String STAGE_3_SUBHEADER = """
            Демонстрация уязвимостей. Выберите атаку из списка
            (рекомендуется выполнять их по порядку для целостности сценария):""";
    public static final String PROMPT_CHOICE = "Ваш выбор: ";
    public static final String INVALID_INPUT = "Неверный ввод, попробуйте ещё раз.";
    public static final String INPUT_NOT_A_NUMBER = "Это не число. Попробуйте снова.";
    public static final String RECON_HEADER = """
                        
            --- Демонстрация атаки: Разведка вслепую ---""";
    public static final String RECON_MAIN_GOAL = """
                        
            ГЛАВНАЯ ЦЕЛЬ:
            Конечная цель атакующего — узнать названия столбцов в таблице с пользователями.""";
    public static final String RECON_PROBLEM = """
                        
            ПРОБЛЕМА:
            Атакующий действует "вслепую" и не знает ни точного числа столбцов в уязвимом запросе, 
            ни названия самой таблицы. Поэтому атака разбивается на несколько последовательных этапов.""";
    public static final String RECON_PLAN = """
                        
            ПЛАН АТАКИ:
              1. Этап 1: Узнать количество столбцов в запросе.
              2. Этап 2: Узнать имя таблицы, где хранятся пользователи.
              3. Этап 3: Узнать имена столбцов в этой таблице.
                        
            Далее будет разобран каждый этап в деталях.
            """;
    public static final String RECON_STEP_1_HEADER = """
            --- ЭТАП 1: ОПРЕДЕЛЕНИЕ КОЛИЧЕСТВА СТОЛБЦОВ ---
            """;
    public static final String RECON_STEP_1_GOAL = """
                        
            ЗАДАЧА ЭТАПА:
            Выяснить точное количество столбцов в SELECT-запросе, который выполняется на сервере. 
            Это критически важный параметр для дальнейших `UNION`-инъекций.""";
    public static final String RECON_STEP_1_TECHNIQUE = """
                        
            ТЕХНИКА: `ORDER BY`
            Атака использует особенность команды `ORDER BY`. В SQL она позволяет сортировать результат 
                по номеру столбца (`ORDER BY 1`, `ORDER BY 2` и т.д.). 
            Хитрость в том, что если запросить сортировку по несуществующему столбцу 
                (например, `ORDER BY 99`), база данных вернёт ошибку.
            Этот "сигнал об ошибке" используется как индикатор. 
            Атакующий перебирает числа, пока не найдёт максимальное, которое не вызывает ошибку.""";
    public static final String RECON_STEP_1_START_PROMPT = """
                
            Далее этот процесс будет продемонстрирован в действии.
                        
            Нажмите Enter, чтобы начать...""";
    public static final String RECON_PROMPT_ORDER_BY = "Введите число для `ORDER BY` или 'п' для завершения: ";
    public static final String RECON_PROMPT_CONFIRM_COUNT = "Итог этапа: определение количества столбцов. Введите число: ";
    public static final String RECON_CONFIRMATION_SUCCESS = "Верно! В запросе действительно 4 столбца. Переход к следующему этапу.";
    public static final String RECON_CONFIRMATION_FAILURE = "Неверно. Попробуйте поэкспериментировать с `ORDER BY` ещё раз.";
    public static final String RECON_TABLE_DISCOVERY_HEADER = """
                        
            --- Этап 2: Поиск названий таблиц ---""";
    public static final String RECON_TABLE_DISCOVERY_GOAL = """
            Известно, что в уязвимом запросе 4 столбца.
            Следующая цель — получить список всех таблиц в базе данных, чтобы найти целевую.""";
    public static final String RECON_TABLE_DISCOVERY_HOW_TO = """
                        
            ТЕХНИКА:
            Предполагается, что на сайте есть уязвимая форма поиска, код которой выглядит так:
                String sql = "SELECT * FROM demo_users WHERE demo_username = '" + userInput + "'";

            Вместо имени вводится полезная нагрузка:
                `' UNION SELECT NULL, TABLE_NAME, TABLE_SCHEMA, NULL FROM INFORMATION_SCHEMA.TABLES --`
                        
            Итоговый вредоносный запрос:
                SELECT * FROM demo_users
                WHERE demo_username = '' 
                UNION SELECT NULL, TABLE_NAME, TABLE_SCHEMA, NULL 
                FROM INFORMATION_SCHEMA.TABLES -- '
                        
            В результате запрос вернёт список всех таблиц из системного каталога `INFORMATION_SCHEMA`.
            """;
    public static final String RECON_TABLE_DISCOVERY_PROMPT = """
            Нажмите Enter, чтобы выполнить эту атаку...""";
    public static final String RECON_TABLE_DISCOVERY_CONCLUSION = """
                        
            Отлично! В нашей простой демо-базе сразу видна цель — %s.
            В реальной системе здесь был бы 'шум' из десятков других таблиц.""";
    public static final String RECON_COLUMN_DISCOVERY_HEADER = """
            --- Этап 3: Поиск названий столбцов ---
            """;
    public static final String RECON_COLUMN_DISCOVERY_GOAL = """
            Финальный шаг разведки: зная имя таблицы ('%s'), нужно узнать имена её столбцов.
            """;
    public static final String RECON_COLUMN_DISCOVERY_HOW_TO = """
                        
            ТЕХНИКА:
            Используется та же уязвимая форма поиска.
            Полезная нагрузка обращается к системной таблице `INFORMATION_SCHEMA.COLUMNS` 
            и фильтрует результат по имени таблицы:
                `' UNION SELECT NULL, COLUMN_NAME, NULL, NULL FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = '%s' --`
                        
            Итоговый вредоносный SQL-запрос:
                SELECT * FROM demo_users 
                WHERE demo_username = '' 
                UNION SELECT NULL, COLUMN_NAME, NULL, NULL 
                FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = '%s' -- '
            """;
    public static final String RECON_COLUMN_DISCOVERY_PROMPT = """
                        
            Нажмите Enter, чтобы получить список столбцов...""";
    public static final String RECON_COLUMN_DISCOVERY_INTERACTIVE_PROMPT = """
                        
            Проанализируйте результат. В каком столбце, судя по названию, хранятся пароли? 
            Введите его имя: """;
    public static final String RECON_COLUMN_DISCOVERY_INTERACTIVE_SUCCESS = "Верно! Разведка завершена: известны имена таблицы и ключевых столбцов.";

    public static final String TAKEOVER_HEADER = """
                        
            --- Демонстрация атаки: Захват аккаунта ---""";
    public static final String TAKEOVER_PART_1_GOAL = """
                        
            ЦЕЛЬ:
            Эта многоэтапная атака демонстрирует полный цикл взлома:
              1. Этап 1: Получение списка всех пользователей через HQL-инъекцию.
              2. Этап 2: Смена пароля для выбранной жертвы через SQL-инъекцию 'Stacked Query'.""";
    public static final String TAKEOVER_PART_1_HEADER = """
                        
            --- Этап 1: Разведка (утечка данных) ---""";
    public static final String TAKEOVER_PART_1_TECHNIQUE = """
                        
            ТЕХНИКА:
            Сначала атакующий получает список целей.
            Для этого используется HQL-инъекция `' OR '1'='1'` в уязвимом поиске:
                "FROM User u WHERE u.username = '" + userInput + "'"
                        
            Итоговый запрос
                FROM User u
                WHERE u.username = '' OR '1'='1' 
            заставляет базу данных вернуть ВСЕХ пользователей.
            """;
    public static final String TAKEOVER_PART_1_PROMPT = """
            Нажмите Enter, чтобы выполнить этап разведки...
            """;
    public static final String TAKEOVER_PART_2_HEADER = """
                        
            --- Этап 2: Смена пароля (Stacked Query) ---""";
    public static final String TAKEOVER_PART_2_TECHNIQUE = """
                        
            Теперь, когда атакующий видит всех пользователей, он может выбрать конкретную жертву.
            Для смены пароля используется другая, более мощная техника — 'Stacked Query' в Native SQL.
            Точка с запятой (;) позволяет выполнить вторую, вредоносную команду UPDATE сразу после оригинального SELECT.""";
    public static final String TAKEOVER_PROMPT_VICTIM = """
                        
            Выберите жертву из списка для смены пароля:""";
    public static final String TAKEOVER_PROMPT_NEW_PASSWORD = "Введите новый пароль для '%s': ";
    public static final String TAKEOVER_FINAL_SQL_INFO = """
                        
            Итоговый вредоносный SQL-запрос, который будет выполнен:""";

    public static final String MASS_UPDATE_HEADER = """
            --- Демонстрация атаки: Массовая смена паролей (SQL-инъекция) ---""";
    public static final String MASS_UPDATE_GOAL = """
            ЦЕЛЬ:
            Продемонстрировать классическую SQL-инъекцию со 'сложенным запросом' (stacked query),
            которая приводит к изменению данных для всех пользователей в таблице.""";
    public static final String MASS_UPDATE_TECHNIQUE = """
            ТЕХНИКА:
            Уязвимость находится в 'форме поиска', выполняющей 'сырой' SQL-запрос.
            Атакующий вводит полезную нагрузку, которая завершает `SELECT` и начинает новый `UPDATE`:
                `' ; UPDATE demo_users SET demo_password = '...' -- `
            Если драйвер БД это позволяет, обе команды выполнятся, и пароли всех пользователей будут изменены.""";
    public static final String MASS_UPDATE_PROMPT_PASSWORD = """
                        
            Для демонстрации введите единый пароль, который будет установлен для всех: """;
    public static final String MASS_UPDATE_CONCLUSION = """
                        
            ИТОГ АТАКИ: Пароли всех пользователей были изменены.""";

    public static final String ESCALATION_HEADER = """
                        
            --- Демонстрация атаки: Повышение привилегий (SQL-инъекция) ---""";
    public static final String ESCALATION_GOAL = """
                        
            ЦЕЛЬ:
            Продемонстрировать, как с помощью 'Stacked Query' инъекции можно выполнить
            целевое изменение данных — сменить роль конкретного пользователя на 'ADMIN'.""";
    public static final String ESCALATION_TECHNIQUE = """
                        
            ТЕХНИКА:
            Атака использует ту же уязвимость, что и массовая смена паролей.
            Отличие в полезной нагрузке: атакующий формирует точечный запрос `UPDATE`
            с условием `WHERE` для конкретной жертвы.
            Пример для жертвы 'bob': `' ; UPDATE demo_users SET demo_role = 'ADMIN' WHERE demo_username = 'bob' -- `""";
    public static final String ESCALATION_PROMPT_VICTIM = """
                        
            Выберите пользователя, чьи привилегии будут повышены до ADMIN:""";
    public static final String ESCALATION_CONCLUSION = """
                        
            ИТОГ АТАКИ: Пользователь '%s' получил права администратора.
            """;

    public static final String STAGE_4_HEADER = "[ЭТАП 4/5] АНАЛИЗ ПОСЛЕДСТВИЙ";
    public static final String STAGE_4_SUBHEADER = """
            Атаки завершены.
            Можете проверить последствия.
            Попробуйте выполнить вход в систему с учётными данными, указанными при первоначальной регистрации.
            """;
    public static final String LOGIN_FAILURE_CONCLUSION = """
                        
            >>> РЕЗУЛЬТАТ: ПРОВАЛ!
            Как и ожидалось, пароль был изменён во время одной из атак.
            Атака имела реальные и прямые последствия — первоначальный аккаунт больше не доступен.""";

    public static final String LOGIN_MINI_MENU_HEADER = """
                        
            Доступные действия:""";
    public static final String LOGIN_MINI_MENU_CHOICE_1 = "  1. Попробовать войти в систему";
    public static final String LOGIN_MINI_MENU_CHOICE_0 = "  0. Продолжить демонстрацию";
    public static final String LOGIN_FORM_HEADER = """
                        
            --- Форма входа ---""";
    public static final String LOGIN_PROMPT_USERNAME = "Введите логин: ";
    public static final String LOGIN_PROMPT_PASSWORD = "Введите пароль: ";
    public static final String LOGIN_FORM_SUCCESS = "✓ Доступ получен. Пользователь: %s, Роль: %s";
    public static final String LOGIN_FORM_FAILURE = "✗ Неправильный логин или пароль.";
}
# Структура и сценарии
```mermaid
classDiagram
MainActivity --> Feed : загружает XML
MainActivity --> Rates : пересчитывает
Feed --> Rates : создаёт
class Rates {
  String date
  Map rub
  convert(input,from,to)
}
```
```mermaid
sequenceDiagram
actor Пользователь
Пользователь->>MainActivity: Выбрать пару и сумму
MainActivity->>Rates: convert
Rates-->>MainActivity: Сумма или ошибка
MainActivity-->>Пользователь: Результат
```
```mermaid
sequenceDiagram
MainActivity->>Хранилище: Прочитать кэш
Хранилище-->>MainActivity: Последняя таблица или пусто
MainActivity->>Feed: Получить новую таблицу
alt Ответ корректен
Feed-->>MainActivity: Курсы
MainActivity->>Хранилище: Записать XML
else Ошибка
MainActivity->>MainActivity: Оставить прежнюю таблицу и показать сообщение
end
```

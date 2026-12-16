# Курс — конвертер валют для Android

Учебный проект по ПМ.01, вариант 4. Приложение получает [курсы Банка России](https://www.cbr.ru/scripts/XML_daily.asp), показывает дату и пересчитывает сумму при смене валюты. Комиссии банков в расчёт не входят.

<img src="docs/day6/screens/1.png" width="220" alt="Доллары в рубли"> <img src="docs/day6/screens/2.png" width="220" alt="Рубли в доллары"> <img src="docs/day6/screens/4.png" width="220" alt="Сохранённые курсы без сети">

## Запуск

1. Откройте в Android Studio папку с файлом `settings.gradle`. Для сборки нужны Android SDK 37 и встроенная Java Android Studio. Проект использует Gradle Wrapper.
2. Дождитесь синхронизации, выберите модуль app и устройство с Android 8.0 или новее. Нажмите Run.
3. При первом запуске подключитесь к интернету. Введите сумму и выберите две валюты. Для обратного расчёта нажмите «Поменять местами».

При потере связи приложение использует последнюю сохранённую таблицу. Проверяйте дату перед расчётом.

## Устройство проекта

- [MainActivity](app/src/main/java/ru/study/kurs/MainActivity.java) управляет формой, запускает загрузку в фоне и сохраняет XML в SharedPreferences.
- [Feed](app/src/main/java/ru/study/kurs/Feed.java) получает XML и проверяет его до записи.
- [Rates](app/src/main/java/ru/study/kurs/Rates.java) делит курс на номинал. Сумму умножает на рублёвую цену исходной валюты и делит на цену целевой. BigDecimal округляет результат до сотых.

## Проверки

В PowerShell из корня проекта с JDK в PATH выполните

```powershell
javac -encoding UTF-8 -d build/checks app/src/main/java/ru/study/kurs/Rates.java app/src/main/java/ru/study/kurs/Feed.java tests/Checks.java
java -cp build/checks ru.study.kurs.Checks
```

[23 проверки на учебных данных](docs/day7/run-v4.txt) · [Протокол Android](docs/day7/android.md) · [Ограничения](docs/day7/bug_reports.md)

## Документация

[Требования](docs/day1/ТЗ.md) · [Структура работ](docs/day1/WBS.png) · [Классы](docs/day2/classes.png) · [Пересчёт](docs/day2/convert.png) · [Обновление](docs/day2/update.png) · [Руководство пользователя](docs/user_guide.md)

Коммиты Practice Draft фиксируют подготовку материалов. Они не подтверждают индивидуальное авторство студентов.

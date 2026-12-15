# Разработчику
Android Studio, Gradle 9.6, Android Gradle Plugin 9.4.1, SDK 37. Используйте встроенный JDK. Из корня проекта запустите gradle :app:assembleDebug при наличии Gradle в PATH. APK в комплекте собран напрямую инструментами SDK (javac, D8, AAPT2, zipalign, apksigner). Для сборки Gradle может понадобиться доступ к Google Maven.
MainActivity управляет формой и SharedPreferences. Feed загружает XML и проверяет его до сохранения. Rates хранит цены и считает результат. Чтобы повторить автономные проверки из PowerShell с JDK:
```
javac -encoding UTF-8 -d build/check app/src/main/java/ru/study/kurs/Rates.java app/src/main/java/ru/study/kurs/Feed.java tests/Checks.java
java -cp build/check ru.study.kurs.Checks
```
Для совместной работы каждый клонирует файл командой git clone Kurs.bundle Kurs. Передавайте обновления через общий репозиторий после согласования площадки. Каждый коммит подписывайте собственным именем. Команды для проверки истории: git log --oneline --decorate и git tag.

# Знайди відмінності — Android

Невелика Android-гра українською мовою: знайди 5 відмінностей між двома малюнками.

## Як отримати APK через GitHub

1. Розпакуйте архів на телефоні або комп'ютері.
2. Відкрийте свій репозиторій: https://github.com/yurec06051995-blip/spot-difference-game
3. Натисніть **Add file → Upload files** (Додати файл → Завантажити файли).
4. Завантажте вміст папки проєкту (не сам ZIP) зі збереженням структури папок.
5. Натисніть **Commit changes** (Зафіксувати зміни).
6. Відкрийте вкладку **Actions / Дії**. Дочекайтеся завершення процесу **Build Android APK**.
7. Відкрийте успішний запуск workflow і завантажте артефакт **spot-difference-debug-apk**.

## Збірка локально

Потрібні JDK 17 та Gradle 8.9:
```bash
gradle assembleDebug
```
APK буде тут: `app/build/outputs/apk/debug/app-debug.apk`.

Проєкт використовує Kotlin, Jetpack Compose та Android Gradle Plugin.

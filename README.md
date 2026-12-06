# Noxis IPTV Desktop

Настольная версия Noxis IPTV для Windows (Kotlin + Compose Desktop + libVLC).

## Что умеет

- Плейлисты M3U по ссылке или из локального файла
- Каналы: список, поиск, выбор и воспроизведение
- Программа передач (XMLTV) с архивом
- Архив: будущие сверху, текущая по центру, прошедшие снизу; цвета как в Android-версии
- Напоминания на будущие передачи
- Тёмные темы оформления, «жидкое стекло», анимации tvOS
- Горячие клавиши: ← панели, → архив, Space пауза, F11 полноэкранный режим

## Сборка

Нужен JDK 17 и Gradle (используется wrapper).

```
gradlew.bat assemble
```

Готовый установщик: `build\compose\binaries\main\app\release\`.

## Запуск из IDE/Gradle

```
gradlew.bat run
```

## libVLC

Плеер использует libVLC через VLCJ. Для работы нужна установленная VLC (https://www.videolan.org/vlc/) либо dll в `vlc/` рядом с исполняемым файлом. VLCJ ищет libVLC автоматически через `NativeDiscovery`.

## Настройки и данные

Хранятся в `%USERPROFILE%\.noxis-iptv-desktop\`: `settings.properties`, `epg.xml`, `logos\`.

## Лицензия

Код проекта — MIT. VLCJ/libVLC — LGPL (см. лицензии библиотек).

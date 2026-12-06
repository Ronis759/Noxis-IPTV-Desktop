# Noxis IPTV Desktop

Настольная версия Noxis IPTV для Windows (Kotlin + Compose Desktop + libVLC).

## Что умеет

- Плейлисты M3U по ссылке или из локального файла
- Каналы: список, поиск, выбор и воспроизведение
- Программа передач (XMLTV) с архивом
- Архив: будущие сверху, текущая по центру, прошедшие снизу; цвета как в Android-версии
- Напоминания на будущие передачи
- Тёмные темы оформления, «жидкое стекло», анимации tvOS
- Плеер на libVLC: HLS, MPEG-TS, RTSP, полноэкранный режим

## Сборка

Нужен JDK 17 и Gradle (используется wrapper).

```
gradlew.bat build
```

## Портативная версия (без установки)

```
gradlew.bat createReleaseDistributable
```

Папка `build\compose\binaries\main-release\app\Noxis IPTV Desktop\` — полностью автономная:
скопируйте её куда угодно и запустите `Noxis IPTV Desktop.exe`. Установка не требуется.
GitHub Actions (`build.yml`) собирает и публикует именно портативный ZIP.

## Запуск из Gradle

```
gradlew.bat run
```

## libVLC

Плеер использует libVLC через VLCJ. Для воспроизведения нужна установленная VLC
(https://www.videolan.org/vlc/). Без неё приложение открывается, но показывает сообщение
«Для воспроизведения установите VLC».

## Настройки и данные

Хранятся в `%USERPROFILE%\.noxis-iptv-desktop\`: `settings.properties`, `epg.xml`, `logos\`.

## Лицензия

Код проекта — MIT. VLCJ/libVLC — LGPL (см. лицензии библиотек).

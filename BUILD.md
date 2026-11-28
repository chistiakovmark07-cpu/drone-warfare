# Как получить jar (Minecraft 26.3, Fabric)

Версии в проекте не менялись: Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.166.2+26.3, мод 0.3.0.

## Вариант 1. Локально
Нужны JDK 25 и Gradle 9+ (https://gradle.org/install/).

    cd dronewarfare
    gradle build

Готовый файл: `build/libs/drone-warfare-0.3.0.jar`
(`drone-warfare-0.3.0-sources.jar` — это исходники, в игру его класть не нужно).

## Вариант 2. Без установки, через GitHub
1. Создай репозиторий на GitHub и залей туда содержимое папки `dronewarfare`.
2. Открой вкладку Actions, запусти workflow `build` (или он стартует сам после push).
3. Когда он завершится, скачай артефакт `drone-warfare-jar`.

## Установка
Положи `drone-warfare-0.3.0.jar` и Fabric API для 26.3 в папку `mods`.

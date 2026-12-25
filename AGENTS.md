# Правила проекта

## Перед изменениями
Прочитай [docs/architecture.md](docs/architecture.md) и описание задачи.

## Стиль кода
- Следуй правилам и актуальным примерам проекта.
- Архитектура Clean Architecture (presentation, domain, data, di).
- UI на Jetpack Compose с использованием State Hoisting.

## Проверка
Укажи, как собрать приложение, запустить тесты и проверить экран.
- Сборка: `./gradlew :app:assembleDebug`
- Тесты: `./gradlew :app:testDebugUnitTest`
- Экран: проверить карточку приложения и полноэкранный просмотр снимков на эмуляторе/устройстве.

## Коммиты
- Одно связанное изменение.
- Формат Conventional Commits (`feat: ...`, `fix: ...`, `docs: ...`, `test: ...`).
- Сообщение по-русски или по-английски.

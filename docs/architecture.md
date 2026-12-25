# Устройство проекта VkEducation

## Пакеты
- `presentation` — UI на Jetpack Compose (`AppDetailsScreen.kt`, `ShowcaseBlock.kt`, `MainActivity.kt`), ViewModels (`AppDetailsViewModel.kt`, `MainViewModel.kt`), состояние экрана.
- `domain` — доменные модели (`AppItem.kt`, `AppDetails.kt`, `ScreenshotItem.kt`), интерфейсы репозиториев (`AppRepository.kt`, `AppDetailsRepository.kt`).
- `data` — реализация репозиториев (`AppDetailsRepositoryImpl.kt`), DTO (`AppDto.kt`), Room DAO (`AppDetailsDao.kt`), Retrofit API (`CatalogApi.kt`), мапперы (`AppMapper.kt`).
- `di` — модули Hilt (`AppModule.kt`).

## Как карточка получает данные и Compose узнаёт об изменении состояния
1. При выборе приложения в списке вызывется `detailsViewModel.setApp(app)`.
2. `AppDetailsViewModel` подписывается на Flow из `AppDetailsRepository.observeAppDetails(id)`.
3. `AppDetailsRepositoryImpl` читает данные из `AppDetailsDao` (Room DB).
4. При изменении данных в Room DAO эмитит новое значение, которое мапится в `AppDetails`.
5. `AppDetailsViewModel` обновляет `StateFlow<AppDetailsState>`.
6. Экран `AppDetailsScreen` подписывается на состояние через `collectAsState()` и выполняет Recomposition.

## Пример получения зависимостей во ViewModel
`AppDetailsViewModel` получает `AppDetailsRepository` через конструктор с аннотацией `@Inject`:
- [AppDetailsViewModel.kt](file:///home/redyis/AndroidStudioProjects/AScuddlyfunicular/app/src/main/java/com/redyis/as_cuddly_funicular/presentation/viewmodel/AppDetailsViewModel.kt)
- [AppModule.kt](file:///home/redyis/AndroidStudioProjects/AScuddlyfunicular/app/src/main/java/com/redyis/as_cuddly_funicular/di/AppModule.kt)
- [AppDetailsRepository.kt](file:///home/redyis/AndroidStudioProjects/AScuddlyfunicular/app/src/main/java/com/redyis/as_cuddly_funicular/domain/repository/AppDetailsRepository.kt)
- [AppDetailsRepositoryImpl.kt](file:///home/redyis/AndroidStudioProjects/AScuddlyfunicular/app/src/main/java/com/redyis/as_cuddly_funicular/data/repository/AppDetailsRepositoryImpl.kt)

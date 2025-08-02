# TreeNodes Repository

Реализация древовидной структуры с сохранением состояния и Jetpack Compose UI.

## Основные функции

- **Модель данных**:
    - Узлы (`Node`) с id, именем, parentId и списком детей
    - Имя генерируется из последних 20 байт SHA-256 хеша (Ethereum-стиль)

- **Операции**:
    - Добавление/удаление узлов (с поддеревьями)
    - Рекурсивная навигация по дереву
    - Автосохранение состояния в DataStore (JSON)

- **UI**:
    - Один экран с рекурсивной навигацией
    - LazyColumn для отображения детей
    - FAB для добавления новых узлов

## Ключевые компоненты

1. **NodeRepository**:
   ```kotlin
   suspend fun addNode(parentId: String)
   suspend fun deleteNode(nodeId: String)
   suspend fun saveTree()
   suspend fun loadTree()
   ```

2. **Сериализация**:
   - NodeModel ↔ NodeDto (без children)
   - JSON через DataStore

3. **DI через Hilt**

4. **Clean Architecture**:
   - domain, data, presentation слои
   - dto, model классы

## Технологии
   - Kotlin
   - Jetpack Compose
   - Coroutines/Flow
   - DataStore (Preferences)
   - Kotlinx.Serialization
   - Hilt
   - KSP

## Скринкаст


https://github.com/user-attachments/assets/c433e8af-daee-41c4-aeb4-35220dbaaf36



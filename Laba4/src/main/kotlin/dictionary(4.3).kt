/**
 * Хранит уникальные переводы в порядке добавления.
 * Регистр букв учитывается.
 */
internal class Dictionary {

    // Ключом таблицы является слово, а значением — множество его переводов
    private val translationsByWord = HashTable<MutableSet<String>>()

    // Добавляет новый перевод для указанного слова
    internal fun add(word: String, translation: String): Unit {

        // Получаем множество уже существующих переводов слова
        val translations = translationsByWord.get(word)

        // Проверяем, было ли слово ранее добавлено в словарь
        if (translations == null) {

            // Создаём множество переводов с сохранением порядка добавления
            translationsByWord.put(word, linkedSetOf(translation))
        } else {

            // Добавляем перевод в существующее множество без создания дубликатов
            translations.add(translation)
        }
    }

    /**
     * Для неизвестного слова список пуст.
     * Изменения словаря не затрагивают ранее выданные списки.
     */
    internal fun find(word: String): List<String> =

        // Создаём отдельный список переводов или возвращаем пустой список
        translationsByWord.get(word)?.toList().orEmpty()

    /**
     * Удаляет все переводы слова.
     * Возвращает false, если слова не было.
     */
    internal fun remove(word: String): Boolean =

        // Удаляем слово вместе со всеми его переводами из хеш-таблицы
        translationsByWord.remove(word)
}

/**
 * Проверяет добавление переводов, повторный ввод и удаление слова.
 */
fun main(): Unit {

    // Создаём пустой словарь для проверки его работы
    val dictionary = Dictionary()

    // Проверяем поиск слова, которого ещё нет в словаре
    check(dictionary.find("key").isEmpty())

    // Добавляем первый перевод слова
    dictionary.add("key", "ключ")

    // Сохраняем отдельный список переводов для проверки его независимости
    val firstTranslations = dictionary.find("key")

    // Добавляем второй перевод существующего слова
    dictionary.add("key", "клавиша")

    // Повторно добавляем перевод для проверки отсутствия дубликатов
    dictionary.add("key", "ключ")

    // Добавляем другое слово для проверки независимости записей
    dictionary.add("door", "дверь")

    // Проверяем, что ранее полученный список переводов не изменился
    check(firstTranslations == listOf("ключ"))

    // Проверяем уникальность переводов и сохранение порядка добавления
    check(dictionary.find("key") == listOf("ключ", "клавиша"))

    // Проверяем успешное удаление существующего слова
    check(dictionary.remove("key"))

    // Убеждаемся, что все переводы удалённого слова исчезли
    check(dictionary.find("key").isEmpty())

    // Повторное удаление отсутствующего слова должно вернуть false
    check(!dictionary.remove("key"))

    // Проверяем, что удаление одного слова не затронуло другое
    check(dictionary.find("door") == listOf("дверь"))

    // Сообщение выводится только при успешном прохождении всех тестов
    println("4.3. Тесты словаря пройдены")
}
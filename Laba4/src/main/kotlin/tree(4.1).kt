// Вершина дерева с номером и списком соседних вершин
private class Node(val number: Int) {

    // Храним связи с другими вершинами дерева
    val neighbors = mutableListOf<Node>()
}

// Хранит скобочную запись дерева и порядок посещения вершин
private data class Traversal(val brackets: String, val order: String)

// Преобразует строку с номерами вершин в список целых чисел
private fun parseNumbers(order: String): List<Int> =

    // Разделяем строку по запятым и обрабатываем каждый элемент
    order.split(',').mapIndexed { index, token ->

        // Убираем пробелы и проверяем, является ли элемент целым числом
        requireNotNull(token.trim().toIntOrNull()) {

            // Указываем позицию некорректного элемента
            "Ожидался целый номер на позиции ${index + 1}, получено «$token»"
        }
    }

// Восстанавливает дерево по скобкам и порядку обхода
private fun restoreTree(brackets: String, order: String): List<Node> {

    // Получаем номера вершин в порядке их посещения
    val numbers = parseNumbers(order)

    // Храним все созданные вершины дерева
    val nodes = mutableListOf<Node>()

    // В стеке остаётся путь от корня до последней незакрытой вершины
    val path = ArrayDeque<Node>()

    // Перебираем символы скобочной строки вместе с их позициями
    for ((index, symbol) in brackets.withIndex()) {

        // Определяем действие в зависимости от символа
        when (symbol) {

            // Открывающая скобка означает вход в новую вершину
            '(' -> {

                // Не допускаем появления нескольких отдельных деревьев
                require(nodes.isEmpty() || path.isNotEmpty()) {
                    "В строке несколько деревьев"
                }

                // Проверяем наличие номера для новой вершины
                require(nodes.size < numbers.size) {
                    "Не хватает номеров вершин"
                }

                // Создаём вершину со следующим номером из списка
                val node = Node(numbers[nodes.size])

                // Последняя вершина в стеке является родителем новой
                val parent = path.lastOrNull()

                // У корневой вершины родителя нет
                if (parent != null) {

                    // Добавляем связь от родителя к дочерней вершине
                    parent.neighbors.add(node)

                    // Обратная связь позволяет начинать обход с любой вершины
                    node.neighbors.add(parent)
                }

                // Сохраняем созданную вершину в общем списке
                nodes.add(node)

                // Новая вершина становится текущей вершиной обхода
                path.addLast(node)
            }

            // Закрывающая скобка означает выход из текущей вершины
            ')' -> {

                // Проверяем, есть ли вершина, из которой можно выйти
                require(path.isNotEmpty()) {
                    "Лишняя скобка ')' на позиции ${index + 1}"
                }

                // Удаляем текущую вершину из стека и возвращаемся к родителю
                path.removeLast()
            }

            // Любые символы, кроме скобок, считаются ошибкой
            else -> throw IllegalArgumentException(
                "Недопустимый символ «$symbol» на позиции ${index + 1}"
            )
        }
    }

    // После правильного обхода все открытые вершины должны быть закрыты
    require(path.isEmpty()) {
        "Не хватает закрывающих скобок"
    }

    // Каждой вершине должен соответствовать ровно один номер
    require(nodes.size == numbers.size) {
        "Номеров больше, чем вершин"
    }

    // Возвращаем список вершин восстановленного дерева
    return nodes
}

// Выполняет обход дерева в глубину из заданной вершины
private fun depthFirstTraversal(start: Node): Traversal {

    // StringBuilder позволяет дописывать скобки без создания новых строк
    val brackets = StringBuilder()

    // Храним номера вершин в порядке посещения
    val order = mutableListOf<Int>()

    // Рекурсивная функция обхода с учётом предыдущей вершины
    fun visit(node: Node, parent: Node?) {

        // Отмечаем вход в вершину открывающей скобкой
        brackets.append('(')

        // Запоминаем номер посещённой вершины
        order.add(node.number)

        // Перебираем все вершины, связанные с текущей
        for (neighbor in node.neighbors) {

            // Исключаем возврат к родителю, чтобы избежать бесконечной рекурсии
            if (neighbor !== parent) visit(neighbor, node)
        }

        // После посещения всех соседей отмечаем выход из вершины
        brackets.append(')')
    }

    // Начинаем обход без предыдущей вершины
    visit(start, null)

    // Объединяем скобочную запись и номера вершин в результат обхода
    return Traversal(brackets.toString(), order.joinToString(","))
}

// Проверяет обработку некорректных входных данных
private fun checkInvalidTree(brackets: String, order: String) {

    // Перехватываем исключение, чтобы ошибка не прервала выполнение тестов
    val failure = runCatching {
        restoreTree(brackets, order)
    }.exceptionOrNull()

    // Проверяем, что некорректные данные вызвали ожидаемое исключение
    check(failure is IllegalArgumentException) {
        "Ожидалась ошибка для «$brackets» и «$order»"
    }
}

// Проверяет восстановление дерева и правильность обхода
private fun testTree() {

    // Восстанавливаем дерево из примера задания
    val nodes = restoreTree("(()())", "3,4,2")

    // Проверяем обход из вершины 3
    check(depthFirstTraversal(nodes[0]) == Traversal("(()())", "3,4,2"))

    // Проверяем обход из вершины 4
    check(depthFirstTraversal(nodes[1]) == Traversal("((()))", "4,3,2"))

    // Проверяем обход из вершины 2
    check(depthFirstTraversal(nodes[2]) == Traversal("((()))", "2,3,4"))

    // Проверяем дерево, состоящее из одной вершины
    check(
        depthFirstTraversal(
            restoreTree("()", "10").single()
        ) == Traversal("()", "10")
    )

    // Проверяем отсутствие закрывающей скобки
    checkInvalidTree("(()", "1,2")

    // Проверяем наличие лишней закрывающей скобки
    checkInvalidTree("())", "1")

    // Проверяем наличие нескольких отдельных деревьев
    checkInvalidTree("()()", "1,2")

    // Проверяем наличие недопустимого символа
    checkInvalidTree("(x)", "1")

    // Проверяем недостаточное количество номеров вершин
    checkInvalidTree("(())", "1")

    // Проверяем избыточное количество номеров вершин
    checkInvalidTree("()", "1,2")

    // Проверяем использование текста вместо номера вершины
    checkInvalidTree("()", "abc")
}

/**
 * Проверяет восстановление дерева и показывает
 * обход из случайной вершины.
 */
fun main(): Unit {

    // Запускаем тесты перед демонстрацией работы программы
    testTree()

    // Восстанавливаем дерево из условия задания
    val nodes = restoreTree("(()())", "3,4,2")

    // Перебираем все вершины восстановленного дерева
    for (node in nodes) {

        // Выводим номер вершины и номера всех её соседей
        println("${node.number} -> ${node.neighbors.map { it.number }}")
    }

    // Случайно выбираем начальную вершину обхода
    val start = nodes.random()

    // Выполняем обход в глубину из выбранной вершины
    val traversal = depthFirstTraversal(start)

    // Выводим начальную вершину, скобочную запись и порядок обхода
    println("Обход из ${start.number}: ${traversal.brackets} ${traversal.order}")
}
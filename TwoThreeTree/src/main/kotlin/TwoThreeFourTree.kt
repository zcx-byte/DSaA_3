class TwoThreeFourTree<T : Comparable<T>> {

    // Класс отдельного узла дерева.
    private class Node<T> {

        // Список ключей узла.
        val keys = mutableListOf<T>()

        // Список ссылок на потомков.
        val children = mutableListOf<Node<T>>()

        // Проверка, является ли узел листом.
        fun isLeaf(): Boolean {
            return children.isEmpty()
        }
    }

    // Максимальное количество ключей в узле.
    private val maxKeys = 3

    // Минимальное количество ключей
    // в непустом некорневом узле.
    private val minKeys = 1

    // Ссылка на корень дерева.
    private var root: Node<T>? = null

    //ПОИСК
    fun search(value: T): Boolean {

        // Начинаем поиск с корня.
        return searchNode(root, value)
    }

    private fun searchNode(
        node: Node<T>?,
        value: T
    ): Boolean {

        // Если узла нет, элемент отсутствует.
        if (node == null) return false

        // Индекс текущего ключа.
        var i = 0

        // Ищем первый ключ, не меньший искомого.
        while (i < node.keys.size &&
            value > node.keys[i]
        ) {
            i++
        }

        // Если ключ совпал, возвращаем true.
        if (i < node.keys.size &&
            node.keys[i] == value
        ) {
            return true
        }

        // Если дошли до листа, элемент не найден.
        if (node.isLeaf()) return false

        // Продолжаем поиск в подходящем потомке.
        return searchNode(node.children[i], value)
    }

    //ДОБАВЛЕНИЕ

    fun insert(value: T) {

        // Запрещаем повторяющиеся ключи.
        if (search(value)) return

        // Если дерево пустое, создаём корень.
        if (root == null) {

            root = Node<T>()

            root!!.keys.add(value)

            return
        }

        // Если корень заполнен тремя ключами.
        if (root!!.keys.size == maxKeys) {

            // Создаём новый корень.
            val newRoot = Node<T>()

            // Старый корень становится его потомком.
            newRoot.children.add(root!!)

            // Разделяем заполненный узел.
            splitChild(newRoot, 0)

            // Обновляем корень дерева.
            root = newRoot
        }

        // Вставляем ключ в незаполненный узел.
        insertNonFull(root!!, value)
    }

    // Добавление в узел, который ещё не заполнен.
    private fun insertNonFull(node: Node<T>, value: T) {

        // Определяем позицию нового ключа.
        var i = 0

        while (i < node.keys.size &&
            value > node.keys[i]
        ) {
            i++
        }

        // Если узел является листом.
        if (node.isLeaf()) {

            // Вставляем ключ в нужную позицию.
            node.keys.add(i, value)

            return
        }

        // Если нужный потомок уже заполнен,
        // разделяем его до спуска.
        if (node.children[i].keys.size == maxKeys) {

            splitChild(node, i)

            // После разделения проверяем,
            // в какой из двух узлов нужно спуститься.
            if (value > node.keys[i]) {
                i++
            }
        }

        // Продолжаем вставку в нужного потомка.
        insertNonFull(node.children[i], value)
    }

    //БАЛАНСИРОВКА

    private fun splitChild(parent: Node<T>, i: Int) {

        // Получаем заполненного потомка.
        val child = parent.children[i]

        // Запоминаем средний ключ.
        val middle = child.keys[1]

        // Создаём два новых узла.
        val left = Node<T>()
        val right = Node<T>()

        // Распределяем крайние ключи.
        left.keys.add(child.keys[0])
        right.keys.add(child.keys[2])

        // Если узел внутренний,
        // распределяем его четырёх потомков.
        if (!child.isLeaf()) {

            left.children.add(child.children[0])
            left.children.add(child.children[1])

            right.children.add(child.children[2])
            right.children.add(child.children[3])
        }

        // Поднимаем средний ключ родителю.
        parent.keys.add(i, middle)

        // Заменяем старый узел левым.
        parent.children[i] = left

        // Добавляем правый узел.
        parent.children.add(i + 1, right)
    }

    //УДАЛЕНИЕ

    fun delete(value: T): Boolean {

        // Проверяем наличие элемента.
        if (!search(value)) return false

        // Запускаем рекурсивное удаление.
        deleteNode(root!!, value)

        // Если корень стал пустым.
        if (root!!.keys.isEmpty()) {

            // Его потомок становится новым корнем.
            // Если потомка нет, получаем null.
            root = root!!.children.firstOrNull()
        }

        return true
    }

    private fun deleteNode(node: Node<T>, value: T) {

        // Ищем позицию удаляемого ключа.
        var i = 0

        while (i < node.keys.size &&
            value > node.keys[i]
        ) {
            i++
        }

        // Если ключ находится в текущем узле.
        if (i < node.keys.size &&
            node.keys[i] == value
        ) {

            // Случай 1: удаление из листа.
            if (node.isLeaf()) {

                node.keys.removeAt(i)

                return
            }

            // Получаем левого и правого потомков.
            val left = node.children[i]
            val right = node.children[i + 1]

            // Случай 2: слева достаточно ключей.
            if (left.keys.size > minKeys) {

                // Находим максимальный ключ слева.
                val predecessor = getMax(left)

                // Заменяем удаляемый ключ.
                node.keys[i] = predecessor

                // Удаляем ключ из левого поддерева.
                deleteNode(left, predecessor)

            } else if (right.keys.size > minKeys) {

                // Случай 3: справа достаточно ключей.

                // Находим минимальный ключ справа.
                val successor = getMin(right)

                // Заменяем удаляемый ключ.
                node.keys[i] = successor

                // Удаляем ключ из правого поддерева.
                deleteNode(right, successor)

            } else {

                // Случай 4: оба потомка имеют
                // минимальное количество ключей.

                // Объединяем потомков.
                mergeChildren(node, i)

                // Удаляем ключ из объединённого узла.
                deleteNode(node.children[i], value)
            }

            return
        }

        // Если ключ не найден и узел является листом.
        if (node.isLeaf()) return

        // Перед спуском проверяем количество ключей.
        if (node.children[i].keys.size == minKeys) {

            // Подготавливаем потомка к удалению.
            i = prepareChild(node, i)
        }

        // Спускаемся в подготовленный узел.
        deleteNode(node.children[i], value)
    }

    //ПОДГОТОВКА ПОТОМКА

    private fun prepareChild(parent: Node<T>, i: Int): Int {

        // Если левый сосед может отдать ключ.
        if (i > 0 &&
            parent.children[i - 1].keys.size > minKeys
        ) {

            borrowFromLeft(parent, i)

            return i
        }

        // Если правый сосед может отдать ключ.
        if (i < parent.children.lastIndex &&
            parent.children[i + 1].keys.size > minKeys
        ) {

            borrowFromRight(parent, i)

            return i
        }

        // Если занять ключ невозможно,
        // выполняем объединение.
        if (i < parent.children.lastIndex) {

            // Объединяем с правым соседом.
            mergeChildren(parent, i)

            return i

        } else {

            // Объединяем с левым соседом.
            mergeChildren(parent, i - 1)

            // Индекс объединённого узла изменился.
            return i - 1
        }
    }

    //ЗАИМСТВОВАНИЕ СЛЕВА

    private fun borrowFromLeft(parent: Node<T>, i: Int) {

        // Получаем текущий узел.
        val child = parent.children[i]

        // Получаем левого соседа.
        val left = parent.children[i - 1]

        // Опускаем разделяющий ключ родителя.
        child.keys.add(0, parent.keys[i - 1])

        // Поднимаем последний ключ левого соседа.
        parent.keys[i - 1] =
            left.keys.removeAt(left.keys.lastIndex)

        // Если сосед имеет потомков,
        // переносим крайнего правого потомка.
        if (!left.isLeaf()) {

            child.children.add(
                0,
                left.children.removeAt(
                    left.children.lastIndex
                )
            )
        }
    }

    //ЗАИМСТВОВАНИЕ СПРАВА

    private fun borrowFromRight(parent: Node<T>, i: Int) {

        // Получаем текущий узел.
        val child = parent.children[i]

        // Получаем правого соседа.
        val right = parent.children[i + 1]

        // Опускаем разделяющий ключ родителя.
        child.keys.add(parent.keys[i])

        // Поднимаем первый ключ правого соседа.
        parent.keys[i] = right.keys.removeAt(0)

        // Переносим крайнего левого потомка соседа.
        if (!right.isLeaf()) {

            child.children.add(
                right.children.removeAt(0)
            )
        }
    }

    //ОБЪЕДИНЕНИЕ

    private fun mergeChildren(parent: Node<T>, i: Int) {

        // Получаем два соседних узла.
        val left = parent.children[i]
        val right = parent.children[i + 1]

        // Переносим разделяющий ключ родителя влево.
        left.keys.add(parent.keys.removeAt(i))

        // Добавляем ключи правого узла.
        left.keys.addAll(right.keys)

        // Добавляем потомков правого узла.
        left.children.addAll(right.children)

        // Удаляем ссылку на правый узел.
        parent.children.removeAt(i + 1)
    }

    //МИНИМУМ И МАКСИМУМ

    private fun getMax(node: Node<T>): T {

        // Если это лист, возвращаем последний ключ.
        if (node.isLeaf()) {
            return node.keys.last()
        }

        // Иначе спускаемся вправо.
        return getMax(node.children.last())
    }

    private fun getMin(node: Node<T>): T {

        // Если это лист, возвращаем первый ключ.
        if (node.isLeaf()) {
            return node.keys.first()
        }

        // Иначе спускаемся влево.
        return getMin(node.children.first())
    }

    //ВЫВОД ДЕРЕВА

    fun printTree() {

        // Проверяем наличие корня.
        if (root == null) {
            println("Дерево пустое")
            return
        }

        // Начинаем вывод с корня.
        printNode(root!!, 0)
    }

    private fun printNode(node: Node<T>, depth: Int) {

        // Выводим ключи с отступом.
        println("    ".repeat(depth) + node.keys)

        // Выводим дочерние узлы.
        for (child in node.children) {
            printNode(child, depth + 1)
        }
    }
}
class TwoThreeTree<T : Comparable<T>> {

    // Класс узла дерева.
    private class Node<T> {

        // Ключи, находящиеся внутри узла.
        val keys = mutableListOf<T>()

        // Ссылки на дочерние узлы.
        val children = mutableListOf<Node<T>>()

        // Если потомков нет, узел является листом.
        fun isLeaf(): Boolean {
            return children.isEmpty()
        }
    }

    // Ссылка на корень.
    // null означает, что дерево пустое.
    private var root: Node<T>? = null

    //ПОИСК
    // Публичный метод поиска элемента.
    fun search(value: T): Boolean {
        return searchNode(root, value)
    }

    // Рекурсивный поиск внутри дерева.
    private fun searchNode(
        node: Node<T>?,
        value: T
    ): Boolean {

        // Если узла нет, элемент не найден.
        if (node == null) return false

        // Индекс текущего ключа.
        var i = 0

        // Пропускаем ключи, меньшие искомого.
        while (i < node.keys.size &&
            value > node.keys[i]
        ) {
            i++
        }

        // Проверяем, совпадает ли найденный ключ.
        if (i < node.keys.size &&
            value == node.keys[i]
        ) {
            return true
        }

        // Если дошли до листа, элемента нет.
        if (node.isLeaf()) return false

        // Продолжаем поиск в нужном потомке.
        return searchNode(node.children[i], value)
    }

    //ДОБАВЛЕНИЕ
    fun insert(value: T) {

        // Не добавляем одинаковые элементы.
        if (search(value)) return

        // Если дерево пустое, создаём корень.
        if (root == null) {
            root = Node<T>()

            // Добавляем первый ключ.
            root!!.keys.add(value)

            return
        }

        // Рекурсивно вставляем элемент.
        insertNode(root!!, value)

        // Если корень переполнен,
        // необходимо создать новый корень.
        if (root!!.keys.size == 3) {

            // Создаём новый пустой узел.
            val newRoot = Node<T>()

            // Старый корень становится его потомком.
            newRoot.children.add(root!!)

            // Разделяем переполненного потомка.
            splitChild(newRoot, 0)

            // Обновляем ссылку на корень.
            root = newRoot
        }
    }

    // Рекурсивное добавление элемента.
    private fun insertNode(node: Node<T>, value: T) {

        /*
        Основные правила вставки
        - В одном узле может находиться один или два элемента.
        - Элементы внутри узла всегда отсортированы по возрастанию.
        - Новый элемент всегда вставляется в лист.
        - Если в узле становится три элемента, он разделяется, а средний элемент поднимается к родителю.
        */

        // Определяем позицию для вставки.
        var i = 0

        while (i < node.keys.size &&
            value > node.keys[i]
        ) {
            i++
        }

        // Если текущий узел является листом.
        if (node.isLeaf()) {

            // Вставляем ключ в нужную позицию.
            node.keys.add(i, value)

        } else {

            // Спускаемся в подходящего потомка.
            insertNode(node.children[i], value)

            // Если потомок переполнился,
            // разделяем его.
            if (node.children[i].keys.size == 3) {
                splitChild(node, i)
            }
        }
    }

    //БАЛАНСИРОВКА
    // Разделение узла с тремя ключами.
    private fun splitChild(parent: Node<T>, index: Int) {

        // Получаем переполненный узел.
        val child = parent.children[index]

        // Запоминаем средний ключ.
        val middle = child.keys[1]

        // Создаём левый узел.
        val left = Node<T>()

        // Создаём правый узел.
        val right = Node<T>()

        // Первый ключ переносим в левый узел.
        left.keys.add(child.keys[0])

        // Последний ключ переносим в правый узел.
        right.keys.add(child.keys[2])

        // Если разделяемый узел не является листом,
        // распределяем его потомков.
        if (!child.isLeaf()) {

            // Первые два потомка идут влево.
            left.children.add(child.children[0])
            left.children.add(child.children[1])

            // Последние два потомка идут вправо.
            right.children.add(child.children[2])
            right.children.add(child.children[3])
        }

        // Средний ключ поднимаем в родительский узел.
        parent.keys.add(index, middle)

        // Заменяем старого потомка левым узлом.
        parent.children[index] = left

        // Вставляем правый узел после левого.
        parent.children.add(index + 1, right)
    }

    //УДАЛЕНИЕ
    fun delete(value: T): Boolean {

        // Если элемента нет, удалять нечего.
        if (!search(value)) return false

        // Запускаем рекурсивное удаление.
        deleteNode(root!!, value)

        // После удаления корень может стать пустым.
        if (root!!.keys.isEmpty()) {

            // Если потомков нет, дерево стало пустым.
            // Иначе единственный потомок станет корнем.
            root = root!!.children.firstOrNull()
        }

        // Элемент успешно удалён.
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

        // Проверяем, находится ли ключ в текущем узле.
        if (i < node.keys.size &&
            node.keys[i] == value
        ) {

            // Если это лист, просто удаляем ключ.
            if (node.isLeaf()) {
                node.keys.removeAt(i)
                return
            }

            // Если это внутренний узел,
            // находим максимальный ключ слева.
            val predecessor = getMax(node.children[i])

            // Заменяем удаляемый ключ найденным.
            node.keys[i] = predecessor

            // Удаляем его из левого поддерева.
            deleteNode(node.children[i], predecessor)

        } else {

            // Если ключ не найден в текущем узле,
            // спускаемся в нужного потомка.
            if (node.isLeaf()) return

            deleteNode(node.children[i], value)
        }

        // Если потомок остался без ключей,
        // восстанавливаем баланс.
        if (node.children[i].keys.isEmpty()) {
            fixChild(node, i)
        }
    }

    // Поиск максимального ключа в поддереве.
    private fun getMax(node: Node<T>): T {

        // В листе максимальный ключ находится справа.
        if (node.isLeaf()) {
            return node.keys.last()
        }

        // Иначе спускаемся в крайнего правого потомка.
        return getMax(node.children.last())
    }

    //ВОССТАНОВЛЕНИЕ БАЛАНСА
    private fun fixChild(parent: Node<T>, i: Int) {

        // Получаем узел, оставшийся без ключей.
        val child = parent.children[i]

        // Случай 1: можно занять ключ у левого соседа.
        if (i > 0 &&
            parent.children[i - 1].keys.size == 2
        ) {

            val left = parent.children[i - 1]

            // Ключ родителя опускаем в пустой узел.
            child.keys.add(0, parent.keys[i - 1])

            // Последний ключ соседа поднимаем родителю.
            parent.keys[i - 1] =
                left.keys.removeAt(left.keys.lastIndex)

            // Если есть потомки, переносим крайнего.
            if (!left.isLeaf()) {
                child.children.add(
                    0,
                    left.children.removeAt(
                        left.children.lastIndex
                    )
                )
            }

            return
        }

        // Случай 2: можно занять ключ у правого соседа.
        if (i < parent.children.lastIndex &&
            parent.children[i + 1].keys.size == 2
        ) {

            val right = parent.children[i + 1]

            // Опускаем ключ родителя.
            child.keys.add(parent.keys[i])

            // Поднимаем первый ключ правого соседа.
            parent.keys[i] = right.keys.removeAt(0)

            // Переносим первого потомка соседа.
            if (!right.isLeaf()) {
                child.children.add(
                    right.children.removeAt(0)
                )
            }

            return
        }

        // Случай 3: объединение с левым соседом.
        if (i > 0) {

            val left = parent.children[i - 1]

            // Переносим разделяющий ключ родителя.
            left.keys.add(parent.keys.removeAt(i - 1))

            // Переносим ключи текущего узла.
            left.keys.addAll(child.keys)

            // Переносим его потомков.
            left.children.addAll(child.children)

            // Удаляем ссылку на лишний узел.
            parent.children.removeAt(i)

        } else {

            // Случай 4: объединение с правым соседом.
            val right = parent.children[i + 1]

            // Переносим разделяющий ключ родителя.
            child.keys.add(parent.keys.removeAt(i))

            // Добавляем ключи правого соседа.
            child.keys.addAll(right.keys)

            // Добавляем потомков правого соседа.
            child.children.addAll(right.children)

            // Удаляем ссылку на правого соседа.
            parent.children.removeAt(i + 1)
        }
    }

    //ВЫВОД ДЕРЕВА

    fun printTree() {

        // Проверяем, не пустое ли дерево.
        if (root == null) {
            println("Дерево пустое")
            return
        }

        // Начинаем вывод с корня и нулевой глубины.
        printNode(root!!, 0)
    }

    private fun printNode(node: Node<T>, depth: Int) {

        // Отступ зависит от глубины узла.
        println("    ".repeat(depth) + node.keys)

        // Рекурсивно выводим всех потомков.
        for (child in node.children) {
            printNode(child, depth + 1)
        }
    }
}
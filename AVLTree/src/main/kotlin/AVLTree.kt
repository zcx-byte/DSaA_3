class AVLTree {

    // Корень дерева. Изначально дерево пустое
    var root: Node? = null

    // Возвращаем высоту узла.
    // Если узла нет, его высота равна 0
    private fun height(node: Node?): Int {
        return node?.height ?: 0
    }

    // Высота узла равна максимальной высоте
    // его поддеревьев плюс сам узел
    private fun updateHeight(node: Node) {
        node.height = maxOf(
            height(node.left),
            height(node.right)
        ) + 1
    }

    // Коэффициент баланса:
    // высота левого поддерева минус высота правого.
    // Для сбалансированного узла допустимы -1, 0, 1
    private fun balanceFactor(node: Node): Int {
        return height(node.left) - height(node.right)
    }

    // Правый поворот применяется,
    // когда левое поддерево слишком высокое
    private fun rotateRight(node: Node): Node {

        // Левый потомок становится новым корнем
        val newRoot = node.left!!

        // Переносим правое поддерево нового корня
        // в левое поддерево старого корня
        node.left = newRoot.right

        // Старый корень становится правым потомком
        newRoot.right = node

        // После изменения структуры пересчитываем высоты.
        // Сначала старого корня, затем нового
        updateHeight(node)
        updateHeight(newRoot)

        return newRoot
    }

    // Левый поворот применяется,
    // когда правое поддерево слишком высокое
    private fun rotateLeft(node: Node): Node {

        // Правый потомок становится новым корнем
        val newRoot = node.right!!

        // Переносим поддерево, чтобы не потерять узлы
        node.right = newRoot.left

        // Старый корень становится левым потомком
        newRoot.left = node

        updateHeight(node)
        updateHeight(newRoot)

        return newRoot
    }

    // Восстановление баланса узла
    private fun balance(node: Node): Node {

        // После вставки или удаления высота могла измениться
        updateHeight(node)

        // Левое поддерево выше правого больше чем на 1
        if (balanceFactor(node) > 1) {

            // Если левый потомок наклонён вправо,
            // сначала делаем левый поворот потомка.
            // Это часть двойного поворота
            if (balanceFactor(node.left!!) < 0) {
                node.left = rotateLeft(node.left!!)
            }

            // Выполняем правый поворот самого узла
            return rotateRight(node)
        }

        // Правое поддерево выше левого больше чем на 1
        if (balanceFactor(node) < -1) {

            // Если правый потомок наклонён влево,
            // сначала поворачиваем его вправо
            if (balanceFactor(node.right!!) > 0) {
                node.right = rotateRight(node.right!!)
            }

            return rotateLeft(node)
        }

        // Если баланс не нарушен, повороты не нужны
        return node
    }

    // Публичная функция вставки.
    // Корень может измениться после балансировки
    fun insert(value: Int) {
        root = insertNode(root, value)
    }

    // Рекурсивная вставка элемента
    private fun insertNode(node: Node?, value: Int): Node {

        // Если дошли до пустого места,
        // создаём новый узел
        if (node == null) {
            return Node(value)
        }

        // Меньшие значения находятся слева,
        // большие значения — справа
        if (value < node.value) {
            node.left = insertNode(node.left, value)

        } else if (value > node.value) {
            node.right = insertNode(node.right, value)

        } else {

            // Одинаковые элементы не добавляем
            return node
        }

        // При возвращении из рекурсии
        // балансируем каждый узел на пути к корню
        return balance(node)
    }

    // Поиск минимального элемента поддерева.
    // В бинарном дереве поиска минимум находится слева
    private fun findMin(node: Node): Node {
        var current = node

        while (current.left != null) {
            current = current.left!!
        }

        return current
    }

    // Публичная функция удаления
    fun delete(value: Int) {
        root = deleteNode(root, value)
    }

    private fun deleteNode(node: Node?, value: Int): Node? {

        // Если дошли до пустого узла,
        // удаляемого значения в дереве нет
        if (node == null) {
            return null
        }

        // Ищем удаляемый элемент
        if (value < node.value) {
            node.left = deleteNode(node.left, value)

        } else if (value > node.value) {
            node.right = deleteNode(node.right, value)

        } else {

            // Мы нашли удаляемый узел

            // Случай 1: нет левого потомка.
            // Правый потомок занимает место удалённого узла.
            // Если потомков вообще нет, вернётся null
            if (node.left == null) {
                return node.right
            }

            // Случай 2: нет правого потомка.
            // Левый потомок занимает место удалённого узла
            if (node.right == null) {
                return node.left
            }

            // Случай 3: есть оба потомка.
            // Находим минимальный элемент справа
            val min = findMin(node.right!!)

            // Заменяем удаляемое значение найденным.
            // Так сохраняется порядок бинарного дерева поиска
            node.value = min.value

            // Удаляем исходный узел с минимальным значением,
            // чтобы в дереве не было дубликатов
            node.right = deleteNode(node.right, min.value)
        }

        // После удаления баланс мог нарушиться
        return balance(node)
    }

    // Поиск элемента
    fun search(value: Int): Boolean {

        // Начинаем поиск с корня
        var current = root

        while (current != null) {

            // Если значения совпали, элемент найден
            if (value == current.value) {
                return true
            }

            // Выбираем нужное поддерево
            if (value < current.value) {
                current = current.left
            } else {
                current = current.right
            }
        }

        // Дошли до пустого места — элемента нет
        return false
    }

    // Симметричный обход: левое поддерево,
    // текущий узел, правое поддерево.
    // Благодаря этому числа выводятся по возрастанию
    fun printTree(node: Node? = root) {
        if (node != null) {
            printTree(node.left)
            print("${node.value} ")
            printTree(node.right)
        }
    }
}

fun main() {
    val tree = AVLTree()

    // Добавляем элементы
    tree.insert(10)
    tree.insert(20)
    tree.insert(30)
    tree.insert(15)
    tree.insert(5)

    tree.printTree()
    println()

    // Проверяем наличие элемента
    println(tree.search(15))

    // Удаляем элемент
    tree.delete(20)

    tree.printTree()
}
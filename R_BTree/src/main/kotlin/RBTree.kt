class RBTree<T : Comparable<T>> {

    // NIL — общий чёрный узел, обозначающий отсутствие потомка.
    private val nil = Node<T>(null, false).also {
        it.left = it
        it.right = it
        it.parent = it
    }

    private var root: Node<T> = nil

    var size: Int = 0
        private set

    // --------------------------------------------------
    // ЛЕВЫЙ ПОВОРОТ
    // --------------------------------------------------

    private fun rotateLeft(x: Node<T>) {
        val y = x.right

        // Переносим левое поддерево y к x.
        x.right = y.left
        if (y.left !== nil) {
            y.left.parent = x
        }

        // Поднимаем y на место x.
        y.parent = x.parent

        if (x.parent === nil) {
            root = y
        } else if (x === x.parent.left) {
            x.parent.left = y
        } else {
            x.parent.right = y
        }

        // x становится левым потомком y.
        y.left = x
        x.parent = y
    }

    // --------------------------------------------------
    // ПРАВЫЙ ПОВОРОТ
    // --------------------------------------------------

    private fun rotateRight(y: Node<T>) {
        val x = y.left

        // Переносим правое поддерево x к y.
        y.left = x.right
        if (x.right !== nil) {
            x.right.parent = y
        }

        // Поднимаем x на место y.
        x.parent = y.parent

        if (y.parent === nil) {
            root = x
        } else if (y === y.parent.left) {
            y.parent.left = x
        } else {
            y.parent.right = x
        }

        // y становится правым потомком x.
        x.right = y
        y.parent = x
    }

    // --------------------------------------------------
    // ВСТАВКА
    // --------------------------------------------------

    fun insert(key: T): Boolean {
        var parent = nil
        var current = root

        // Ищем место для нового узла.
        while (current !== nil) {
            parent = current

            val c = key.compareTo(current.key!!)

            when {
                c < 0 -> current = current.left
                c > 0 -> current = current.right
                else -> return false
            }
        }

        // Создаём новый красный узел.
        val node = Node<T>(key, true).also {
            it.left = nil
            it.right = nil
            it.parent = parent
        }

        if (parent === nil) {
            root = node
        } else if (key < parent.key!!) {
            parent.left = node
        } else {
            parent.right = node
        }

        size++

        // Исправляем возможные нарушения правил дерева.
        fixInsert(node)

        return true
    }

    // Восстановление свойств после вставки.
    private fun fixInsert(node: Node<T>) {
        var z = node

        while (z.parent.red) {

            // Родитель находится слева от дедушки.
            if (z.parent === z.parent.parent.left) {

                val uncle = z.parent.parent.right

                // Случай 1: дядя красный.
                // Перекрашиваем родителя, дядю и дедушку.
                if (uncle.red) {
                    z.parent.red = false
                    uncle.red = false
                    z.parent.parent.red = true
                    z = z.parent.parent
                } else {

                    // Случай 2: узел справа от родителя.
                    if (z === z.parent.right) {
                        z = z.parent
                        rotateLeft(z)
                    }

                    // Случай 3: узел слева.
                    z.parent.red = false
                    z.parent.parent.red = true
                    rotateRight(z.parent.parent)
                }

            } else {

                // Симметричная ситуация: родитель справа.
                val uncle = z.parent.parent.left

                if (uncle.red) {
                    z.parent.red = false
                    uncle.red = false
                    z.parent.parent.red = true
                    z = z.parent.parent
                } else {

                    if (z === z.parent.left) {
                        z = z.parent
                        rotateRight(z)
                    }

                    z.parent.red = false
                    z.parent.parent.red = true
                    rotateLeft(z.parent.parent)
                }
            }
        }

        // Корень всегда должен быть чёрным.
        root.red = false
    }

    // --------------------------------------------------
    // ПОИСК
    // --------------------------------------------------

    fun contains(key: T): Boolean {
        var current = root

        while (current !== nil) {
            val c = key.compareTo(current.key!!)

            when {
                c < 0 -> current = current.left
                c > 0 -> current = current.right
                else -> return true
            }
        }

        return false
    }

    // --------------------------------------------------
    // УДАЛЕНИЕ
    // --------------------------------------------------

    fun remove(key: T): Boolean {
        val z = findNode(key) ?: return false

        var y = z
        var originalColor = y.red
        val x: Node<T>

        // Если нет левого потомка.
        if (z.left === nil) {
            x = z.right
            transplant(z, z.right)
        }

        // Если нет правого потомка.
        else if (z.right === nil) {
            x = z.left
            transplant(z, z.left)
        }

        // Если есть оба потомка.
        else {
            // Ищем минимальный узел справа.
            y = minimum(z.right)
            originalColor = y.red
            x = y.right

            if (y.parent === z) {
                x.parent = y
            } else {
                transplant(y, y.right)
                y.right = z.right
                y.right.parent = y
            }

            // Ставим найденный узел на место удаляемого.
            transplant(z, y)
            y.left = z.left
            y.left.parent = y
            y.red = z.red
        }

        size--

        // Если удалили чёрный узел, восстанавливаем баланс.
        if (!originalColor) {
            fixDelete(x)
        }

        return true
    }

    // Поиск узла по значению.
    private fun findNode(key: T): Node<T>? {
        var current = root

        while (current !== nil) {
            val c = key.compareTo(current.key!!)

            current = when {
                c < 0 -> current.left
                c > 0 -> current.right
                else -> return current
            }
        }

        return null
    }

    // Поиск минимального узла поддерева.
    private fun minimum(node: Node<T>): Node<T> {
        var current = node

        while (current.left !== nil) {
            current = current.left
        }

        return current
    }

    // Замена одного поддерева другим.
    private fun transplant(u: Node<T>, v: Node<T>) {
        if (u.parent === nil) {
            root = v
        } else if (u === u.parent.left) {
            u.parent.left = v
        } else {
            u.parent.right = v
        }

        v.parent = u.parent
    }

    // Восстановление свойств после удаления.
    private fun fixDelete(node: Node<T>) {
        var x = node

        while (x !== root && !x.red) {

            if (x === x.parent.left) {
                var sibling = x.parent.right

                // Случай 1: брат красный.
                if (sibling.red) {
                    sibling.red = false
                    x.parent.red = true
                    rotateLeft(x.parent)
                    sibling = x.parent.right
                }

                // Случай 2: оба потомка брата чёрные.
                if (!sibling.left.red && !sibling.right.red) {
                    sibling.red = true
                    x = x.parent
                } else {

                    // Случай 3: правый потомок брата чёрный.
                    if (!sibling.right.red) {
                        sibling.left.red = false
                        sibling.red = true
                        rotateRight(sibling)
                        sibling = x.parent.right
                    }

                    // Случай 4: правый потомок брата красный.
                    sibling.red = x.parent.red
                    x.parent.red = false
                    sibling.right.red = false
                    rotateLeft(x.parent)
                    x = root
                }

            } else {

                // Симметричные случаи: брат находится слева.
                var sibling = x.parent.left

                if (sibling.red) {
                    sibling.red = false
                    x.parent.red = true
                    rotateRight(x.parent)
                    sibling = x.parent.left
                }

                if (!sibling.right.red && !sibling.left.red) {
                    sibling.red = true
                    x = x.parent
                } else {

                    if (!sibling.left.red) {
                        sibling.right.red = false
                        sibling.red = true
                        rotateLeft(sibling)
                        sibling = x.parent.left
                    }

                    sibling.red = x.parent.red
                    x.parent.red = false
                    sibling.left.red = false
                    rotateRight(x.parent)
                    x = root
                }
            }
        }

        x.red = false
    }

    // --------------------------------------------------
    // ОБХОД ДЕРЕВА
    // --------------------------------------------------

    fun inOrder(): List<T> {
        val result = mutableListOf<T>()

        fun go(node: Node<T>) {
            if (node === nil) return

            go(node.left)
            result.add(node.key!!)
            go(node.right)
        }

        go(root)
        return result
    }
}

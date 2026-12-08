class BinarySearchTree <T:Comparable<T>> {

    var root: Node<T>? = null

    private var operation = 0


    fun insert(value:T) {
        root = insertRec(root, value)
    }

    // меньшие - нвлево
    // большее - направо
    // идёт рекурсивно, пока не наткнётся на null
    private fun insertRec(current: Node<T>?, value: T):Node<T>{

        // если текущий узел пустое место - создаём новый узел с нашим значением и возвращаем его
        if (current == null) return Node(value)

        when {

            // если новое значение значение меньеш текущего, рекурсивно вызываем нашу функцию для левого поддерева
            // и присваеваем результат в лево
            value < current.value -> current.left = insertRec(current.left, value)

            // если новое больше текущего, то присваиваем результат вправо
            value > current.value -> current.right = insertRec(current.right, value)

            else ->  return current
        }

        // возвращаем ссылку на текущий узел
        return current
    }

    fun search(value: T): Boolean {
        operation = 0

        val result = searchRec(root, value)

        println("Результат поиска: $result")
        println("Количество операций: $operation")

        return result
    }

    // current - проверяемый узел
    // value - значение, которое ищем
    private fun searchRec(current: Node<T>?, value: T): Boolean {

        // если элемента нету в дереве - то возвращаем false
        if (current == null) return false

        // считаем кол-во операций
        //увеличиваем счётчик тогда, когда происходит сравнение искомого значения с текущим
        operation++

        // если элемент совпадает с текущем узлом - возвращаем true
        if (value == current.value) return true

        operation++

        // если значение меньше текущего, ищем в левом поддереве. Если больше — в правом
        return if (value < current.value)
            searchRec(current.left, value)
        else
            searchRec(current.right, value)
    }

    fun delete(value: T){
        root = deletRec(root, value)
    }

    // node - узел, который мы будем проверять
    // value - значение, которое надо удалить
    private fun deletRec(node: Node<T>?, value: T): Node<T>?{

        if (node == null) return null

        when {
            // блок поиска, есть ли удаляемый элемент в дереве

            // если наше удаляемое значение меньше корня - то значит оно в левом поддерве
            value < node.value -> {
                node.left = deletRec(node.left, value)
                return node
            }  // рекрсивно - потому что само поддерево является бинарным деревом

           // если больше - значит в правом поддереве
            value > node.value -> {
                node.right = deletRec(node.right, value)
                return node
            }

            // тут мы уже нашли наш удаляемый элемент
            else  -> {

                // нет левого потомка - возвращаем правого
                if (node.left == null) return node.right

                // нет правого потомка - возвращаем левого
                if (node.right == null) return node.left

                // Есть два потомка.
                // Находим минимальное значение справа
                val minValue = findMin(node.right!!)

                // Заменяем значение удаляемого узла на найденное минимальное значение
                node.value = minValue

                // Удаляем старую копию минимального значения
                node.right = deletRec(node.right, minValue)
            }
        }

        // возвращаем наше дерево после удаления
        return node
    }

    // ищим самое маленькое число в правой части дерева
    private fun findMin(node: Node<T>): T{

        var current = node

        // пока слева есть элемент - идём дальше левее
        while (current.left != null){
            current = current.left!!
        }

        // когда слева элементов больше нет - мы нашли самое маленькое
        return current.value
    }
}
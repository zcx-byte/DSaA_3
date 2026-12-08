import java.util.Queue

class BynaryTree <T:Comparable<T>> {

    var root: Node<T>? = null

    // вставка в бинарное дерево
    fun insert(value: T) {

        val newNode = Node(value)

        if (root == null) {
            root = newNode
            return
        }

        // создаётся очередь, в который помещаем корневой узел
        // очередь будет хранить узлы, которые ещё предстоит проверить на наличие свободных
        // дочерних позиций
        // ArrayDeque - элементы можно быстро вставлять вначало и вконец и так же удалять их
        val queue = ArrayDeque<Node<T>>()
        queue.add(root!!)

        // выполняется до тех пор, пока в очереди есть узлы для проверки
        while (queue.isNotEmpty()) {

            // извлекаем первый узел из очереди
            val current = queue.removeFirst()

            // проверяется левый потомок
            if (current.left == null) {

                // если нет, то узел записывается туда
                current.left = newNode
                return      // прекращаем выполнение функции
            } else {

                //если существует - добавляем его в очередь
                queue.add(current.left!!)
            }

            // тоже самое с правым потомком
            if (current.right == null) {
                current.right = newNode
                return
            } else {
                queue.add(current.right!!)
            }
        }
    }

    // удаление
    fun delete(value: T) {
        if (root == null) {
            return
        }

        // Особый случай: удаляем единственный элемент (корень без потомков)
        if (root!!.left == null && root!!.right == null) {
            if (root!!.value == value) {
                root = null
            }
            return
        }

        // Используем BFS для поиска удаляемого узла и последнего узла
        val queue = ArrayDeque<Node<T>>()
        queue.add(root!!)

       //Эта переменная хранит ссылку на узел, значение которого совпадает с удаляемым.
        var nodeToDelete: Node<T>? = null

        //Эта переменная хранит ссылку на последний узел в дереве — самый правый узел на самом нижнем уровне.
        var lastNode: Node<T>? = null

        //Эта переменная хранит ссылку на родителя последнего узла.
        var parentOfLast: Node<T>? = null

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()

            lastNode = current

            // Проверяем, является ли текущий узел удаляемым
            if (current.value == value) {
                nodeToDelete = current
            }

            // Добавляем потомков в очередь и запоминаем родителя последнего узла
            if (current.left != null) {
                parentOfLast = current
                queue.add(current.left!!)
            }
            if (current.right != null) {
                parentOfLast = current
                queue.add(current.right!!)
            }
        }

        // Если удаляемый элемент не найден, ничего не делаем
        if (nodeToDelete == null) {
            return
        }

        // Копируем значение последнего узла в удаляемый узел
        nodeToDelete.value = lastNode!!.value

        // Удаляем последний узел из дерева
        if (parentOfLast != null) {
            if (parentOfLast.right == lastNode) {
                parentOfLast.right = null
            } else {
                parentOfLast.left = null
            }
        }
    }

    // левый прямой обход
    // сначала корень, потом левое поддерево, потом правое.
    private fun leftPreOrderRec(node: Node<T>?, result: MutableList<T>){

        if (node == null) return

        result.add(node.value)
        leftPreOrderRec(node.left, result) // левое поддерево
        leftPreOrderRec(node.right, result) // правое поддерево

        // после завершения рекурсии (в строке 120) рекурсия возвращается туда,
        // где она была вызвана в последний раз (строка 123)
        // код выполняется дальше  (строка 124) и записываем правое поддерево
    }


    fun leftPreOrder(): List<T> {
        val res = mutableListOf<T>()
        leftPreOrderRec(root, res)
        return res
    }

    // левый обратный обход
    // сначала левое поддерево, потом правое, потом корень.
    private fun leftPostOrderRec(node: Node<T>?, result: MutableList<T>){
        if (node == null) return

        leftPostOrderRec(node.left, result) // левое поддерево
        leftPostOrderRec(node.right, result) // правое поддерево
        result.add(node.value)
    }

    fun leftPostOrder(): List<T> {
        val res = mutableListOf<T>()
        leftPostOrderRec(root, res)
        return res
    }

    // правый прямой обход
    private fun rightPreOrderRec(node: Node<T>?, result: MutableList<T>){
        if (node == null) return

        result.add(node.value)
        rightPreOrderRec(node.right, result)
        rightPreOrderRec(node.left, result)
    }

    fun rightPreOrder(): List<T>{
        val res = mutableListOf<T>()

        rightPreOrderRec(root, res)
        return res
    }

    // правый обратный обход
    private fun rightPostOrderRecursive(node: Node<T>?, result: MutableList<T>){
        if (node == null) return

        rightPostOrderRecursive(node.right, result)
        rightPostOrderRecursive(node.left, result)
        result.add(node.value)
    }

    fun rightPostOrder(): List<T> {
        val res = mutableListOf<T>()
        rightPostOrderRecursive(root, res)
        return res
    }

    // вспомогательная функция по добавлению потомков в очередь
    private fun addChldrn(node: Node<T>, queue: ArrayDeque<Node<T>>){

        // если есть левый потомок - сначала добавляем в очередь его
        if (node.left != null){
            queue.addLast(node.left!!)
        }

        // затем правого в ту же очередь
        if (node.right != null){
            queue.addLast(node.right!!)
        }
    }

    // Обход в ширину (BFS):
    // сначала посещаем корень, затем его потомков по уровням,
    // на каждом уровне двигаемся слева направо.
    fun bfs(): MutableList<T> {

        // Создаём пустой список, в котором будем хранить
        // значения узлов в порядке их посещения.
        val result = mutableListOf<T>()

        // Создаём очередь для хранения узлов, которые предстоит обработать.
        // В очереди будут находиться ссылки на узлы дерева, а не их значения.
        val queue = ArrayDeque<Node<T>>()

        // Если корень отсутствует, значит дерево пустое.
        // Возвращаем пустой список и завершаем выполнение функции.
        if (root == null) return result

        // Добавляем корневой узел в конец очереди.
        queue.addLast(root!!)

        // Продолжаем обход, пока в очереди есть необработанные узлы.
        while (queue.isNotEmpty()) {

            // Извлекаем первый узел из очереди и удаляем его оттуда.
            // Сначала здесь будет извлечён корень
            val node = queue.removeFirst()

            // Добавляем значение извлечённого узла в итоговый список.
            // Например, после обработки корня result будет: [50].
            result.add(node.value)

            // Проверяем наличие потомков извлечённого узла.
            // Если левый потомок существует, добавляем его в конец очереди.
            // Затем, если существует правый потомок, добавляем и его.
            addChldrn(node, queue)
        }

        // Когда очередь станет пустой, все узлы дерева будут обработаны.
        // Возвращаем список со значениями в порядке обхода.
        return result
    }


    // Обратный обход в ширину:
    // сначала собираем дерево обычным BFS по уровням,
    // затем переворачиваем порядок уровней и узлов внутри каждого уровня.
    fun revBFS(): MutableList<T> {

        // Список, в котором будет храниться итоговый результат обхода.
        val result = mutableListOf<T>()

        // Создаём очередь для хранения узлов, которые предстоит обработать.
        val queue = ArrayDeque<Node<T>>()

        // Если дерево пустое, возвращаем пустой список и завершаем функцию.
        if (root == null) return result

        // Добавляем корневой узел в конец очереди.
        queue.addLast(root!!)

        // Создаём список списков для хранения всех уровней дерева.
        // Каждый внутренний список будет содержать узлы одного уровня.
        val levels = mutableListOf<MutableList<T>>()

        // Выполняем обход, пока в очереди остаются необработанные узлы.
        while (queue.isNotEmpty()) {

            // Запоминаем количество узлов в очереди на начало текущего уровня.
            // Это необходимо, чтобы обработать только узлы одного уровня,
            // даже если во время обхода в очередь добавляются их потомки.
            val levelSize = queue.size

            // Создаём новый пустой список для значений текущего уровня.
            val currentLevel = mutableListOf<T>()

            // Повторяем обработку столько раз, сколько узлов было
            // в очереди на начало текущего уровня.
            repeat(levelSize) {

                // Извлекаем первый узел из очереди и удаляем его оттуда.
                val node = queue.removeFirst()

                // Добавляем значение извлечённого узла в список текущего уровня.
                currentLevel.add(node.value)

                // Проверяем наличие потомков и добавляем их в очередь:
                // сначала левого, затем правого.
                addChldrn(node, queue)
            }

            // После обработки всех узлов текущего уровня
            // добавляем сформированный список в общий список уровней.
            levels.add(currentLevel)
        }

        // На этом этапе обычный BFS завершён:
        // все уровни дерева собраны в списке levels.
        // Теперь перебираем уровни в обратном порядке — снизу вверх.
        for (level in levels.asReversed()) {

            // Переворачиваем элементы внутри текущего уровня —
            // справа налево — и добавляем их в итоговый список.
            result.addAll(level.asReversed())
        }

        // Возвращаем результат обратного обхода в ширину.
        return result
    }
}

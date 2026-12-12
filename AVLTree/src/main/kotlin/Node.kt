// Узел АВЛ-дерева
data class Node<T>(var key: T) {
    var left: Node<T>? = null       // левый потомок
    var right: Node<T>? = null      // правый потомок
    var height: Int = 1             // высота нового узла равна 1
}
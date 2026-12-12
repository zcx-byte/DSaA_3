// Узел дерева. red = true — красный, false — чёрный.
data class Node<T>(
    var key: T?,
    var red: Boolean
) {
    lateinit var left: Node<T>
    lateinit var right: Node<T>
    lateinit var parent: Node<T>
}
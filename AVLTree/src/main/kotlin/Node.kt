// Класс одного узла дерева
data class Node(var value: Int) {

    // Ссылка на левого потомка
    var left: Node? = null

    // Ссылка на правого потомка
    var right: Node? = null

    // Высота нового узла равна 1,
    // так как у него пока нет потомков
    var height = 1
}
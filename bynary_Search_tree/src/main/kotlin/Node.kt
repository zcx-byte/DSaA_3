data class Node <T> (
    // само значение
    var value: T,

    //ссылка на левый узел
    var left: Node<T> ?= null,

    //ссылка на правый узел
    var right: Node<T> ?= null
)
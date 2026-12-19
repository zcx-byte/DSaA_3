// Тестирование 2–3-дерева.
fun testTwoThreeTree() {

    println("\n===== 2–3-дерево =====")

    // Создаём дерево целых чисел.
    val tree = TwoThreeTree<Int>()

    // Элементы для добавления.
    val values = listOf(10, 20, 30, 40, 50, 60, 70)

    // Проверяем поиск в пустом дереве.
    check(!tree.search(10))

    // Проверяем удаление из пустого дерева.
    check(!tree.delete(10))

    // Добавляем все элементы.
    for (value in values) {
        tree.insert(value)
    }

    println("После добавления:")

    tree.printTree()

    // Проверяем наличие всех добавленных элементов.
    for (value in values) {
        check(tree.search(value))
    }

    // Проверяем поиск отсутствующего элемента.
    check(!tree.search(100))

    // Проверяем добавление дубликата.
    tree.insert(30)

    // Удаляем элемент.
    check(tree.delete(30))

    // Проверяем, что элемент действительно удалён.
    check(!tree.search(30))

    println("\nПосле удаления 30:")

    tree.printTree()

    // Удаляем ещё один элемент.
    check(tree.delete(40))

    // Проверяем результат удаления.
    check(!tree.search(40))

    println("\nПосле удаления 40:")

    tree.printTree()

    // Проверяем, что остальные ключи сохранились.
    for (value in values) {

        if (value != 30 && value != 40) {
            check(tree.search(value))
        }
    }

    // Удаляем оставшиеся элементы.
    for (value in values) {
        tree.delete(value)
    }

    // Проверяем, что элементов больше нет.
    for (value in values) {
        check(!tree.search(value))
    }

    println("\nПосле удаления всех элементов:")

    tree.printTree()

    println("Тест 2–3-дерева пройден")
}

// Тестирование 2–3–4-дерева.
fun testTwoThreeFourTree() {

    println("\n===== 2–3–4-дерево =====")

    // Создаём дерево целых чисел.
    val tree = TwoThreeFourTree<Int>()

    // Элементы для добавления.
    val values = listOf(
        10, 20, 30, 40, 50,
        60, 70, 80, 90, 100
    )

    // Проверяем пустое дерево.
    check(!tree.search(10))
    check(!tree.delete(10))

    // Добавляем элементы.
    for (value in values) {
        tree.insert(value)
    }

    println("После добавления:")

    tree.printTree()

    // Проверяем наличие всех ключей.
    for (value in values) {
        check(tree.search(value))
    }

    // Проверяем отсутствующий элемент.
    check(!tree.search(999))

    // Проверяем добавление дубликата.
    tree.insert(50)

    // Удаляем элемент.
    check(tree.delete(50))

    // Проверяем, что дубликата не осталось.
    check(!tree.search(50))

    println("\nПосле удаления 50:")

    tree.printTree()

    // Удаляем ещё один ключ.
    check(tree.delete(20))

    check(!tree.search(20))

    println("\nПосле удаления 20:")

    tree.printTree()

    // Проверяем сохранность остальных элементов.
    for (value in values) {

        if (value != 50 && value != 20) {
            check(tree.search(value))
        }
    }

    // Удаляем все оставшиеся элементы.
    for (value in values) {
        tree.delete(value)
    }

    // Проверяем отсутствие всех элементов.
    for (value in values) {
        check(!tree.search(value))
    }

    println("\nПосле удаления всех элементов:")

    tree.printTree()

    println("Тест 2–3–4-дерева пройден")
}

// Проверка работы дженериков.
fun testGenerics() {

    // 2–3-дерево со строками.
    val stringTree = TwoThreeTree<String>()

    stringTree.insert("Banana")
    stringTree.insert("Apple")
    stringTree.insert("Orange")

    check(stringTree.search("Apple"))

    check(stringTree.delete("Banana"))

    check(!stringTree.search("Banana"))

    // 2–3–4-дерево с дробными числами.
    val doubleTree = TwoThreeFourTree<Double>()

    doubleTree.insert(1.5)
    doubleTree.insert(2.7)
    doubleTree.insert(3.9)

    check(doubleTree.search(2.7))

    check(doubleTree.delete(2.7))

    check(!doubleTree.search(2.7))

    println("\nТест дженериков пройден")
}


fun main() {

    testTwoThreeTree()

    testTwoThreeFourTree()

    testGenerics()

    println("\nВсе тесты успешно пройдены!")
}
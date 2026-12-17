import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlin.math.abs

class AVLTreeTest {

    // Для каждого теста JUnit создаёт новый экземпляр класса,
    // поэтому каждый тест начинается с пустого дерева.
    private val tree = AVLTree()

    @Test
    fun testEmptyTree() {

        // У пустого дерева нет корня,
        // а поиск любого элемента возвращает false.
        assertNull(tree.root)
        assertFalse(tree.search(10))
    }

    @Test
    fun testInsertOneElement() {

        // Первый добавленный элемент становится корнем.
        tree.insert(10)

        assertEquals(10, tree.root?.value)
        assertEquals(1, tree.root?.height)

        assertNull(tree.root?.left)
        assertNull(tree.root?.right)
    }

    @Test
    fun testInsertSeveralElements() {

        // Проверяем основное свойство бинарного дерева поиска.
        // Меньшие элементы должны находиться слева,
        // а большие — справа.
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)
    }

    @Test
    fun testInsertDuplicate() {

        // Повторная вставка одинакового значения
        // не должна создавать дополнительный узел.
        tree.insert(10)
        tree.insert(10)
        tree.insert(10)

        assertEquals(10, tree.root?.value)
        assertEquals(1, tree.root?.height)

        assertNull(tree.root?.left)
        assertNull(tree.root?.right)
    }

    @Test
    fun testSearchExistingElement() {
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)
        tree.insert(5)
        tree.insert(15)

        // Проверяем поиск корня, внутреннего узла и листьев.
        assertTrue(tree.search(20))
        assertTrue(tree.search(10))
        assertTrue(tree.search(5))
        assertTrue(tree.search(15))
        assertTrue(tree.search(30))
    }

    @Test
    fun testSearchMissingElement() {
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)

        // Проверяем отсутствующие значения
        // в разных диапазонах ключей.
        assertFalse(tree.search(100))
        assertFalse(tree.search(15))
        assertFalse(tree.search(-10))
    }

    @Test
    fun testRightRotationLL() {

        // Случай LL (Left-Left).
        // Элементы последовательно добавляются влево.
        // Для восстановления баланса нужен малый правый поворот.
        tree.insert(30)
        tree.insert(20)
        tree.insert(10)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)

        // После поворота высота корня должна стать равной 2.
        assertEquals(2, tree.root?.height)
    }

    @Test
    fun testLeftRotationRR() {

        // Случай RR (Right-Right).
        // Элементы последовательно добавляются вправо.
        // Для восстановления баланса нужен малый левый поворот.
        tree.insert(10)
        tree.insert(20)
        tree.insert(30)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)

        assertEquals(2, tree.root?.height)
    }

    @Test
    fun testLeftRightRotationLR() {

        // Случай LR (Left-Right).
        // Сначала выполняется левый поворот узла 10,
        // затем правый поворот узла 30.
        tree.insert(30)
        tree.insert(10)
        tree.insert(20)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)

        assertEquals(2, tree.root?.height)
    }

    @Test
    fun testRightLeftRotationRL() {

        // Случай RL (Right-Left).
        // Сначала выполняется правый поворот узла 30,
        // затем левый поворот узла 10.
        tree.insert(10)
        tree.insert(30)
        tree.insert(20)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)

        assertEquals(2, tree.root?.height)
    }

    @Test
    fun testDeleteFromEmptyTree() {

        // Удаление из пустого дерева
        // не должно приводить к ошибке.
        tree.delete(10)

        assertNull(tree.root)
    }

    @Test
    fun testDeleteLeaf() {

        // Удаляем лист, у которого нет потомков.
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)

        tree.delete(10)

        assertFalse(tree.search(10))
        assertNull(tree.root?.left)

        assertEquals(20, tree.root?.value)
        assertEquals(30, tree.root?.right?.value)
    }

    @Test
    fun testDeleteNodeWithLeftChild() {

        // У узла 10 есть только левый потомок 5.
        // После удаления узел 5 должен занять его место.
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)
        tree.insert(5)

        tree.delete(10)

        assertFalse(tree.search(10))

        assertEquals(20, tree.root?.value)
        assertEquals(5, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)
    }

    @Test
    fun testDeleteNodeWithRightChild() {

        // У узла 10 есть только правый потомок 15.
        // После удаления он должен занять место узла 10.
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)
        tree.insert(15)

        tree.delete(10)

        assertFalse(tree.search(10))

        assertEquals(20, tree.root?.value)
        assertEquals(15, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)
    }

    @Test
    fun testDeleteNodeWithTwoChildren() {

        // У удаляемого узла 20 есть два потомка.
        // Его значение заменяется минимальным значением
        // правого поддерева, то есть числом 25.
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)
        tree.insert(25)
        tree.insert(40)

        tree.delete(20)

        assertFalse(tree.search(20))

        assertEquals(25, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)
        assertEquals(40, tree.root?.right?.right?.value)

        // Исходный узел 25 должен быть удалён,
        // чтобы в дереве не осталось дубликатов.
        assertNull(tree.root?.right?.left)
    }

    @Test
    fun testDeleteRoot() {

        // После удаления единственного элемента
        // дерево должно стать пустым.
        tree.insert(10)

        tree.delete(10)

        assertNull(tree.root)
        assertFalse(tree.search(10))
    }

    @Test
    fun testDeleteMissingElement() {
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)

        // Удаление отсутствующего элемента
        // не должно изменять структуру дерева.
        tree.delete(100)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)
        assertEquals(2, tree.root?.height)
    }

    @Test
    fun testBalanceAfterDeletion() {

        // После удаления узла 40 правое поддерево
        // станет пустым, а баланс корня будет равен 2.
        // Для восстановления баланса нужен правый поворот.
        tree.insert(30)
        tree.insert(20)
        tree.insert(40)
        tree.insert(10)

        tree.delete(40)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)

        assertEquals(2, tree.root?.height)
    }

    @Test
    fun testHeight() {

        // Проверяем правильность вычисления высоты
        // для листьев, внутренних узлов и корня.
        tree.insert(50)
        tree.insert(30)
        tree.insert(70)
        tree.insert(20)
        tree.insert(40)

        assertEquals(3, tree.root?.height)

        assertEquals(2, tree.root?.left?.height)
        assertEquals(1, tree.root?.right?.height)

        assertEquals(1, tree.root?.left?.left?.height)
        assertEquals(1, tree.root?.left?.right?.height)
    }

    @Test
    fun testNegativeNumbers() {

        // Проверяем, что сравнение работает
        // для отрицательных и положительных чисел.
        tree.insert(0)
        tree.insert(-10)
        tree.insert(10)

        assertEquals(0, tree.root?.value)
        assertEquals(-10, tree.root?.left?.value)
        assertEquals(10, tree.root?.right?.value)

        assertTrue(tree.search(-10))
    }

    @Test
    fun testInsertSortedElements() {

        // При последовательной вставке обычное бинарное
        // дерево поиска выродилось бы в цепочку.
        // АВЛ-дерево должно сохранять баланс.
        for (i in 1..100) {
            tree.insert(i)
        }

        // Проверяем, что при поворотах элементы не потерялись.
        for (i in 1..100) {
            assertTrue(tree.search(i))
        }

        checkBalance(tree.root)
    }

    @Test
    fun testBalanceAfterMultipleDeletions() {
        for (i in 1..100) {
            tree.insert(i)
        }

        // Удаляем все чётные числа и после каждого
        // удаления проверяем баланс всего дерева.
        for (i in 2..100 step 2) {
            tree.delete(i)
            checkBalance(tree.root)
        }

        // В дереве должны остаться только нечётные числа.
        for (i in 1..100) {
            assertEquals(i % 2 != 0, tree.search(i))
        }
    }

    @Test
    fun testDeleteAllElements() {
        for (i in 1..100) {
            tree.insert(i)
        }

        // Последовательно удаляем все элементы.
        for (i in 1..100) {
            tree.delete(i)

            assertFalse(tree.search(i))
            checkBalance(tree.root)
        }

        assertNull(tree.root)
    }

    // Рекурсивно проверяем баланс каждого узла.
    // Высоты вычисляем самостоятельно, чтобы обнаружить
    // ошибки в методе updateHeight основного класса.
    private fun checkBalance(node: Node?): Int {
        if (node == null) {
            return 0
        }

        val leftHeight = checkBalance(node.left)
        val rightHeight = checkBalance(node.right)

        val balance = leftHeight - rightHeight

        // Модуль коэффициента баланса не должен превышать 1.
        assertTrue(
            abs(balance) <= 1,
            "Нарушен баланс узла ${node.value}. Баланс равен $balance"
        )

        val expectedHeight = maxOf(leftHeight, rightHeight) + 1

        // Сравниваем сохранённую высоту узла
        // с фактической высотой его поддерева.
        assertEquals(
            expectedHeight,
            node.height,
            "Неверная высота узла ${node.value}"
        )

        return expectedHeight
    }
}
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class RedBlackTreeTest {

    private val tree = RedBlackTree<Int>()

    @Test
    fun testEmptyTree() {
        assertNull(tree.root)
        assertTrue(tree.isEmpty())
        assertEquals(0, tree.size)
    }

    @Test
    fun testInsertOneElement() {

        // Первый элемент становится чёрным корнем.
        tree.insert(10)

        assertEquals(10, tree.root?.value)
        assertFalse(tree.root!!.red)
        assertNull(tree.root?.parent)
        assertEquals(1, tree.size)
    }

    @Test
    fun testInsertDuplicate() {
        // Одинаковые элементы не должны добавляться повторно.
        tree.insert(10)
        tree.insert(10)
        tree.insert(10)

        assertEquals(1, tree.size)
    }

    @Test
    fun testSearch() {
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)

        assertTrue(tree.search(10))
        assertTrue(tree.search(20))
        assertTrue(tree.search(30))

        assertFalse(tree.search(100))
    }

    @Test
    fun testRightRotationLL() {
        // Малый правый поворот.
        tree.insert(30)
        tree.insert(20)
        tree.insert(10)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)

        checkTreeProperties()
    }

    @Test
    fun testLeftRotationRR() {
        // Малый левый поворот.
        tree.insert(10)
        tree.insert(20)
        tree.insert(30)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)

        checkTreeProperties()
    }

    @Test
    fun testLeftRightRotationLR() {
        // Большой правый поворот.
        tree.insert(30)
        tree.insert(10)
        tree.insert(20)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)

        checkTreeProperties()
    }

    @Test
    fun testRightLeftRotationRL() {
        // Большой левый поворот.
        tree.insert(10)
        tree.insert(30)
        tree.insert(20)

        assertEquals(20, tree.root?.value)
        assertEquals(10, tree.root?.left?.value)
        assertEquals(30, tree.root?.right?.value)

        checkTreeProperties()
    }

    @Test
    fun testRedRightChild() {
        // В классическом красно-чёрном дереве
        // правый потомок может быть красным.
        tree.insert(10)
        tree.insert(20)

        assertEquals(10, tree.root?.value)
        assertEquals(20, tree.root?.right?.value)

        assertTrue(tree.root!!.right!!.red)
    }

    @Test
    fun testChangeColors() {
        // После вставки 5 родитель и дядя красные.
        // Они должны стать чёрными.
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)
        tree.insert(5)

        assertFalse(tree.root!!.red)
        assertFalse(tree.root!!.left!!.red)
        assertFalse(tree.root!!.right!!.red)

        assertTrue(tree.root!!.left!!.left!!.red)

        checkTreeProperties()
    }

    @Test
    fun testDeleteFromEmptyTree() {
        tree.delete(10)

        assertNull(tree.root)
        assertEquals(0, tree.size)
    }

    @Test
    fun testDeleteRedLeaf() {
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)

        tree.delete(10)

        assertFalse(tree.search(10))
        assertEquals(listOf(20, 30), tree.inOrder())

        checkTreeProperties()
    }

    @Test
    fun testDeleteBlackLeaf() {
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)
        tree.insert(5)

        // После перекрашивания узел 30 является чёрным.
        assertFalse(tree.root!!.right!!.red)

        tree.delete(30)

        assertFalse(tree.search(30))
        assertEquals(listOf(5, 10, 20), tree.inOrder())

        checkTreeProperties()
    }

    @Test
    fun testDeleteNodeWithOneChild() {
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)
        tree.insert(5)

        tree.delete(10)

        assertFalse(tree.search(10))
        assertEquals(5, tree.root?.left?.value)
        assertFalse(tree.root!!.left!!.red)

        checkTreeProperties()
    }

    @Test
    fun testDeleteNodeWithTwoChildren() {
        tree.insert(20)
        tree.insert(10)
        tree.insert(30)
        tree.insert(5)
        tree.insert(15)

        tree.delete(20)

        assertFalse(tree.search(20))
        assertEquals(4, tree.size)

        assertEquals(
            listOf(5, 10, 15, 30),
            tree.inOrder()
        )

        checkTreeProperties()
    }

    @Test
    fun testDeleteRoot() {
        tree.insert(10)
        tree.delete(10)

        assertNull(tree.root)
        assertTrue(tree.isEmpty())
        assertEquals(0, tree.size)
    }

    @Test
    fun testDeleteMissingElement() {
        tree.insert(10)
        tree.insert(20)
        tree.insert(30)

        tree.delete(100)

        assertEquals(3, tree.size)
        assertEquals(listOf(10, 20, 30), tree.inOrder())

        checkTreeProperties()
    }

    @Test
    fun testStringElements() {
        // Проверяем работу дженериков со строками.
        val stringTree = RedBlackTree<String>()

        stringTree.insert("Кот")
        stringTree.insert("Собака")
        stringTree.insert("Лиса")

        assertTrue(stringTree.search("Кот"))
        assertTrue(stringTree.search("Лиса"))

        assertEquals(
            listOf("Кот", "Лиса", "Собака"),
            stringTree.inOrder()
        )

        stringTree.delete("Кот")

        assertFalse(stringTree.search("Кот"))
    }

    @Test
    fun testDoubleElements() {
        // Проверяем работу с вещественными числами.
        val doubleTree = RedBlackTree<Double>()

        doubleTree.insert(3.5)
        doubleTree.insert(1.2)
        doubleTree.insert(2.8)

        assertEquals(
            listOf(1.2, 2.8, 3.5),
            doubleTree.inOrder()
        )
    }

    @Test
    fun testInsertSortedElements() {
        // Проверяем балансировку после каждой вставки.
        for (i in 1..100) {
            tree.insert(i)
            checkTreeProperties()
        }

        assertEquals(100, tree.size)
        assertEquals((1..100).toList(), tree.inOrder())
    }

    @Test
    fun testMultipleDeletions() {
        for (i in 1..100) {
            tree.insert(i)
        }

        // Удаляем все чётные числа.
        // После каждого удаления проверяем баланс.
        for (i in 2..100 step 2) {
            tree.delete(i)
            checkTreeProperties()
        }

        assertEquals(50, tree.size)

        assertEquals(
            (1..100 step 2).toList(),
            tree.inOrder()
        )
    }

    @Test
    fun testDeleteAllElements() {
        for (i in 1..100) {
            tree.insert(i)
        }

        for (i in 1..100) {
            tree.delete(i)

            assertFalse(tree.search(i))
            checkTreeProperties()
        }

        assertNull(tree.root)
        assertEquals(0, tree.size)
    }

    // Проверяем основные свойства красно-чёрного дерева.
    private fun checkTreeProperties() {
        val root = tree.root ?: return

        // Корень должен быть чёрным.
        assertFalse(root.red)

        // У корня не должно быть родителя.
        assertNull(root.parent)

        checkNode(root)
    }

    // Рекурсивно проверяем цветовые свойства узлов
    // и вычисляем чёрную высоту поддерева.
    private fun checkNode(node: Node<Int>?): Int {

        // Отсутствующие узлы считаются чёрными.
        if (node == null) {
            return 1
        }

        // Проверяем правильность родительских ссылок
        // после поворотов и удаления элементов.
        if (node.left != null) {
            assertSame(node, node.left!!.parent)
        }

        if (node.right != null) {
            assertSame(node, node.right!!.parent)
        }

        // У красного узла не должно быть красных потомков.
        if (node.red) {
            assertFalse(
                node.left?.red == true,
                "Красный левый потомок у узла ${node.value}"
            )

            assertFalse(
                node.right?.red == true,
                "Красный правый потомок у узла ${node.value}"
            )
        }

        val leftHeight = checkNode(node.left)
        val rightHeight = checkNode(node.right)

        // Все пути должны содержать одинаковое
        // количество чёрных узлов.
        assertEquals(
            leftHeight,
            rightHeight,
            "Нарушена чёрная высота у узла ${node.value}"
        )

        // Красный узел не увеличивает чёрную высоту.
        // Чёрный узел увеличивает её на единицу.
        return if (node.red) {
            leftHeight
        } else {
            leftHeight + 1
        }
    }
}
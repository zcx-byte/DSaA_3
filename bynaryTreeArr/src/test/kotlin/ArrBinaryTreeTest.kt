
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ArrBinaryTreeTest {

    // Проверяем добавление элементов и размер дерева
    @Test
    fun testAdd() {
        val tree = ArrBinaryTree<Int>()

        tree.add(10)
        tree.add(20)
        tree.add(30)

        assertEquals(3, tree.size)
        assertEquals(10, tree.get(0))
        assertEquals(20, tree.get(1))
        assertEquals(30, tree.get(2))
    }

    // Проверяем удаление существующего элемента
    @Test
    fun testRemoveExistingElement() {
        val tree = ArrBinaryTree<Int>()

        tree.add(10)
        tree.add(20)
        tree.add(30)

        assertTrue(tree.remove(20))

        assertEquals(2, tree.size)
        assertEquals(10, tree.get(0))
        assertEquals(30, tree.get(1))
    }

    // Проверяем удаление отсутствующего элемента
    @Test
    fun testRemoveNonExistingElement() {
        val tree = ArrBinaryTree<Int>()

        tree.add(10)
        tree.add(20)

        assertFalse(tree.remove(30))

        assertEquals(2, tree.size)
    }

    // Проверяем удаление последнего элемента
    @Test
    fun testRemoveLastElement() {
        val tree = ArrBinaryTree<Int>()

        tree.add(10)
        tree.add(20)
        tree.add(30)

        assertTrue(tree.remove(30))

        assertEquals(2, tree.size)
        assertNull(tree.get(2))
    }

    // Проверяем удаление элемента из дерева с одним элементом
    @Test
    fun testRemoveSingleElement() {
        val tree = ArrBinaryTree<Int>()

        tree.add(10)

        assertTrue(tree.remove(10))

        assertEquals(0, tree.size)
        assertNull(tree.get(0))
    }

    // Проверяем получение элемента по индексу
    @Test
    fun testGet() {
        val tree = ArrBinaryTree<Int>()

        tree.add(5)
        tree.add(15)
        tree.add(25)

        assertEquals(5, tree.get(0))
        assertEquals(15, tree.get(1))
        assertEquals(25, tree.get(2))
    }

    // Проверяем получение элемента по недопустимому индексу
    @Test
    fun testGetInvalidIndex() {
        val tree = ArrBinaryTree<Int>()

        tree.add(10)
        tree.add(20)

        assertNull(tree.get(-1))
        assertNull(tree.get(2))
        assertNull(tree.get(100))
    }

    // Проверяем турнирную сортировку
    @Test
    fun testTourSort() {
        val tree = ArrBinaryTree<Int>()

        tree.add(7)
        tree.add(3)
        tree.add(9)
        tree.add(1)
        tree.add(5)

        assertEquals(
            listOf(1, 3, 5, 7, 9),
            tree.tourSort()
        )
    }

    // Проверяем пирамидальную сортировку
    @Test
    fun testHeapSort() {
        val tree = ArrBinaryTree<Int>()

        tree.add(7)
        tree.add(3)
        tree.add(9)
        tree.add(1)
        tree.add(5)

        assertEquals(
            listOf(1, 3, 5, 7, 9),
            tree.heapSort()
        )
    }

    // Проверяем сортировку пустого дерева
    @Test
    fun testSortEmptyTree() {
        val tree = ArrBinaryTree<Int>()

        assertEquals(emptyList(), tree.tourSort())
        assertEquals(emptyList(), tree.heapSort())
    }

    // Проверяем сортировку дерева с одним элементом
    @Test
    fun testSortSingleElement() {
        val tree = ArrBinaryTree<Int>()

        tree.add(42)

        assertEquals(listOf(42), tree.tourSort())
        assertEquals(listOf(42), tree.heapSort())
    }

    // Проверяем сортировку уже отсортированных элементов
    @Test
    fun testSortAlreadySorted() {
        val tree = ArrBinaryTree<Int>()

        tree.add(1)
        tree.add(2)
        tree.add(3)
        tree.add(4)
        tree.add(5)

        val expected = listOf(1, 2, 3, 4, 5)

        assertEquals(expected, tree.tourSort())
        assertEquals(expected, tree.heapSort())
    }

    // Проверяем сортировку элементов в обратном порядке
    @Test
    fun testSortReverseOrder() {
        val tree = ArrBinaryTree<Int>()

        tree.add(5)
        tree.add(4)
        tree.add(3)
        tree.add(2)
        tree.add(1)

        val expected = listOf(1, 2, 3, 4, 5)

        assertEquals(expected, tree.tourSort())
        assertEquals(expected, tree.heapSort())
    }

    // Проверяем сортировку с повторяющимися элементами
    @Test
    fun testSortWithDuplicates() {
        val tree = ArrBinaryTree<Int>()

        tree.add(4)
        tree.add(2)
        tree.add(4)
        tree.add(1)
        tree.add(2)

        val expected = listOf(1, 2, 2, 4, 4)

        assertEquals(expected, tree.tourSort())
        assertEquals(expected, tree.heapSort())
    }

    // Проверяем, что сортировки не изменяют исходное дерево
    @Test
    fun testSortDoesNotChangeOriginalTree() {
        val tree = ArrBinaryTree<Int>()

        tree.add(5)
        tree.add(2)
        tree.add(8)
        tree.add(1)

        val original = listOf(5, 2, 8, 1)

        tree.tourSort()
        assertEquals(original, (0 until tree.size).map { tree.get(it) })

        tree.heapSort()
        assertEquals(original, (0 until tree.size).map { tree.get(it) })
    }

    // Проверяем работу сортировок с отрицательными числами
    @Test
    fun testSortNegativeNumbers() {
        val tree = ArrBinaryTree<Int>()

        tree.add(-5)
        tree.add(3)
        tree.add(-10)
        tree.add(0)
        tree.add(7)

        val expected = listOf(-10, -5, 0, 3, 7)

        assertEquals(expected, tree.tourSort())
        assertEquals(expected, tree.heapSort())
    }
}

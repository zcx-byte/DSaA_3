
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ArrBinaryTreeTest {

    // Проверяем добавление элементов.
    @Test
    fun testAdd() {
        val tree = ArrBinaryTree<Int>()

        tree.add(10)
        tree.add(20)
        tree.add(30)

        assertEquals(3, tree.size)
        assertEquals(10, tree.get(0))
        assertEquals(20, tree.get(1))
    }

    // Проверяем удаление элемента.
    @Test
    fun testRemove() {
        val tree = ArrBinaryTree<Int>()

        tree.add(10)
        tree.add(20)
        tree.add(30)

        assertTrue(tree.remove(20))
        assertFalse(tree.remove(50))

        assertEquals(2, tree.size)
        assertEquals(30, tree.get(1))
    }

    // Проверяем удаление последнего элемента.
    @Test
    fun testRemoveLast() {
        val tree = ArrBinaryTree<Int>()

        tree.add(10)
        tree.add(20)

        assertTrue(tree.remove(20))

        assertEquals(1, tree.size)
        assertNull(tree.get(1))
    }

    // Проверяем получение элемента по индексу.
    @Test
    fun testGet() {
        val tree = ArrBinaryTree<Int>()

        tree.add(5)
        tree.add(15)
        tree.add(25)

        assertEquals(5, tree.get(0))
        assertEquals(15, tree.get(1))
        assertNull(tree.get(5))
    }

    // Проверяем турнирную сортировку.
    @Test
    fun testTournamentSort() {
        val tree = ArrBinaryTree<Int>()

        tree.add(7)
        tree.add(3)
        tree.add(9)
        tree.add(1)
        tree.add(5)

        assertEquals(
            listOf(1, 3, 5, 7, 9),
            tree.tournamentSort()
        )
    }

    // Проверяем пирамидальную сортировку.
    @Test
    fun testHeapSort() {
        val tree = ArrBinaryTree<Int>()

        tree.add(7)
        tree.add(3)
        tree.add(9)
        tree.add(1)
        tree.add(5)

        tree.heapSort()

        assertEquals(1, tree.get(0))
        assertEquals(3, tree.get(1))
        assertEquals(5, tree.get(2))
        assertEquals(7, tree.get(3))
        assertEquals(9, tree.get(4))
    }

    // Проверяем сортировку пустого дерева.
    @Test
    fun testSortEmptyTree() {
        val tree = ArrBinaryTree<Int>()

        assertEquals(emptyList(), tree.tournamentSort())

        tree.heapSort()
        assertEquals(0, tree.size)
    }

    // Проверяем сортировку с повторяющимися числами.
    @Test
    fun testSortDuplicates() {
        val tree = ArrBinaryTree<Int>()

        tree.add(4)
        tree.add(2)
        tree.add(4)
        tree.add(1)
        tree.add(2)

        assertEquals(
            listOf(1, 2, 2, 4, 4),
            tree.tournamentSort()
        )

        tree.heapSort()

        assertEquals(listOf(1, 2, 2, 4, 4),
            (0 until tree.size).map { tree.get(it) }
        )
    }

    // Проверяем сортировку отрицательных чисел.
    @Test
    fun testSortNegativeNumbers() {
        val tree = ArrBinaryTree<Int>()

        tree.add(-5)
        tree.add(3)
        tree.add(-10)
        tree.add(0)
        tree.add(7)

        assertEquals(
            listOf(-10, -5, 0, 3, 7),
            tree.tournamentSort()
        )

        tree.heapSort()

        assertEquals(listOf(-10, -5, 0, 3, 7),
            (0 until tree.size).map { tree.get(it) }
        )
    }
}

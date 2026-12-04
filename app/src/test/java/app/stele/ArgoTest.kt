package app.stele

import app.stele.domain.Argo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArgoTest {
    @Test fun growsWithCleanings() {
        assertEquals(0, Argo.stage(0))
        assertEquals(0, Argo.stage(59))
        assertEquals(1, Argo.stage(60))
        assertEquals(2, Argo.stage(250))
        assertEquals(3, Argo.stage(5000))
    }

    @Test fun digsUpAtMilestones() {
        assertEquals(listOf("bone"), Argo.dugUp(9, 10).map { it.id })
        assertEquals(emptyList<String>(), Argo.dugUp(10, 11).map { it.id })
        assertEquals(listOf("bandana", "brush"), Argo.dugUp(20, 50).map { it.id })
        assertEquals("trowel", Argo.next(45)?.id)
        assertNull(Argo.next(700))
        assertEquals(12, Argo.found(700).size)
    }
}

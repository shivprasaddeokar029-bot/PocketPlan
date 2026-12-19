
package com.shivprasad.pocketplan

import com.shivprasad.pocketplan.data.toPaise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {

    @Test
    fun converts() {

        assertEquals(12000L, toPaise("120"))

        assertEquals(12050L, toPaise("120.50"))
    }

    @Test
    fun rejectsBadInput() {

        assertNull(toPaise(""))

        assertNull(toPaise("-5"))

        assertNull(toPaise("1.005"))

        assertNull(toPaise("abc"))
    }
}

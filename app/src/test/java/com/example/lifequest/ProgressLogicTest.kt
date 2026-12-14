package com.example.lifequest
import org.junit.Assert.assertEquals
import org.junit.Test
class ProgressLogicTest {
 @Test fun levels(){assertEquals(1,ProgressLogic.level(0));assertEquals(2,ProgressLogic.level(100));assertEquals(3,ProgressLogic.level(230))}
 @Test fun streaks(){assertEquals(0,ProgressLogic.streak(emptySet()));assertEquals(2,ProgressLogic.streak(setOf(ProgressLogic.date(),ProgressLogic.date(-1))));assertEquals(1,ProgressLogic.streak(setOf(ProgressLogic.date(-1))));assertEquals(0,ProgressLogic.streak(setOf(ProgressLogic.date(-2))))}
}

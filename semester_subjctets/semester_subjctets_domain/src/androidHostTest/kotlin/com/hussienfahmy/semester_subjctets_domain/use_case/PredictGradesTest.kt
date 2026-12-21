package com.hussienfahmy.semester_subjctets_domain.use_case

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SmallTest
import com.google.common.truth.Truth.assertThat
import com.hussienfahmy.core.data.local.GradeDao
import com.hussienfahmy.core.data.local.model.GradeName
import com.hussienfahmy.core.domain.gpa_settings.model.GPA
import com.hussienfahmy.core.domain.gpa_settings.use_case.GetGPASettings
import com.hussienfahmy.core.domain.grades.use_case.GetActiveGrades
import com.hussienfahmy.semester_subjctets_domain.model.Grade
import com.hussienfahmy.semester_subjctets_domain.model.Subject
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@SmallTest
class PredictGradesTest {

    private val activeGradesFlow = MutableStateFlow<List<com.hussienfahmy.core.data.local.entity.Grade>>(emptyList())

    private fun createPredictGrades(): PredictGrades {
        val gradeDao = mockk<GradeDao>()
        every { gradeDao.getActiveGrades() } returns activeGradesFlow

        val getGPASettings = mockk<GetGPASettings>()
        coEvery { getGPASettings() } returns GPA(GPA.System.FOUR)

        return PredictGrades(
            getActiveGrades = GetActiveGrades(gradeDao),
            appScope = CoroutineScope(UnconfinedTestDispatcher()),
            defaultDispatcher = UnconfinedTestDispatcher(),
            calculate = mockk<Calculate>(relaxed = true),
            setGrade = mockk<SetGrade>(relaxed = true),
            getGPASettings = getGPASettings,
        )
    }

    @Test
    fun `prediction with no active grades returns Failed instead of crashing`() = runTest {
        val predictGrades = createPredictGrades()
        val subjects = listOf(
            Subject(
                id = 1L,
                name = "Math",
                creditHours = 3.0,
                totalMarks = 100.0,
                fixedGrade = false,
                assignedGrade = null,
                maxGradeCanBeAssigned = Grade(GradeName.APlus, 4.0, 90.0),
            )
        )

        val result = predictGrades(subjects, "3.5", false)

        assertThat(result).isInstanceOf(PredictGrades.Result.Failed::class.java)
    }
}

package com.ironclad.brute.feature.home.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.ironclad.brute.components.BruteListItemDivider
import com.ironclad.brute.core.analytics.AnalyticsConstants
import com.ironclad.brute.core.designsystem.components.BruteListItem
import com.ironclad.brute.core.designsystem.theme.onSurface
import com.ironclad.brute.core.model.Student

@Composable
fun AllStudentSection(
    modifier: Modifier = Modifier,
    allStudents: List<Student>,
    onStudentClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = modifier
            .background(color = onSurface)
            .semantics { testTagsAsResourceId = true }
            .testTag("home_student_list"),

        contentPadding = WindowInsets.navigationBars.asPaddingValues()
    ) {
        itemsIndexed(allStudents) { index, student ->
            BruteListItem(
                modifier = Modifier.testTag("home_student_${student.id}"),
                name = student.studentName.toString().uppercase(),
                roll = student.roll.toString(),
                onClick = {onStudentClick(student.id)}
            )
            if (index < allStudents.lastIndex) {
                BruteListItemDivider()
            }
        }
    }
}

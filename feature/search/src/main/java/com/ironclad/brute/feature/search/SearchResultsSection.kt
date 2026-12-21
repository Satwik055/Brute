package com.ironclad.brute.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.ironclad.brute.designsystem.components.BruteListItemDivider
import com.ironclad.brute.designsystem.components.BruteListItem
import com.ironclad.brute.designsystem.theme.onSurface
import com.ironclad.brute.core.model.Student

@Composable
fun SearchResultsSection(
    modifier: Modifier = Modifier,
    searchResult: List<Student>,
    onStudentClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = modifier
            .background(color = onSurface)
            .testTag("search_student_list"),
        contentPadding = WindowInsets.safeDrawing
            .only(WindowInsetsSides.Bottom)
            .asPaddingValues()
    ) {
        itemsIndexed(searchResult) { index, student ->
            BruteListItem(
                modifier = Modifier.testTag("search_student_${student.id}"),
                name = student.studentName?.uppercase() ?: "",
                roll = student.roll.toString(),
                onClick = { onStudentClick(student.id) }
            )
            if (index < searchResult.lastIndex) {
                BruteListItemDivider()
            }
        }
    }
}

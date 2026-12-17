package com.ironclad.brute.features.search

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
import androidx.navigation.NavController
import com.ironclad.brute.components.BruteListItemDivider
import com.ironclad.brute.core.analytics.AnalyticsConstants
import com.ironclad.brute.core.designsystem.components.BruteListItem
import com.ironclad.brute.core.designsystem.theme.onSurface
import com.ironclad.brute.core.main.ScreenDetail
import com.ironclad.brute.data.students.domain.model.Student

@Composable
fun SearchResultsSection(
    modifier: Modifier = Modifier,
    searchResult: List<Student>,
    navController: NavController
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
                onClick = {
                    navController.navigate(
                        ScreenDetail(id = student.id, source = AnalyticsConstants.SOURCE_SEARCH)
                    )
                }
            )
            if (index < searchResult.lastIndex) {
                BruteListItemDivider()
            }
        }
    }
}

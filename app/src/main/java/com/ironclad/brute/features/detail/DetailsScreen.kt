package com.ironclad.brute.features.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ironclad.brute.core.analytics.AnalyticsConstants
import com.ironclad.brute.core.analytics.AnalyticsTracker
import com.ironclad.brute.core.analytics.FirebaseAnalyticsTracker
import com.ironclad.brute.core.designsystem.components.BruteButton
import com.ironclad.brute.core.designsystem.theme.Black
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.core.designsystem.theme.fontFamily
import com.ironclad.brute.data.students.domain.model.Student
import java.util.Locale

@Composable
fun DetailRoute(
    modifier: Modifier = Modifier,
    id: Int,
    source: String = AnalyticsConstants.SOURCE_UNKNOWN,
    viewModel: DetailScreenViewModel = viewModel(),
    analyticsTracker: AnalyticsTracker? = null
) {
    val state = viewModel.detailScreenState.value
    val context = LocalContext.current
    val tracker = analyticsTracker ?: remember(context) { FirebaseAnalyticsTracker(context) }
    val normalizedSource = AnalyticsConstants.normalizeProfileSource(source)
    var hasLoggedProfileOpen by rememberSaveable(id, normalizedSource) { mutableStateOf(false) }

    LaunchedEffect(id) {
        viewModel.getStudentById(id)
    }

    LaunchedEffect(id, state.student, state.isLoading, state.error) {
        if (hasLoggedProfileOpen || state.isLoading) return@LaunchedEffect
        if (state.error.isEmpty() && state.student != null) {
            hasLoggedProfileOpen = true
            tracker.logProfileOpened(normalizedSource)
        }
    }

    DetailScreen(
        modifier = modifier,
        state = state,
        onRetry = viewModel::retry
    )
}

@Composable
fun DetailScreen(
    modifier: Modifier = Modifier,
    state: DetailScreenState,
    onRetry: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Black)
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        BruteTheme {
            when {
                state.isLoading ->
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .testTag("detail_loading_indicator")
                    )

                state.error.isNotBlank() -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(
                            text = state.error,
                            color = Color.Red,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        BruteButton(
                            text = "RETRY",
                            onClick = onRetry,
                            modifier = Modifier
                                .height(50.dp)
                                .widthIn(max = 140.dp)
                                .testTag("detail_retry_button")
                        )
                    }
                }

                else -> {
                    if (state.student != null) {
                        Content(
                            student = state.student
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Content(student: Student) {
    val name = student.studentName?.uppercase()
    val roll = student.roll
    val email = student.email
    val phone = student.phone
    val address = student.address
    val gender = student.gender
    val fatherName = student.fatherName?.replaceFirstChar {
        it.titlecase(Locale.ROOT)
    }
    val mothersName = student.motherName?.replaceFirstChar {
        it.titlecase(Locale.ROOT)
    }
    val admissionDate = student.admissionDate
    val dob = student.dob
    val sakshamPassword = student.password
    val studentType = student.studentType
    val enrollmentNo = student.enrollmentNo
    val category = student.category

    Column(
        modifier = Modifier.testTag("detail_student_content")
    ) {
        Text(text = "$name", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(15.dp))
        HorizontalDivider(thickness = Dp.Hairline, color = Color.White)
        Spacer(modifier = Modifier.height(25.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "Roll: $roll", style = MaterialTheme.typography.bodySmall)
            Text(text = "Email: $email", style = MaterialTheme.typography.bodySmall)
            Text(text = "Phone: $phone", style = MaterialTheme.typography.bodySmall)
            Text(text = "Gender: $gender", style = MaterialTheme.typography.bodySmall)
            Text(text = "Address: $address", style = MaterialTheme.typography.bodySmall)
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Spacer(modifier = Modifier.height(50.dp))
            Text(text = "Father's name: $fatherName", style = MaterialTheme.typography.bodySmall)
            Text(text = "Mother's name: $mothersName", style = MaterialTheme.typography.bodySmall)
            Text(text = "Category: $category", style = MaterialTheme.typography.bodySmall)
            Text(text = "Date of birth: $dob", style = MaterialTheme.typography.bodySmall)
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Spacer(modifier = Modifier.height(50.dp))
            Text(
                text = "Saksham password: $sakshamPassword",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Student type: $studentType", style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Admission Date: $admissionDate",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Enrollment no: $enrollmentNo", style = MaterialTheme.typography.bodySmall)
        }
    }
}

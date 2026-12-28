package com.ilkinbayramov.psst.ui.auth

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.ilkinbayramov.psst.localization.LocalAppStrings
import com.ilkinbayramov.psst.utils.today
import kotlin.time.ExperimentalTime
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

private const val FIRST_YEAR = 1900

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialog(
        currentDate: LocalDate?,
        onDateSelected: (LocalDate) -> Unit,
        onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val datePickerState = rememberBirthDatePickerState(currentDate)

    // Not an AlertDialog: its padding leaves too little width and cuts off the weekend columns
    androidx.compose.material3.DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                        onClick = {
                            datePickerState.selectedDate()?.let(onDateSelected)
                            onDismiss()
                        }
                ) { Text(strings.save) }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    ) { DatePicker(state = datePickerState) }
}

/** Opens around the year most people need instead of today, and offers no future years. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun rememberBirthDatePickerState(currentDate: LocalDate?): DatePickerState {
    return rememberDatePickerState(
            initialSelectedDateMillis = currentDate?.toPickerMillis(),
            initialDisplayedMonthMillis = (currentDate ?: LocalDate(2000, 1, 1)).toPickerMillis(),
            yearRange = FIRST_YEAR..today().year
    )
}

/** The picker works in UTC; reading it in the local zone gives the day before in the Americas. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
private fun DatePickerState.selectedDate(): LocalDate? =
        selectedDateMillis?.let {
            Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).date
        }

@OptIn(ExperimentalTime::class)
private fun LocalDate.toPickerMillis(): Long = atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

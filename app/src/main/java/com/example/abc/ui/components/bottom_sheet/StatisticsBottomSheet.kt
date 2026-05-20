package com.example.abc.ui.components.bottom_sheet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.abc.R
import com.example.abc.data.model.Statistics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsBottomSheet(
    statistics: Statistics,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = stringResource(R.string.travel_statistics),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.attractions_format, statistics.totalItems),
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.top_characters),
                style = MaterialTheme.typography.titleMedium
            )
            if (statistics.topCharacters.isEmpty()) {
                Text(stringResource(R.string.no_data_available))
            } else {
                statistics.topCharacters.forEach { (char, count) ->
                    Text(stringResource(R.string.char_appears_format, char, count))
                }
            }
        }
    }
}
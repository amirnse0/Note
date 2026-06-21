package com.abbas.note.feature.note.presentation.widget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abbas.note.feature.note.R

enum class SortOption {
    DATE_CREATED_ASC,
    DATE_CREATED_DESC,
    DATE_MODIFIED_ASC,
    DATE_MODIFIED_DESC
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortBottomSheet(
    onDismissRequest: () -> Unit,
    onSortOptionSelected: (SortOption) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(id = R.string.sort_by),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            SortItem(
                text = stringResource(id = R.string.sort_date_created_asc),
                onClick = {
                    scope.launch {
                        delay(200)
                        sheetState.hide()
                        onSortOptionSelected(SortOption.DATE_CREATED_ASC)
                    }
                }
            )
            SortItem(
                text = stringResource(id = R.string.sort_date_created_desc),
                onClick = {
                    scope.launch {
                        delay(200)
                        sheetState.hide()
                        onSortOptionSelected(SortOption.DATE_CREATED_DESC)
                    }
                }
            )
            SortItem(
                text = stringResource(id = R.string.sort_date_modified_asc),
                onClick = {
                    scope.launch {
                        delay(200)
                        sheetState.hide()
                        onSortOptionSelected(SortOption.DATE_MODIFIED_ASC)
                    }
                }
            )
            SortItem(
                text = stringResource(id = R.string.sort_date_modified_desc),
                onClick = {
                    scope.launch {
                        delay(200)
                        sheetState.hide()
                        onSortOptionSelected(SortOption.DATE_MODIFIED_DESC)
                    }
                }
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SortItem(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        fontSize = 16.sp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    )
}

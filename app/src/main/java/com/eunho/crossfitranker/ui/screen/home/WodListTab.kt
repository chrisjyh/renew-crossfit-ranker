package com.eunho.crossfitranker.ui.screen.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eunho.crossfitranker.R
import com.eunho.crossfitranker.data.firebase.WodRecordTitle
import com.eunho.crossfitranker.ui.component.WodListItem
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop

/**
 * home > wod/free 탭 공용 와드 리스트
 * */
@OptIn(FlowPreview::class)
@Composable
fun WodListTab(
    showSearch: Boolean,
    wodList: List<WodRecordTitle>,
    onSearch: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenRecord: (String) -> Unit,
    onOpenInsert: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }

    if (showSearch) {
        // 검색어 입력 debounce 후 검색
        LaunchedEffect(Unit) {
            snapshotFlow { query }
                .drop(1)
                .debounce(300L)
                .collectLatest { onSearch(it) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (showSearch) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.home_tab01)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(wodList, key = { it.wodId }) { wod ->
                    WodListItem(
                        item = wod,
                        onClick = onOpenDetail,
                        onEnrollRecord = onOpenRecord
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = onOpenInsert,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_wod_write),
                contentDescription = stringResource(R.string.title_insert_wod_title)
            )
        }
    }
}

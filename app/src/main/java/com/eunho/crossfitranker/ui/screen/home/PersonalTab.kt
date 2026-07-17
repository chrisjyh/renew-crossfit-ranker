package com.eunho.crossfitranker.ui.screen.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eunho.crossfitranker.R
import com.eunho.crossfitranker.common.RoomDataResult
import com.eunho.crossfitranker.data.room.PersonalRecord
import com.eunho.crossfitranker.ui.component.PersonalListItem

/**
 * home > personal 탭
 * room 기반 개인 와드 리스트
 * */
@Composable
fun PersonalTab(
    result: RoomDataResult<List<PersonalRecord>>,
    onOpenInsert: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (result) {
            is RoomDataResult.Success -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(result.resultData) { record ->
                        PersonalListItem(item = record)
                    }
                }
            }
            else -> {}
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

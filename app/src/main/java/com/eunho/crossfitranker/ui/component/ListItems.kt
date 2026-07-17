package com.eunho.crossfitranker.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eunho.crossfitranker.R
import com.eunho.crossfitranker.data.firebase.WodRankingRecord
import com.eunho.crossfitranker.data.firebase.WodRecordTitle
import com.eunho.crossfitranker.data.room.PersonalRecord

/**
 * 와드 리스트 아이템
 * 본인 기록이 없으면 기록 등록 버튼, 있으면 등수/점수 표기
 * */
@Composable
fun WodListItem(
    item: WodRecordTitle,
    onClick: (String) -> Unit,
    onEnrollRecord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(item.wodId) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.wodTitle,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            if (item.myRecords.isEmpty()) {
                Button(onClick = { onEnrollRecord(item.wodId) }) {
                    Text(text = stringResource(R.string.btn_record))
                }
            } else {
                Text(
                    text = """
                        등수: ${item.myRecords[0].ranking}
                        점수: ${item.myRecords[0].record}
                    """.trimIndent(),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        HorizontalDivider()
    }
}

/**
 * 와드 상세 보기 랭킹 아이템
 * */
@Composable
fun RankingListItem(
    item: WodRankingRecord,
    modifier: Modifier = Modifier
) {
    val grade = when (item.ranking) {
        1 -> "1st"
        2 -> "2nd"
        3 -> "3rd"
        else -> "${item.ranking}th"
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = grade,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = item.userNickName,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        )
        Text(
            text = item.record,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

/**
 * personal 탭 개인 와드 아이템
 * */
@Composable
fun PersonalListItem(
    item: PersonalRecord,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
        HorizontalDivider()
    }
}

package com.eunho.crossfitranker.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eunho.crossfitranker.R
import com.eunho.crossfitranker.common.CURRENTBOX
import com.eunho.crossfitranker.common.EMPTY
import com.eunho.crossfitranker.common.FAIL
import com.eunho.crossfitranker.common.HOMEFREE
import com.eunho.crossfitranker.common.HOMEPERSINAL
import com.eunho.crossfitranker.common.WODCOLLECT
import com.eunho.crossfitranker.common.WodType
import com.eunho.crossfitranker.common.commonToast
import com.eunho.crossfitranker.common.getCurrentDateTimeAsString
import com.eunho.crossfitranker.data.firebase.WodInsertForm
import com.eunho.crossfitranker.data.room.Wod
import com.eunho.crossfitranker.ui.component.RankingListItem
import com.eunho.crossfitranker.view.viewmodel.HomeWodViewModel
import org.apache.commons.lang3.StringUtils

/**
 * home 리스트에서 열리는 다이얼로그 종류
 * */
sealed interface HomeDialog {
    data class Insert(val pageType: String) : HomeDialog
    data class Detail(val wodId: String) : HomeDialog
    data class Record(val wodId: String) : HomeDialog
}

/**
 * 와드 등록 바텀 시트
 * wod/free -> firebase, personal -> room
 * */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WodInsertSheet(
    pageType: String,
    onDismiss: () -> Unit,
    onSubmitFirebase: (WodInsertForm) -> Unit,
    onSubmitRoom: (Wod) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var wodType by rememberSaveable { mutableStateOf(WodType.AMRAP) }
    var timeCap by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var wod by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.title_insert_wod_title),
                style = MaterialTheme.typography.titleLarge
            )

            // 와드 타입 단일 선택
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WodType.entries.forEach { type ->
                    FilterChip(
                        selected = wodType == type,
                        onClick = { wodType = type },
                        label = { Text(type.name) }
                    )
                }
            }

            OutlinedTextField(
                value = timeCap,
                onValueChange = { timeCap = it },
                label = { Text(stringResource(R.string.insert_wod_timecap_hint)) },
                isError = showError && timeCap.isBlank(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.insert_wod_title_hint)) },
                isError = showError && title.isBlank(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = wod,
                onValueChange = { wod = it },
                label = { Text(stringResource(R.string.insert_wod_hint)) },
                isError = showError && wod.isBlank(),
                minLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (timeCap.isBlank() || title.isBlank() || wod.isBlank()) {
                        showError = true
                        return@Button
                    }
                    when (pageType) {
                        WODCOLLECT, HOMEFREE -> {
                            onSubmitFirebase(
                                WodInsertForm(
                                    title = title,
                                    wod = wod,
                                    timeCap = timeCap,
                                    regDate = getCurrentDateTimeAsString(),
                                    groupCode = if (pageType == WODCOLLECT) CURRENTBOX else StringUtils.EMPTY,
                                    wodType = wodType.name,
                                    partner = "1"
                                )
                            )
                        }
                        HOMEPERSINAL -> {
                            onSubmitRoom(
                                Wod(
                                    timeCap = timeCap,
                                    title = title,
                                    wod = wod,
                                    wodType = wodType.name
                                )
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Text(text = stringResource(R.string.btn_description))
            }
        }
    }
}

/**
 * 와드 상세 보기 바텀 시트
 * 와드 정보 + 랭킹 리스트
 * */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WodDetailSheet(
    wodId: String,
    viewModel: HomeWodViewModel,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val wodDetail by viewModel.wodDetail.collectAsStateWithLifecycle()
    val rankingRecord by viewModel.rankingRecord.collectAsStateWithLifecycle()

    LaunchedEffect(wodId) {
        viewModel.loadWodDetail(wodId)
        viewModel.getRecordRanking(wodId)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = wodDetail?.title ?: stringResource(R.string.wod_detail),
                style = MaterialTheme.typography.titleLarge
            )
            wodDetail?.let { detail ->
                Text(
                    text = """
                        |${detail.wodType}
                        |
                        |time cap : ${detail.timeCap}
                        |
                        |${detail.wod}
                    """.trimMargin(),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
            HorizontalDivider()
            LazyColumn(
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                items(rankingRecord) { ranking ->
                    RankingListItem(item = ranking)
                }
            }
        }
    }
}

/**
 * 와드 기록 등록 다이얼로그
 * */
@Composable
fun WodRecordInputDialog(
    wodId: String,
    viewModel: HomeWodViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var record by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.tv_dialog_record)) },
        text = {
            OutlinedTextField(
                value = record,
                onValueChange = { record = it },
                label = { Text(stringResource(R.string.dialog_record_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    viewModel.insertRecord(record, wodId) { result ->
                        when (result) {
                            EMPTY -> commonToast(context, R.string.toast_wod_record_dialog_empty)
                            FAIL -> commonToast(context, R.string.toast_wod_record_dialog_fail)
                            else -> {
                                commonToast(context, R.string.toast_enroll_success)
                                onDismiss()
                            }
                        }
                    }
                }
            ) {
                Text(text = stringResource(R.string.btn_insert_record))
            }
        }
    )
}

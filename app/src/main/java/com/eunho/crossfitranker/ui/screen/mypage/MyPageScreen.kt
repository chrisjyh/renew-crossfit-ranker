package com.eunho.crossfitranker.ui.screen.mypage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eunho.crossfitranker.R
import com.eunho.crossfitranker.ui.component.WodListItem
import com.eunho.crossfitranker.ui.screen.home.HomeDialog
import com.eunho.crossfitranker.ui.screen.home.WodDetailSheet
import com.eunho.crossfitranker.ui.screen.home.WodRecordInputDialog
import com.eunho.crossfitranker.view.viewmodel.HomeWodViewModel
import com.eunho.crossfitranker.view.viewmodel.MyPageViewModel

/**
 * 마이 페이지
 * lb-kg 변환기 / 코드 변경 / 참여한 와드 리스트
 * */
@Composable
fun MyPageScreen(
    myPageViewModel: MyPageViewModel = viewModel(),
    homeWodViewModel: HomeWodViewModel = viewModel()
) {
    val joinWodList by myPageViewModel.joinWodList.collectAsStateWithLifecycle()
    var activeDialog by remember { mutableStateOf<HomeDialog?>(null) }

    // lb <-> kg 변환 입력
    var lbInput by rememberSaveable { mutableStateOf("") }
    var kgInput by rememberSaveable { mutableStateOf("") }
    val kgResult = lbInput.toDoubleOrNull()?.let { "%.2f kg".format(it / 2.205) } ?: ""
    val lbResult = kgInput.toDoubleOrNull()?.let { "%.2f lb".format(it * 2.205) } ?: ""

    // 닉네임 / 코드 변경 (기존과 동일하게 표기만)
    var nickname by rememberSaveable { mutableStateOf("") }
    var boxCode by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        myPageViewModel.personalWodListData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = stringResource(R.string.mypage_dashboard_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = stringResource(R.string.mypage_lb_kg_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = lbInput,
                onValueChange = { lbInput = it },
                label = { Text(stringResource(R.string.lb_lb)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = kgResult,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            OutlinedTextField(
                value = kgInput,
                onValueChange = { kgInput = it },
                label = { Text(stringResource(R.string.lb_kg)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = lbResult,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Text(
            text = stringResource(R.string.mypage_change_code_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text(stringResource(R.string.lb_user)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { }) {
                Text(text = stringResource(R.string.btn_change_code))
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            OutlinedTextField(
                value = boxCode,
                onValueChange = { boxCode = it },
                label = { Text(stringResource(R.string.lb_code)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { }) {
                Text(text = stringResource(R.string.btn_change_code))
            }
        }

        Text(
            text = stringResource(R.string.mypage_my_rank_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(joinWodList, key = { it.wodId }) { wod ->
                WodListItem(
                    item = wod,
                    onClick = { activeDialog = HomeDialog.Detail(it) },
                    onEnrollRecord = { activeDialog = HomeDialog.Record(it) }
                )
            }
        }
    }

    when (val dialog = activeDialog) {
        is HomeDialog.Detail -> WodDetailSheet(
            wodId = dialog.wodId,
            viewModel = homeWodViewModel,
            onDismiss = {
                homeWodViewModel.clearWodDetail()
                activeDialog = null
            }
        )
        is HomeDialog.Record -> WodRecordInputDialog(
            wodId = dialog.wodId,
            viewModel = homeWodViewModel,
            onDismiss = {
                myPageViewModel.personalWodListData()
                activeDialog = null
            }
        )
        else -> {}
    }
}

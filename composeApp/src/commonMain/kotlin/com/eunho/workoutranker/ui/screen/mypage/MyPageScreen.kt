package com.eunho.workoutranker.ui.screen.mypage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eunho.workoutranker.presentation.mypage.MyPageIntent
import com.eunho.workoutranker.presentation.mypage.MyPageViewModel
import com.eunho.workoutranker.resources.Res
import com.eunho.workoutranker.resources.btn_change_code
import com.eunho.workoutranker.resources.lb_code
import com.eunho.workoutranker.resources.lb_kg
import com.eunho.workoutranker.resources.lb_lb
import com.eunho.workoutranker.resources.lb_user
import com.eunho.workoutranker.resources.mypage_change_code_title
import com.eunho.workoutranker.resources.mypage_dashboard_title
import com.eunho.workoutranker.resources.mypage_lb_kg_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * 마이 페이지
 * lb-kg 변환기 / 코드 변경
 * */
@Composable
fun MyPageScreen(
    myPageViewModel: MyPageViewModel = koinViewModel()
) {
    val state by myPageViewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = stringResource(Res.string.mypage_dashboard_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = stringResource(Res.string.mypage_lb_kg_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = state.lbInput,
                onValueChange = { myPageViewModel.onIntent(MyPageIntent.ChangeLbInput(it)) },
                label = { Text(stringResource(Res.string.lb_lb)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = state.kgResult,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            OutlinedTextField(
                value = state.kgInput,
                onValueChange = { myPageViewModel.onIntent(MyPageIntent.ChangeKgInput(it)) },
                label = { Text(stringResource(Res.string.lb_kg)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = state.lbResult,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Text(
            text = stringResource(Res.string.mypage_change_code_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.nickname,
                onValueChange = { myPageViewModel.onIntent(MyPageIntent.ChangeNickname(it)) },
                label = { Text(stringResource(Res.string.lb_user)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { }) {
                Text(text = stringResource(Res.string.btn_change_code))
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            OutlinedTextField(
                value = state.boxCode,
                onValueChange = { myPageViewModel.onIntent(MyPageIntent.ChangeBoxCode(it)) },
                label = { Text(stringResource(Res.string.lb_code)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { }) {
                Text(text = stringResource(Res.string.btn_change_code))
            }
        }
    }
}

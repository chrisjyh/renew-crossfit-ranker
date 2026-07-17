package com.eunho.crossfitranker.ui.screen.challenge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eunho.crossfitranker.R

/**
 * 스쿼트 챌린지 화면
 * */
@Composable
fun ChallengeScreen(
    onStartSquat: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.sample_description_squat),
            style = MaterialTheme.typography.headlineMedium
        )
        Button(
            onClick = onStartSquat,
            modifier = Modifier.padding(top = 20.dp)
        ) {
            Text(text = stringResource(R.string.btn_squat_challenge_start))
        }
    }
}

package com.eunho.crossfitranker.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eunho.crossfitranker.R
import com.eunho.crossfitranker.common.HOMEFREE
import com.eunho.crossfitranker.common.HOMEPERSINAL
import com.eunho.crossfitranker.common.WODCOLLECT
import com.eunho.crossfitranker.view.viewmodel.HomePersonalViewModel
import com.eunho.crossfitranker.view.viewmodel.HomeWodViewModel

/**
 * 홈 화면
 * WOD / FREE / PERSONAL 3탭
 * */
@Composable
fun HomeScreen(
    homeWodViewModel: HomeWodViewModel = viewModel(),
    personalViewModel: HomePersonalViewModel = viewModel()
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var activeDialog by remember { mutableStateOf<HomeDialog?>(null) }

    val wodList by homeWodViewModel.wodList.collectAsStateWithLifecycle()
    val freeList by homeWodViewModel.freeList.collectAsStateWithLifecycle()
    val personalResult by personalViewModel.personalRecordList.collectAsStateWithLifecycle()

    // 초기 리스트 조회
    LaunchedEffect(Unit) {
        homeWodViewModel.wodListData()
        homeWodViewModel.freeListData()
        personalViewModel.findAllWodList()
    }

    val tabTitles = listOf(
        R.string.home_tab01,
        R.string.home_tab02,
        R.string.home_tab03
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabTitles.forEachIndexed { index, titleRes ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(text = stringResource(titleRes)) }
                )
            }
        }
        when (selectedTab) {
            0 -> WodListTab(
                showSearch = true,
                wodList = wodList,
                onSearch = homeWodViewModel::searchWods,
                onOpenDetail = { activeDialog = HomeDialog.Detail(it) },
                onOpenRecord = { activeDialog = HomeDialog.Record(it) },
                onOpenInsert = { activeDialog = HomeDialog.Insert(WODCOLLECT) }
            )
            1 -> WodListTab(
                showSearch = false,
                wodList = freeList,
                onSearch = {},
                onOpenDetail = { activeDialog = HomeDialog.Detail(it) },
                onOpenRecord = { activeDialog = HomeDialog.Record(it) },
                onOpenInsert = { activeDialog = HomeDialog.Insert(HOMEFREE) }
            )
            2 -> PersonalTab(
                result = personalResult,
                onOpenInsert = { activeDialog = HomeDialog.Insert(HOMEPERSINAL) }
            )
        }
    }

    when (val dialog = activeDialog) {
        is HomeDialog.Insert -> WodInsertSheet(
            pageType = dialog.pageType,
            onDismiss = { activeDialog = null },
            onSubmitFirebase = { form ->
                homeWodViewModel.insertWod(form) { activeDialog = null }
            },
            onSubmitRoom = { wod ->
                personalViewModel.insertRecord(wod)
                activeDialog = null
            }
        )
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
            onDismiss = { activeDialog = null }
        )
        null -> {}
    }
}

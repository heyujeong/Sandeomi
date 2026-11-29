@file:OptIn(ExperimentalMaterial3Api::class)

package com.heyujeong.sandeomi

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

/** 홈: 산 오르기 현황, 큰 정리하기 버튼, 카테고리 갤러리 */
@Composable
fun HomeScreen(vm: MainViewModel, partialOnly: Boolean) {
    val context = LocalContext.current
    val total by vm.totalCount.collectAsStateWithLifecycle()
    val processed by vm.processedCount.collectAsStateWithLifecycle()
    val unsorted by vm.unsortedCount.collectAsStateWithLifecycle()
    val deferredCount by vm.deferredCount.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val counts by vm.categoryCounts.collectAsStateWithLifecycle()
    val previews by vm.categoryPreviews.collectAsStateWithLifecycle()
    val deferredPreview by vm.deferredPreview.collectAsStateWithLifecycle()
    val pendingIds by vm.pendingIds.collectAsStateWithLifecycle()
    val requestTrash = rememberTrashRequester(vm)

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "산더미",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = vm::openManage) {
                        Icon(Icons.Default.Settings, contentDescription = "카테고리 관리")
                    }
                }
            }

            if (partialOnly) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "일부 사진만 허용된 상태예요. 모든 캡쳐를 보려면 전체 허용이 필요해요.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { openAppSettings(context) }) { Text("설정") }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                MountainHero(processed = processed, total = total)
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                StartButton(
                    unsorted = unsorted,
                    total = total,
                    onClick = vm::startSortingUnsorted,
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "카테고리",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = vm::openManage) { Text("관리") }
                }
            }

            if (categories.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        "카테고리가 없어요. 관리에서 추가해 보세요.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(categories, key = { it.id }) { c ->
                CategoryCard(
                    name = c.name,
                    count = counts[c.id] ?: 0,
                    previews = previews[c.id].orEmpty(),
                    onClick = { vm.openBrowse(HomeTab.Category(c.id)) },
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                LaterCard(
                    count = deferredCount,
                    previews = deferredPreview,
                    onClick = { vm.openBrowse(HomeTab.Deferred) },
                )
            }

            if (pendingIds.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    TextButton(onClick = { requestTrash(pendingIds.toList()) }) {
                        Text(
                            "삭제 대기 ${pendingIds.size}장 · 확인하기",
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StartButton(unsorted: Int, total: Int, onClick: () -> Unit) {
    if (unsorted > 0) {
        Button(
            onClick = onClick,
            shape = MaterialTheme.shapes.extraLarge,
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text("정리하기", style = MaterialTheme.typography.titleMedium)
                Text("미분류 ${unsorted}장", style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
    } else {
        // 모두 정리했거나 캡쳐가 없을 때: 누를 수 없는 안내 카드
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
        ) {
            Column(
                Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    if (total == 0) "정리할 캡쳐가 없어요" else "새 캡쳐를 기다리는 중",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    "캡쳐가 생기면 다음 산에 올라요",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(
    name: String,
    count: Int,
    previews: List<ScreenshotItem>,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(10.dp)) {
            Mosaic(previews, Modifier.fillMaxWidth().height(96.dp))
            Spacer(Modifier.height(8.dp))
            Text(name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                "${count}장",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LaterCard(count: Int, previews: List<ScreenshotItem>, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Mosaic(previews, Modifier.size(56.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("나중에", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${count}장 · 분류하기엔 애매한 캡쳐",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 대표 썸네일 2x2 모음 (없는 칸은 빈 색 블록) */
@Composable
private fun Mosaic(items: List<ScreenshotItem>, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        for (row in 0..1) {
            Row(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                for (col in 0..1) {
                    val item = items.getOrNull(row * 2 + col)
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        if (item != null) {
                            AsyncImage(
                                model = item.uri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}

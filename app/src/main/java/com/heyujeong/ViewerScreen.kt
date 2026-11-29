package com.heyujeong.sandeomi

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size

/** 갤러리처럼 옆으로 넘겨 보는 화면 (핀치 줌, 더블 탭 확대 지원) */
@Composable
fun ViewerScreen(vm: MainViewModel) {
    val state by vm.viewer.collectAsStateWithLifecycle()
    BackHandler { vm.closeViewer() }
    val v = state ?: return
    ViewerContent(v, onClose = { vm.closeViewer() })
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ViewerContent(state: ViewerState, onClose: () -> Unit) {
    val pagerState = rememberPagerState(initialPage = state.startIndex) { state.items.size }
    var zoomed by remember { mutableStateOf(false) }

    // 페이지가 바뀌면 확대 상태 해제
    LaunchedEffect(pagerState.currentPage) { zoomed = false }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            // 확대 중에는 한 손가락 드래그를 이미지 이동에 쓰므로 페이지 넘김을 막는다.
            userScrollEnabled = !zoomed,
            key = { state.items[it].id },
        ) { page ->
            val item = state.items[page]
            ZoomableImage(
                uri = item.uri,
                description = item.name,
                onZoomChanged = { isZoomed ->
                    if (pagerState.currentPage == page) zoomed = isZoomed
                },
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "닫기",
                    tint = Color.White,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                "${pagerState.currentPage + 1} / ${state.items.size}",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }
    }
}

@Composable
private fun ZoomableImage(
    uri: Uri,
    description: String,
    onZoomChanged: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val currentOnZoomChanged by rememberUpdatedState(onZoomChanged)

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    fun clampOffset(value: Offset, s: Float): Offset {
        val maxX = boxSize.width * (s - 1f) / 2f
        val maxY = boxSize.height * (s - 1f) / 2f
        return Offset(value.x.coerceIn(-maxX, maxX), value.y.coerceIn(-maxY, maxY))
    }

    fun applyTransform(newScale: Float, newOffset: Offset) {
        val s = newScale.coerceIn(1f, 5f)
        scale = s
        offset = if (s <= 1f) Offset.Zero else clampOffset(newOffset, s)
        currentOnZoomChanged(s > 1.01f)
    }

    Box(
        Modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged { boxSize = it }
            // 더블 탭: 확대 <-> 원래 크기 (탭한 지점 기준으로 확대)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { tap ->
                        if (scale > 1f) {
                            applyTransform(1f, Offset.Zero)
                        } else {
                            val target = 2.5f
                            val center = Offset(boxSize.width / 2f, boxSize.height / 2f)
                            applyTransform(target, (center - tap) * (target - 1f))
                        }
                    },
                )
            }
            // 핀치 줌과 확대 상태에서의 이동.
            // 원래 크기에서 한 손가락 드래그는 소비하지 않아서 페이지 넘김이 그대로 동작한다.
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val multiTouch = event.changes.size > 1
                        if (multiTouch || scale > 1f) {
                            val zoom = event.calculateZoom()
                            val pan = event.calculatePan()
                            val centroid = event.calculateCentroid(useCurrent = false)
                            val center = Offset(boxSize.width / 2f, boxSize.height / 2f)
                            val focus = if (centroid.isSpecified) centroid - center else Offset.Zero
                            // 두 손가락 가운데 점이 제자리에 머물도록 이동량을 보정
                            val newOffset = offset * zoom + focus * (1f - zoom) + pan
                            applyTransform(scale * zoom, newOffset)
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            },
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            // 확대해도 선명하도록 원본 크기로 불러온다.
            model = ImageRequest.Builder(context).data(uri).size(Size.ORIGINAL).build(),
            contentDescription = description,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

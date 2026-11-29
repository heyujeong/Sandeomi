package com.heyujeong.sandeomi

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.math.hypot

/**
 * 홈 상단 산 그림 설정.
 *
 * 산과 캐릭터 그림을 바꾸는 방법:
 * 1. res/drawable/hero_mountain.(xml|png|webp) 와 hero_hiker.(xml|png|webp) 를 같은 이름으로 교체
 * 2. 새 그림의 가로:세로 비율을 ASPECT에 입력
 * 3. 새 그림 위의 등산로를 trail에 (가로 0~1, 세로 0~1) 좌표로 입력. 첫 점이 출발, 마지막 점이 정상
 */
object HeroConfig {
    const val ASPECT = 276f / 170f

    val trail: List<Offset> = listOf(
        Offset(60f / 276f, 150f / 170f),
        Offset(150f / 276f, 132f / 170f),
        Offset(80f / 276f, 112f / 170f),
        Offset(170f / 276f, 96f / 170f),
        Offset(108f / 276f, 78f / 170f),
        Offset(155f / 276f, 60f / 170f),
        Offset(128f / 276f, 44f / 170f),
        Offset(140f / 276f, 32f / 170f),
    )
}

/** 등산로 위에서 진행도(0~1)에 해당하는 점 (화면 비율을 반영한 실제 거리 기준) */
private fun pointAt(points: List<Offset>, fraction: Float): Offset {
    if (points.size < 2) return points.firstOrNull() ?: Offset.Zero
    val aspect = HeroConfig.ASPECT
    val lengths = points.zipWithNext { a, b -> hypot((b.x - a.x) * aspect, b.y - a.y) }
    val total = lengths.sum()
    if (total == 0f) return points.first()
    var remaining = total * fraction.coerceIn(0f, 1f)
    for (i in lengths.indices) {
        if (remaining <= lengths[i]) {
            val t = if (lengths[i] == 0f) 0f else remaining / lengths[i]
            return points[i] + (points[i + 1] - points[i]) * t
        }
        remaining -= lengths[i]
    }
    return points.last()
}

@Composable
fun MountainHero(processed: Int, total: Int, modifier: Modifier = Modifier) {
    val unsorted = (total - processed).coerceAtLeast(0)
    val progress = if (total == 0) 0f else processed.toFloat() / total
    val animated by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 900),
        label = "heroProgress",
    )
    val done = total > 0 && unsorted == 0

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(HeroConfig.ASPECT)) {
                val boxWidth = maxWidth
                val boxHeight = maxHeight

                Image(
                    painter = painterResource(R.drawable.hero_mountain),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize(),
                )

                // 점선 등산로
                Canvas(Modifier.fillMaxSize()) {
                    val path = Path()
                    HeroConfig.trail.forEachIndexed { index, p ->
                        val x = p.x * size.width
                        val y = p.y * size.height
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = 0.95f),
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 7.dp.toPx())),
                        ),
                    )
                }

                // 캐릭터: 발끝이 등산로 위의 점에 오도록 배치
                val p = pointAt(HeroConfig.trail, animated)
                val hikerWidth = 26.dp
                val hikerHeight = 32.dp
                Image(
                    painter = painterResource(R.drawable.hero_hiker),
                    contentDescription = "산을 오르는 캐릭터",
                    modifier = Modifier
                        .size(hikerWidth, hikerHeight)
                        .offset(
                            x = boxWidth * p.x - hikerWidth / 2,
                            y = boxHeight * p.y - hikerHeight,
                        ),
                )
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = when {
                            total == 0 -> "캡쳐가 생기면 시작해요"
                            done -> "정상 도착!"
                            else -> "정상까지 ${unsorted}장"
                        },
                        style = MaterialTheme.typography.titleLarge,
                    )
                    if (total > 0) {
                        Text(
                            text = "정리 완료 $processed / $total",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

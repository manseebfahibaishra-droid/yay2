package com.example.expensetracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.util.Fmt
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Hardware-accelerated drum wheel with 5, 10, 15 ... 100 Taka.
 * Uses native SnapFlingBehavior and draw-phase graphicsLayer transforms so scrolling never stutters.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AmountWheel(onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val tokens = LocalLedgerTokens.current
    val values = remember { (5..100 step 5).toList() }
    val itemHeight = 46.dp
    val itemPx = with(LocalDensity.current) { itemHeight.toPx() }
    val listState = rememberLazyListState()
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val scope = rememberCoroutineScope()
    val currentOnPick by rememberUpdatedState(onPick)

    val centeredIndex by remember {
        derivedStateOf {
            val scroll = listState.firstVisibleItemIndex * itemPx + listState.firstVisibleItemScrollOffset
            (scroll / itemPx).roundToInt().coerceIn(0, values.lastIndex)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .drop(1)
            .distinctUntilChanged()
            .filter { !it }
            .collect {
                currentOnPick(values[centeredIndex])
            }
    }

    val shape = RoundedCornerShape(4.dp)

    Box(
        modifier
            .fillMaxWidth()
            .height(itemHeight * 3)
            .clip(shape)
            .background(tokens.surfaceElevated)
            .border(BorderStroke(1.dp, tokens.border), shape)
    ) {
        // Architectural highlight slot behind the active value
        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(itemHeight)
                .padding(horizontal = 4.dp)
                .background(tokens.surfaceTint, RoundedCornerShape(4.dp))
                .border(BorderStroke(1.dp, tokens.accentForest), RoundedCornerShape(4.dp))
        )
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = itemHeight)
        ) {
            itemsIndexed(
                items = values,
                key = { _, value -> value }
            ) { index, value ->
                val isSelected = index == centeredIndex
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .graphicsLayer {
                            val scroll = listState.firstVisibleItemIndex * itemPx + listState.firstVisibleItemScrollOffset
                            val d = (index * itemPx - scroll) / itemPx
                            val a = abs(d).coerceAtMost(2f)
                            alpha = (1f - 0.38f * a).coerceIn(0.25f, 1f)
                            rotationX = (d * 28f).coerceIn(-60f, 60f)
                            scaleX = 1f - 0.08f * a
                            scaleY = 1f - 0.08f * a
                            cameraDistance = 14f * density
                        }
                        .clickable {
                            scope.launch {
                                listState.animateScrollToItem(index)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${Fmt.CURRENCY}$value",
                        fontFamily = LedgerMono,
                        fontSize = 17.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) tokens.accentForest else tokens.ink,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }
}

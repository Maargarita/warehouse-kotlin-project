package org.example.warehouse.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import org.example.warehouse.core.theme.Blue200
import org.example.warehouse.core.theme.Blue600
import org.example.warehouse.core.theme.Gray200
import org.example.warehouse.core.theme.Gray400
import org.example.warehouse.core.theme.Gray600
import org.example.warehouse.core.theme.Red500
import org.example.warehouse.core.theme.White

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(White, RoundedCornerShape(8.dp))
            .border(1.dp, Gray200, RoundedCornerShape(8.dp))
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun AppBadge(
    text: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(container, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = content)
    }
}

@Composable
fun LoadingIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(32.dp),
            color = Blue600,
            trackColor = Blue200,
        )
    }
}

@Composable
fun EmptyState(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = Gray400,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
    )
}

@Composable
fun FormError(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = Red500, modifier = modifier)
}

@Composable
fun FilterChipRow(
    chips: List<Pair<String, String>>,
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
    allLabel: String = "Все",
) {
    val scrollState = rememberScrollState()
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChipButton(allLabel, selected == null) { onSelect(null) }
            chips.forEach { (code, label) ->
                ChipButton(label, selected == code) { onSelect(code) }
            }
        }

        if (scrollState.maxValue > 0) {
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(3.dp)
            ) {
                val trackWidth = maxWidth
                val thumbWidth = trackWidth * scrollState.viewportSize / (scrollState.viewportSize + scrollState.maxValue)
                val fraction = if (scrollState.maxValue == 0) 0f else scrollState.value.toFloat() / scrollState.maxValue

                val scope = rememberCoroutineScope()

                Box(
                    Modifier
                        .offset(x = (trackWidth - thumbWidth) * fraction)
                        .width(thumbWidth)
                        .height(20.dp)
                        .pointerInput(Unit) {
                            val pxPerThumbPx =
                                (scrollState.viewportSize + scrollState.maxValue).toFloat() / thumbWidth.toPx()
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val target = scrollState.value + (dragAmount.x * pxPerThumbPx).roundToInt()
                                scope.launch { scrollState.scrollTo(target) }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Gray400, RoundedCornerShape(2.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun ChipButton(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = if (active) Blue600 else White,
        border = BorderStroke(1.dp, if (active) Blue600 else Gray200),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = if (active) White else Gray600,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

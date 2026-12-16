package com.movtery.zalithlauncher.ui.kitty

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Khung "Tin tức" bằng kính mờ, thay cho phần giới thiệu + thẻ Vào game khi bấm tab Tin tức. */
@Composable
fun KittyNewsPanel(
    state: KittyNewsState,
    background: Painter,
    rootSize: DpSize,
    onRefresh: () -> Unit,
    onOpen: (KittyNewsItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassSurface(
        background = background,
        rootSize = rootSize,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Tin tức KittyDy0",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                NewsChip("Làm mới", onRefresh)
            }
            Spacer(Modifier.height(10.dp))

            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (state) {
                    is KittyNewsState.Loading -> CenterText("Đang tải tin tức…")
                    is KittyNewsState.Error -> Column(
                        Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            "Không tải được tin tức",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                        )
                        Text(
                            state.message,
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                        NewsChip("Thử lại", onRefresh)
                    }
                    is KittyNewsState.Success -> {
                        if (state.items.isEmpty()) {
                            CenterText("Chưa có tin tức nào")
                        } else {
                            Column {
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(state.items) { item -> NewsCard(item, onOpen) }
                                }
                                if (state.notes.isNotEmpty()) {
                                    Text(
                                        "Một số nguồn chưa tải được: " + state.notes.joinToString("; "),
                                        color = Color.White.copy(alpha = 0.55f),
                                        fontSize = 10.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.CenterText(text: String) {
    Text(
        text,
        color = Color.White.copy(alpha = 0.8f),
        fontSize = 14.sp,
        modifier = Modifier.align(Alignment.Center),
    )
}

@Composable
private fun NewsCard(item: KittyNewsItem, onOpen: (KittyNewsItem) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.28f))
            .border(1.dp, KittyColors.Gold.copy(alpha = 0.25f), shape)
            .then(if (item.url != null) Modifier.clickable { onOpen(item) } else Modifier)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (item.tag.isNotEmpty()) {
                Text(
                    item.tag,
                    color = KittyColors.Ink,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(CircleShape)
                        .background(KittyColors.PlayBrush)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
            Text(
                item.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (item.date.isNotEmpty()) {
                Text(
                    item.date,
                    color = KittyColors.Gold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
        if (item.summary.isNotEmpty()) {
            Text(
                item.summary,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (item.url != null) {
            Text("Đọc thêm", color = KittyColors.GoldLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun NewsChip(text: String, onClick: () -> Unit) {
    Text(
        text,
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    )
}

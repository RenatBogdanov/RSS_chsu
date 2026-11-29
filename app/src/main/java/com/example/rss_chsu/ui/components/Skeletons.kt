package com.example.rss_chsu.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.rss_chsu.ui.theme.ChipUnselected

@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    height: Dp,
    cornerRadius: Dp = 6.dp
) {
    val transition = rememberInfiniteTransition(label = "skeleton_pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = alpha))
    )
}

@Composable
fun FeaturedArticleSkeleton() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 6.dp)
        ) {
            SkeletonBox(
                modifier = Modifier.fillMaxWidth(),
                height = 150.dp,
                cornerRadius = 12.dp
            )
            Spacer(modifier = Modifier.height(8.dp))
            SkeletonBox(modifier = Modifier.width(80.dp), height = 10.dp)
            Spacer(modifier = Modifier.height(6.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth(0.9f), height = 16.dp)
            Spacer(modifier = Modifier.height(4.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth(0.7f), height = 16.dp)
            Spacer(modifier = Modifier.height(6.dp))
            SkeletonBox(modifier = Modifier.fillMaxWidth(0.85f), height = 12.dp)
            Spacer(modifier = Modifier.height(6.dp))
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            thickness = 0.5.dp,
            color = ChipUnselected.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun FeedArticleRowSkeleton() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                SkeletonBox(modifier = Modifier.width(70.dp), height = 10.dp)
                Spacer(modifier = Modifier.height(6.dp))
                SkeletonBox(modifier = Modifier.fillMaxWidth(0.95f), height = 14.dp)
                Spacer(modifier = Modifier.height(4.dp))
                SkeletonBox(modifier = Modifier.fillMaxWidth(0.75f), height = 14.dp)
            }
            SkeletonBox(
                modifier = Modifier.width(60.dp),
                height = 60.dp,
                cornerRadius = 8.dp
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            thickness = 0.5.dp,
            color = ChipUnselected.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun ArticleReaderSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SkeletonBox(modifier = Modifier.fillMaxWidth(), height = 18.dp)
        SkeletonBox(modifier = Modifier.fillMaxWidth(0.92f), height = 14.dp)
        SkeletonBox(modifier = Modifier.fillMaxWidth(), height = 14.dp)
        SkeletonBox(modifier = Modifier.fillMaxWidth(0.85f), height = 14.dp)
        SkeletonBox(modifier = Modifier.fillMaxWidth(0.95f), height = 14.dp)
        SkeletonBox(modifier = Modifier.fillMaxWidth(0.6f), height = 14.dp)
    }
}
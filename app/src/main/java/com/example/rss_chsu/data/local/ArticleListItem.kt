package com.example.rss_chsu.data.local

import androidx.compose.runtime.Immutable
import com.example.rss_chsu.ui.model.Article
import com.example.rss_chsu.ui.model.RssParser

data class ArticleListItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val sourceName: String,
    val category: String,
    val author: String,
    val pubDateFormatted: String,
    val readTime: String,
    val imageUrl: String,
    val isBookmarked: Boolean,
    val isRead: Boolean,
    val publishedAt: Long,
    val sourceId: String
)

data class RecommendationArticleRow(
    val id: String,
    val title: String,
    val subtitle: String,
    val sourceName: String,
    val category: String,
    val author: String,
    val pubDateFormatted: String,
    val readTime: String,
    val imageUrl: String,
    val publishedAt: Long,
    val keywords: String,
    val sourceId: String
)

data class ArticleStatus(
    val id: String,
    val isBookmarked: Boolean,
    val isRead: Boolean
)

data class ArticleCounts(
    val total: Int = 0,
    val unread: Int = 0,
    val bookmarks: Int = 0
)

@Immutable
data class SourceNameIndex(val map: Map<String, String> = emptyMap())

private const val RELATIVE_DATE_TTL_MILLIS = 60_000L
private val relativeDateCache = android.util.LruCache<Long, String>(512)

internal fun cachedRelativeDate(millis: Long): String {
    if (millis <= 0L) return "только что"
    val bucket = millis / RELATIVE_DATE_TTL_MILLIS
    val nowBucket = System.currentTimeMillis() / RELATIVE_DATE_TTL_MILLIS
    relativeDateCache.get(bucket)?.let { return it }
    val formatted = RssParser.relativeFromMillis(millis)
    if (nowBucket - bucket <= 60) relativeDateCache.put(bucket, formatted)
    return formatted
}

fun ArticleListItem.toArticle(isFeatured: Boolean = false): Article = Article(
    id = id,
    title = title,
    subtitle = subtitle,
    content = "",
    sourceName = sourceName,
    category = category,
    author = author,
    date = cachedRelativeDate(publishedAt),
    pubDateFormatted = pubDateFormatted,
    readTime = readTime,
    imageUrl = imageUrl,
    isBookmarked = isBookmarked,
    isRead = isRead,
    isFeatured = isFeatured,
    publishedAt = publishedAt,
    keywords = emptyList(),
    sourceId = sourceId
)

fun RecommendationArticleRow.toArticle(isFeatured: Boolean = false): Article = Article(
    id = id,
    title = title,
    subtitle = subtitle,
    content = "",
    sourceName = sourceName,
    category = category,
    author = author,
    date = cachedRelativeDate(publishedAt),
    pubDateFormatted = pubDateFormatted,
    readTime = readTime,
    imageUrl = imageUrl,
    isBookmarked = false,
    isRead = false,
    isFeatured = isFeatured,
    publishedAt = publishedAt,
    keywords = keywords.split(',').filter(String::isNotBlank),
    sourceId = sourceId
)
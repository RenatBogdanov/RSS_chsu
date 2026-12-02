package com.example.rss_chsu.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.rss_chsu.ui.model.Article
import com.example.rss_chsu.ui.model.KeywordExtractor

@Entity(
    tableName = "articles",
    indices = [
        Index(value = ["publishedAt", "fetchedAt"]),
        Index(value = ["isBookmarked"]),
        Index(value = ["sourceId", "publishedAt", "fetchedAt"])
    ]
)
data class ArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val content: String,
    val sourceName: String,
    val category: String,
    val author: String,
    val pubDateFormatted: String,
    val readTime: String,
    val imageUrl: String,
    val isBookmarked: Boolean,
    val isRead: Boolean,
    val publishedAt: Long,
    val keywords: String,
    val sourceId: String,
    val fetchedAt: Long
)

fun ArticleEntity.toArticle(): Article = Article(
    id = id,
    title = title,
    subtitle = subtitle,
    content = content,
    sourceName = sourceName,
    category = category,
    author = author,
    date = pubDateFormatted,
    pubDateFormatted = pubDateFormatted,
    readTime = readTime,
    imageUrl = imageUrl,
    isBookmarked = isBookmarked,
    isRead = isRead,
    publishedAt = publishedAt,
    keywords = keywords.split(",").filter { it.isNotBlank() },
    sourceId = sourceId
)

fun Article.toEntity(fetchedAt: Long): ArticleEntity = ArticleEntity(
    id = id,
    title = title,
    subtitle = subtitle,
    content = content,
    sourceName = sourceName,
    category = category,
    author = author,
    pubDateFormatted = pubDateFormatted,
    readTime = readTime,
    imageUrl = imageUrl,
    isBookmarked = isBookmarked,
    isRead = isRead,
    publishedAt = publishedAt,
    // Keywords рассчитываются при сохранении, а не при каждом чтении из БД:
    // проекция observeIndex() не содержит content, поэтому fallback в рантайме
    // обрезал бы вектор статьи до слов заголовка/подзаголовка и снижал точность TF-IDF.
    keywords = keywords
        .ifEmpty { KeywordExtractor.extract(title, subtitle, content) }
        .joinToString(","),
    sourceId = sourceId,
    fetchedAt = fetchedAt
)
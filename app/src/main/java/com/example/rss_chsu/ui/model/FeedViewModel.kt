package com.example.rss_chsu.ui.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.rss_chsu.data.local.ArticleCounts
import com.example.rss_chsu.data.local.ArticlePagingRepository
import com.example.rss_chsu.data.local.ArticleStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun <T, K> Flow<T>.distinctUntilChangedBy(
    keySelector: (T) -> K
): Flow<T> = distinctUntilChanged { old, new ->
    keySelector(old) == keySelector(new)
}

private const val RECOMMENDATION_DEBOUNCE_MILLIS = 600L

@OptIn(FlowPreview::class)
class FeedViewModel : ViewModel() {

    var selectedFeedTabIndex by mutableIntStateOf(0)
    val scrolledTabsOnLaunch = mutableSetOf<Int>()

    val articles: StateFlow<List<Article>> = RssRepository.articles

    val articleStatuses: StateFlow<Map<String, ArticleStatus>> = RssRepository.articleStatuses

    val articleCounts: StateFlow<ArticleCounts> = ArticlePagingRepository.observeArticleCounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ArticleCounts())

    private val recommendationCorpus = articles
        .distinctUntilChangedBy { list -> list.map { it.id to it.keywords } }

    private val recommendationEngine: StateFlow<RecommendationEngine> = recommendationCorpus
        .debounce(RECOMMENDATION_DEBOUNCE_MILLIS)
        .map(::RecommendationEngine)
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            RecommendationEngine(emptyList())
        )

    private val _recommendedArticles = MutableStateFlow<List<Article>>(emptyList())
    val recommendedArticles: StateFlow<List<Article>> = _recommendedArticles.asStateFlow()

    private val _recommendedFor = MutableStateFlow<String?>(null)
    val recommendedFor: StateFlow<String?> = _recommendedFor.asStateFlow()

    val personalizedArticles: StateFlow<List<Article>> = combine(
        recommendationEngine,
        recommendationCorpus.debounce(RECOMMENDATION_DEBOUNCE_MILLIS)
    ) { engine, corpus ->
        engine.getPersonalized(corpus.dedupForDisplay(), limit = 100)
    }
        .distinctUntilChangedBy { list -> list.map(Article::id) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            RssRepository.syncWithBackend()
        }
    }

    fun pagedArticles(
        onlyUnread: Boolean,
        oldestFirst: Boolean,
        sourceDomains: List<String>,
        folderNames: List<String>
    ): Flow<PagingData<Article>> = ArticlePagingRepository.pagedFeed(
        onlyUnread = onlyUnread,
        oldestFirst = oldestFirst,
        sourceDomains = sourceDomains,
        folderNames = folderNames
    ).cachedIn(viewModelScope)

    fun pagedBookmarks(): Flow<PagingData<Article>> =
        ArticlePagingRepository.pagedBookmarks().cachedIn(viewModelScope)

    fun loadRecommendations(targetArticle: Article) {
        viewModelScope.launch {
            _recommendedFor.value = targetArticle.id
            _recommendedArticles.value = emptyList()

            val candidates = articles.value
            val recommendations = withContext(Dispatchers.Default) {
                recommendationEngine.value.getRecommendations(
                    targetArticle = targetArticle,
                    candidates = candidates,
                    limit = 5
                )
            }
            if (_recommendedFor.value == targetArticle.id) {
                _recommendedArticles.value = recommendations
            }
        }
    }

    fun onBookmarkClick(articleId: String) {
        RssRepository.toggleBookmark(articleId)
    }

    fun onArticleRead(articleId: String) {
        RssRepository.markAsRead(articleId)
    }

    fun onReadToggle(articleId: String) {
        RssRepository.toggleRead(articleId)
    }

    fun getPreviousArticle(currentId: String): Article? {
        val list = articles.value
        val index = list.indexOfFirst { it.id == currentId }
        return if (index > 0) list[index - 1] else null
    }

    fun getNextArticle(currentId: String): Article? {
        val list = articles.value
        val index = list.indexOfFirst { it.id == currentId }
        return if (index >= 0 && index + 1 < list.size) list[index + 1] else null
    }

    fun toggleBookmark(articleId: String) {
        RssRepository.toggleBookmark(articleId)
    }

    private fun List<Article>.dedupForDisplay(): List<Article> {
        val seen = HashSet<String>()
        return buildList(size) {
            for (article in this@dedupForDisplay) {
                val key = buildString {
                    append(article.sourceId.lowercase())
                    append('|')
                    append(article.title.trim().lowercase().replace(Regex("\\s+"), " "))
                }
                if (seen.add(key)) add(article)
            }
        }
    }
}
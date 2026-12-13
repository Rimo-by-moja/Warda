package io.github.rimo.warda.di

import android.content.Context
import android.util.Log
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.rimo.warda.core.ContentProvider
import io.github.rimo.warda.core.EmbeddedPlayer
import io.github.rimo.warda.core.Logger
import io.github.rimo.warda.core.OpenLink
import io.github.rimo.warda.core.Recommender
import io.github.rimo.warda.core.VideoRepository
import io.github.rimo.warda.data.createVideoRepository
import io.github.rimo.warda.provider.tiktok.TikTokContentProvider
import io.github.rimo.warda.provider.tiktok.TikTokEmbedPlayer
import io.github.rimo.warda.provider.tiktok.UrlConnectionFetcher
import io.github.rimo.warda.recommendation.RecentFirstRecommender
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** A scope for writes that must finish even if the screen that started them is gone. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

/** The one place where implementations are chosen; swap providers or recommenders here. */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun logger(): Logger = Logger { message, error ->
        // Only the exception type: its message can contain the address being watched.
        Log.w("Warda", "$message (${error?.javaClass?.simpleName})")
    }

    @Provides
    @Singleton
    fun contentProvider(logger: Logger): ContentProvider =
        TikTokContentProvider(UrlConnectionFetcher(userAgent = "Warda"), logger)

    @Provides
    @Singleton
    fun embeddedPlayer(): EmbeddedPlayer = TikTokEmbedPlayer()

    @Provides
    @Singleton
    fun videoRepository(@ApplicationContext context: Context): VideoRepository =
        createVideoRepository(context)

    @Provides
    @Singleton
    fun recommender(): Recommender = RecentFirstRecommender()

    @Provides
    fun openLink(provider: ContentProvider, repository: VideoRepository): OpenLink =
        OpenLink(provider, repository, System::currentTimeMillis)

    @Provides
    @Singleton
    @ApplicationScope
    fun applicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
}

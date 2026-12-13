package io.github.rimo.warda.provider.tiktok

import io.github.rimo.warda.core.PostKind
import io.github.rimo.warda.core.VideoRef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TikTokLinksTest {
    private val video = VideoRef(
        "6718335390845095173",
        PostKind.VIDEO,
        "https://www.tiktok.com/@scout2015/video/6718335390845095173",
    )

    @Test
    fun parsesPostLinksAndDropsTracking() {
        assertEquals(TikTokLink.Post(video), TikTokLinks.find("${video.url}?_r=1&u_code=abc"))
        assertEquals(TikTokLink.Post(video), TikTokLinks.find("Look (${video.url})."))
        assertEquals(TikTokLink.Post(video), TikTokLinks.find(video.url.removePrefix("https://")))
    }

    @Test
    fun parsesPhotoAndPlayerForms() {
        val photo = TikTokLinks.find("https://www.tiktok.com/@a.b/photo/1234567") as TikTokLink.Post
        assertEquals(PostKind.PHOTO, photo.ref.kind)
        listOf(
            "https://www.tiktok.com/player/v1/1234567",
            "https://www.tiktok.com/embed/v2/1234567",
            "https://m.tiktok.com/v/1234567.html",
        ).forEach {
            assertEquals(it, "1234567", (TikTokLinks.find(it) as TikTokLink.Post).ref.id)
        }
    }

    @Test
    fun recognisesShortLinks() {
        assertEquals(
            TikTokLink.Short("https://vm.tiktok.com/ZMabc/"),
            TikTokLinks.find("Check this out! https://vm.tiktok.com/ZMabc/ more"),
        )
        assertEquals(
            TikTokLink.Short("https://www.tiktok.com/t/ZTabc/"),
            TikTokLinks.find("http://tiktok.com/t/ZTabc"),
        )
    }

    @Test
    fun rejectsLookalikesAndOtherPages() {
        listOf(
            "https://tiktok.com.evil.example/@a/video/1234567",
            "https://eviltiktok.com/@a/video/1234567",
            "https://evil.example/tiktok.com/@a/video/1234567",
            "https://evil.example/?u=tiktok.com/@a/video/1234567",
            "https://user@tiktok.com/@a/video/1234567",
            "https://www.tiktok.com@evil.example/@a/video/1234567",
            "https://www.tiktok.com/@scout2015",
            "https://www.tiktok.com/@a/video/notanumber",
            "ftp://www.tiktok.com/@a/video/1234567",
            "",
        ).forEach { assertNull(it, TikTokLinks.find(it)) }
    }
}

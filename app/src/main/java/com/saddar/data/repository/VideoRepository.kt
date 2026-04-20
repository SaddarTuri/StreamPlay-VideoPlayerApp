package com.saddar.data.repository

import com.saddar.data.model.Video
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoRepository @Inject constructor() {

    private val videos: List<Video> = listOf(
        Video(
            id = "1",
            title = "Big Buck Bunny",
            description = "Follow a big fat rabbit who loves butterflies and flowers, until a trio of small, brutal rodents ruin his day. A beloved open-source animated short from the Blender Foundation.",
            videoUrl = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4",
            thumbnailUrl = "https://picsum.photos/seed/bbb_anim/640/360",
            duration = "9:56",
            quality = "HD",
            genre = "Animation",
            views = "12.4M views"
        ),
        Video(
            id = "2",
            title = "Oceans",
            description = "A breathtaking journey across the world's oceans, exploring their beauty, depth, and the incredible life that lives within them.",
            videoUrl = "https://vjs.zencdn.net/v/oceans.mp4",
            thumbnailUrl = "https://vjs.zencdn.net/v/oceans.png",
            duration = "0:46",
            quality = "HD",
            genre = "Nature",
            views = "18.7M views"
        ),
        Video(
            id = "3",
            title = "Sintel",
            description = "A lonely young woman befriends a baby dragon, and sets off on a dangerous quest to find him after he is taken. An award-winning open-source Blender Foundation film.",
            videoUrl = "https://media.w3.org/2010/05/sintel/trailer.mp4",
            thumbnailUrl = "https://picsum.photos/seed/sintel_film/640/360",
            duration = "1:30",
            quality = "HD",
            genre = "Animation",
            views = "9.5M views"
        ),
        Video(
            id = "4",
            title = "Adventure Stream · 4K",
            description = "Apple's flagship HLS adaptive stream — fMP4 format with multiple audio tracks, subtitles, and up to 4K resolution. The industry benchmark for adaptive bitrate streaming.",
            videoUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            thumbnailUrl = "https://picsum.photos/seed/hls_4k/640/360",
            duration = "Live",
            quality = "4K",
            genre = "Technology",
            views = "5.2M views"
        ),
        Video(
            id = "5",
            title = "Classic BipBop Stream",
            description = "Apple's classic HLS test stream — the industry-standard content used by developers worldwide to validate adaptive streaming pipelines.",
            videoUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/bipbop_4x3/bipbop_4x3_variant.m3u8",
            thumbnailUrl = "https://picsum.photos/seed/bipbop_hls/640/360",
            duration = "Live",
            quality = "HD",
            genre = "Technology",
            views = "3.1M views"
        ),
        Video(
            id = "6",
            title = "Sintel — Full Feature",
            description = "Sintel, the award-winning Blender Foundation short film, delivered over a full adaptive HLS stream via Bitmovin/Akamai CDN. Seamless quality switching from 240p to 1080p.",
            videoUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8",
            thumbnailUrl = "https://picsum.photos/seed/sintel_hls/640/360",
            duration = "14:48",
            quality = "FHD",
            genre = "Animation",
            views = "7.8M views"
        ),
        Video(
            id = "7",
            title = "Bunny — Official Trailer",
            description = "The theatrical trailer for Big Buck Bunny, a cheerful open-source animated film from the Blender Foundation that changed the world of computer graphics forever.",
            videoUrl = "https://media.w3.org/2010/05/bunny/trailer.mp4",
            thumbnailUrl = "https://picsum.photos/seed/bunny_trail/640/360",
            duration = "0:33",
            quality = "HD",
            genre = "Animation",
            views = "4.6M views"
        ),
        Video(
            id = "8",
            title = "W3C Short Film",
            description = "A crisp W3C-hosted video sample used globally for HTML5 video compatibility testing across browsers and native players.",
            videoUrl = "https://media.w3.org/2010/05/video/movie_300.mp4",
            thumbnailUrl = "https://picsum.photos/seed/w3c_film/640/360",
            duration = "0:30",
            quality = "SD",
            genre = "Demo",
            views = "2.3M views"
        ),
        Video(
            id = "9",
            title = "Speed Challenge",
            description = "High-octane racing footage showcasing modern vehicles pushed to their absolute limits across multiple terrains and circuits around the world.",
            videoUrl = "https://vjs.zencdn.net/v/oceans.mp4",
            thumbnailUrl = "https://picsum.photos/seed/speed_race/640/360",
            duration = "0:46",
            quality = "HD",
            genre = "Sports",
            views = "11.4M views"
        ),
        Video(
            id = "10",
            title = "Tech Showcase",
            description = "A deep dive into cutting-edge streaming technology — adaptive bitrate encoding, multi-resolution delivery, and low-latency HLS all in one immersive demonstration.",
            videoUrl = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4",
            thumbnailUrl = "https://picsum.photos/seed/tech_show/640/360",
            duration = "9:56",
            quality = "FHD",
            genre = "Technology",
            views = "6.9M views"
        )
    )

    fun getVideos(): List<Video> = videos
    fun getFeaturedVideo(): Video = videos.first()
    fun getVideoById(id: String): Video? = videos.find { it.id == id }
    fun getRelatedVideos(excludeId: String): List<Video> = videos.filter { it.id != excludeId }
    fun getVideosByGenre(genre: String): List<Video> =
        if (genre == "All") videos else videos.filter { it.genre == genre }
    fun getAllGenres(): List<String> =
        listOf("All") + videos.map { it.genre }.distinct().sorted()
}

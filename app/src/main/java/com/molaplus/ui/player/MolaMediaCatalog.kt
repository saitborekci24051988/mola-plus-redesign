package com.molaplus.ui.player

enum class MolaMediaCategory(val title: String) {
    TV("Canlı TV"),
    YOUTUBE("YouTube"),
    RADIO("Radyo")
}

object MolaMediaCatalog {
    const val YOUTUBE_TR_URL = "https://www.youtube.com/?gl=TR&hl=tr&app=desktop"

    val tvChannels = listOf(
        MolaMediaItem("tv_trt1", "TRT 1", "Canlı TV", "CANLI", "https://www.trtizle.com/canli/tv/trt-1"),
        MolaMediaItem("tv_tabii", "tabii Canlı Kanallar", "Canlı TV", "CANLI", "https://www.tabii.com/"),
        MolaMediaItem("tv_akis", "TRT Yayın Akışı", "Canlı TV", "REHBER", "https://www.trt.net.tr/yayin-akisi")
    )

    val youtubeItems = listOf(
        MolaMediaItem("yt_home", "YouTube Türkiye", "YouTube", "İZLE", YOUTUBE_TR_URL),
        MolaMediaItem("vid_tabii", "tabii Video", "Video", "WEB", "https://www.tabii.com/"),
        MolaMediaItem("vid_trtdinle", "TRT Dinle", "Video", "WEB", "https://www.trtdinle.com/radyolar")
    )

    val radioStations = listOf(
        MolaMediaItem("rad_portal", "TRT Canlı Radyo", "Radyo", "CANLI", "https://radyo.trt.net.tr/"),
        MolaMediaItem("rad_trtfm", "TRT FM", "Radyo", "CANLI", "https://www.trtdinle.com/channel/trt-fm-turkce-pop"),
        MolaMediaItem("rad_all", "Tüm TRT Radyoları", "Radyo", "CANLI", "https://www.trtdinle.com/radyolar"),
        MolaMediaItem("rad_haber", "TRT Radyo Haber", "Radyo", "CANLI", "https://www.trtdinle.com/channel/trt-radyo-haber")
    )

    fun itemsFor(category: MolaMediaCategory): List<MolaMediaItem> = when (category) {
        MolaMediaCategory.TV -> tvChannels
        MolaMediaCategory.YOUTUBE -> youtubeItems
        MolaMediaCategory.RADIO -> radioStations
    }
}

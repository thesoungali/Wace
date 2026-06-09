package com.wace.app.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object UsernameSelection : Screen("username_selection")
    object Home : Screen("home")
    object Channels : Screen("channels")
    object Status : Screen("status")
    object Certification : Screen("certification")
    object AdminPanel : Screen("admin_panel")
    object ChatDetail : Screen("chat_detail/{chatId}") {
        fun createRoute(chatId: String) = "chat_detail/$chatId"
    }
    object ChannelDetail : Screen("channel_detail/{channelId}") {
        fun createRoute(channelId: String) = "channel_detail/$channelId"
    }
}

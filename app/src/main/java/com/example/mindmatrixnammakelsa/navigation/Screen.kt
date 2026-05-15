package com.example.mindmatrixnammakelsa.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object RoleSelection : Screen("role_selection")
    object WorkerRegistration : Screen("worker_registration")
    object WorkerHome : Screen("worker_home")
    object UploadGallery : Screen("upload_gallery")
    object HomeownerSearch : Screen("homeowner_search")
    object WorkerList : Screen("worker_list")
    object WorkerDetail : Screen("worker_detail/{workerUid}") {
        fun createRoute(workerUid: String) = "worker_detail/$workerUid"
    }
    object Rating : Screen("rating/{workerUid}") {
        fun createRoute(workerUid: String) = "rating/$workerUid"
    }
}

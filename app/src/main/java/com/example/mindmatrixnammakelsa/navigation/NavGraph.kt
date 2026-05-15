package com.example.mindmatrixnammakelsa.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.mindmatrixnammakelsa.data.model.UserRole
import com.example.mindmatrixnammakelsa.data.model.Worker
import com.example.mindmatrixnammakelsa.ui.screens.*
import com.example.mindmatrixnammakelsa.ui.viewmodel.AuthUiState
import com.example.mindmatrixnammakelsa.ui.viewmodel.AuthViewModel
import com.example.mindmatrixnammakelsa.ui.viewmodel.HomeownerUiState
import com.example.mindmatrixnammakelsa.ui.viewmodel.HomeownerViewModel
import com.example.mindmatrixnammakelsa.ui.viewmodel.RatingUiState
import com.example.mindmatrixnammakelsa.ui.viewmodel.RatingViewModel
import com.example.mindmatrixnammakelsa.ui.viewmodel.WorkerUiState
import com.example.mindmatrixnammakelsa.ui.viewmodel.WorkerViewModel

@Composable
fun NammaKelsaNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    workerViewModel: WorkerViewModel,
    homeownerViewModel: HomeownerViewModel,
    ratingViewModel: RatingViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val authUiState by authViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashComplete = {
                    if (isAuthenticated) {
                        currentUser?.let { user ->
                            if (user.isOnboarded) {
                                when (user.role) {
                                    UserRole.WORKER -> navController.navigate(Screen.WorkerHome.route)
                                    UserRole.HOMEOWNER -> navController.navigate(Screen.HomeownerSearch.route)
                                    UserRole.NONE -> navController.navigate(Screen.RoleSelection.route)
                                }
                            } else {
                                navController.navigate(Screen.RoleSelection.route)
                            }
                        } ?: navController.navigate(Screen.RoleSelection.route)
                    } else {
                        navController.navigate(Screen.Login.route)
                    }
                }
            )
        }

        // Login Screen
        composable(Screen.Login.route) {
            val authUiState by authViewModel.uiState.collectAsState()

            LaunchedEffect(authUiState) {
                if (authUiState is AuthUiState.Success) {
                    navController.navigate(Screen.RoleSelection.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                uiState = authUiState,
                onLogin = { email, password ->
                    authViewModel.signInWithEmailAndPassword(email, password)
                },
                onSignUp = { email, password ->
                    authViewModel.signUpWithEmailAndPassword(email, password)
                }
            )
        }

        // Role Selection Screen
        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onWorkerSelected = {
                    authViewModel.selectRole(UserRole.WORKER)
                    authViewModel.completeOnboarding()
                    navController.navigate(Screen.WorkerRegistration.route)
                },
                onHomeownerSelected = {
                    authViewModel.selectRole(UserRole.HOMEOWNER)
                    authViewModel.completeOnboarding()
                    navController.navigate(Screen.HomeownerSearch.route)
                }
            )
        }

        // Worker Registration Screen
        composable(Screen.WorkerRegistration.route) {
            val workerUiState by workerViewModel.uiState.collectAsState()
            val isAuthenticated by authViewModel.isAuthenticated.collectAsState()

            LaunchedEffect(isAuthenticated) {
                if (!isAuthenticated) {
                    Log.e("NavGraph", "User not authenticated, redirecting to Login")
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.WorkerRegistration.route) { inclusive = true }
                    }
                }
            }

            LaunchedEffect(workerUiState) {
                if (workerUiState is WorkerUiState.Success) {
                    navController.navigate(Screen.WorkerHome.route) {
                        popUpTo(Screen.WorkerRegistration.route) { inclusive = true }
                    }
                }
            }

            WorkerRegistrationScreen(
                uiState = workerUiState,
                onRegister = { name, skills, dailyRate, locality, phoneNumber, profilePhotoUri ->
                    val uid = authViewModel.getCurrentUserId()
                    Log.d("NavGraph", "onRegister called - uid: $uid, name: $name")
                    if (uid == null) {
                        Log.e("NavGraph", "User not authenticated - cannot create worker profile")
                        return@WorkerRegistrationScreen
                    }
                    workerViewModel.createWorker(
                        uid = uid,
                        name = name,
                        skills = skills,
                        dailyRate = dailyRate,
                        locality = locality,
                        geoPoint = com.google.firebase.firestore.GeoPoint(12.9716, 77.5946), // Default to Bangalore
                        phoneNumber = phoneNumber,
                        profilePhotoUri = profilePhotoUri
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Worker Home Screen
        composable(Screen.WorkerHome.route) {
            val worker by workerViewModel.worker.collectAsState()
            val uid = authViewModel.getCurrentUserId() ?: return@composable

            LaunchedEffect(uid) {
                workerViewModel.loadWorker(uid)
            }

            worker?.let { currentWorker ->
                WorkerHomeScreen(
                    worker = currentWorker,
                    onAvailabilityToggle = { isAvailable ->
                        workerViewModel.updateAvailability(uid, isAvailable)
                    },
                    onUploadGallery = {
                        navController.navigate(Screen.UploadGallery.route)
                    },
                    onLogout = {
                        authViewModel.signOut()
                        navController.navigate(Screen.RoleSelection.route) {
                            popUpTo(Screen.WorkerHome.route) { inclusive = true }
                        }
                    }
                )
            }
        }

        // Upload Gallery Screen
        composable(Screen.UploadGallery.route) {
            val worker by workerViewModel.worker.collectAsState()
            val uid = authViewModel.getCurrentUserId() ?: return@composable

            worker?.let { currentWorker ->
                UploadGalleryScreen(
                    currentGalleryUrls = currentWorker.galleryUrls,
                    onUploadImages = { uris ->
                        uris.forEachIndexed { index, uri ->
                            workerViewModel.uploadGalleryImage(uid, currentWorker.galleryUrls.size + index, uri)
                        }
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // Homeowner Search Screen
        composable(Screen.HomeownerSearch.route) {
            HomeownerSearchScreen(
                onSearch = { skills, maxDistanceKm ->
                    homeownerViewModel.searchWorkers(
                        skills = skills,
                        maxDistanceKm = maxDistanceKm,
                        userLocation = com.google.firebase.firestore.GeoPoint(12.9716, 77.5946), // Default to Bangalore
                        minRating = 0f,
                        onlyAvailable = true
                    )
                    navController.navigate(Screen.WorkerList.route)
                },
                onLogout = {
                    authViewModel.signOut()
                    navController.navigate(Screen.RoleSelection.route) {
                        popUpTo(Screen.HomeownerSearch.route) { inclusive = true }
                    }
                }
            )
        }

        // Worker List Screen
        composable(Screen.WorkerList.route) {
            val searchResults by homeownerViewModel.searchResults.collectAsState()
            val homeownerUiState by homeownerViewModel.uiState.collectAsState()

            WorkerListScreen(
                workers = searchResults,
                isLoading = homeownerUiState is HomeownerUiState.Loading,
                onWorkerClick = { worker ->
                    homeownerViewModel.selectWorker(worker)
                    navController.navigate(Screen.WorkerDetail.createRoute(worker.uid))
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Worker Detail Screen
        composable(
            route = Screen.WorkerDetail.route,
            arguments = listOf(navArgument("workerUid") { type = NavType.StringType })
        ) { backStackEntry ->
            val workerUid = backStackEntry.arguments?.getString("workerUid") ?: return@composable
            val selectedWorker by homeownerViewModel.selectedWorker.collectAsState()
            val homeownerUiState by homeownerViewModel.uiState.collectAsState()

            LaunchedEffect(workerUid) {
                homeownerViewModel.loadWorker(workerUid)
            }

            LaunchedEffect(homeownerUiState) {
                if (homeownerUiState is HomeownerUiState.InquirySent) {
                    navController.popBackStack()
                    homeownerViewModel.resetUiState()
                }
            }

            selectedWorker?.let { worker ->
                val context = androidx.compose.ui.platform.LocalContext.current
                WorkerDetailScreen(
                    worker = worker,
                    onBack = { navController.popBackStack() },
                    onCall = {
                        makePhoneCall(context, worker.phoneNumber)
                    },
                    onWhatsApp = {
                        openWhatsApp(context, worker.phoneNumber)
                    },
                    onSendInquiry = {
                        val homeownerUid = authViewModel.getCurrentUserId() ?: return@WorkerDetailScreen
                        homeownerViewModel.sendInquiry(
                            workerUid = worker.uid,
                            homeownerUid = homeownerUid,
                            homeownerName = "Homeowner",
                            homeownerPhone = "",
                            message = "I'm interested in hiring you for work."
                        )
                    },
                    onRateWorker = {
                        navController.navigate(Screen.Rating.createRoute(worker.uid))
                    }
                )
            }
        }

        // Rating Screen
        composable(
            route = Screen.Rating.route,
            arguments = listOf(navArgument("workerUid") { type = NavType.StringType })
        ) { backStackEntry ->
            val workerUid = backStackEntry.arguments?.getString("workerUid") ?: return@composable
            val selectedWorker by homeownerViewModel.selectedWorker.collectAsState()
            val ratings by ratingViewModel.workerRatings.collectAsState()
            val hasRated by ratingViewModel.hasRated.collectAsState()
            val ratingUiState by ratingViewModel.uiState.collectAsState()
            val homeownerUid = authViewModel.getCurrentUserId() ?: return@composable

            LaunchedEffect(workerUid) {
                ratingViewModel.loadWorkerRatings(workerUid)
                ratingViewModel.checkIfUserRated(workerUid, homeownerUid)
            }

            LaunchedEffect(ratingUiState) {
                if (ratingUiState is RatingUiState.Success) {
                    navController.popBackStack()
                    ratingViewModel.resetUiState()
                }
            }

            selectedWorker?.let { worker ->
                RatingScreen(
                    worker = worker,
                    uiState = ratingUiState,
                    ratings = ratings,
                    hasRated = hasRated,
                    onSubmitRating = { rating, review ->
                        ratingViewModel.submitRating(
                            workerUid = workerUid,
                            homeownerUid = homeownerUid,
                            rating = rating,
                            review = review,
                            currentWorker = worker
                        )
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

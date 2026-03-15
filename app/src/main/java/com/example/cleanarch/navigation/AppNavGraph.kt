package com.example.cleanarch.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cleanarch.feature.notedetail.NoteDetailNavArgs
import com.example.cleanarch.feature.notedetail.NoteDetailScreen
import com.example.cleanarch.feature.notes.NotesScreen

private object Routes {
    const val NOTES = "notes"
    const val NOTE_DETAIL = "notes/{${NoteDetailNavArgs.NOTE_ID}}"

    fun noteDetail(noteId: Long = 0L) = "notes/$noteId"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.NOTES) {
        composable(Routes.NOTES) {
            NotesScreen(
                onAddNote = { navController.navigate(Routes.noteDetail()) },
                onNoteClick = { id -> navController.navigate(Routes.noteDetail(id)) },
            )
        }
        composable(
            route = Routes.NOTE_DETAIL,
            arguments = listOf(
                navArgument(NoteDetailNavArgs.NOTE_ID) { type = NavType.LongType },
            ),
        ) {
            NoteDetailScreen(onNavigateUp = navController::navigateUp)
        }
    }
}

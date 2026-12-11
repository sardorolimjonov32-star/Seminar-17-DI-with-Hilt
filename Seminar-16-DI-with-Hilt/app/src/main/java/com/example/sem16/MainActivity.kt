package com.example.sem16

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sem16.domain.Logger
import com.example.sem16.ui.NotesViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var logger: Logger
    @Inject lateinit var secondLogger: Logger
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        logger.log("MainActivity started; same singleton logger = ${logger === secondLogger}")
        setContent { MaterialTheme { SeminarApp() } }
    }
}

@Composable
private fun SeminarApp() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "notes") {
        composable("notes") { NotesScreen(onOpen = { nav.navigate("note/$it") }) }
        composable("note/{noteId}", arguments = listOf(navArgument("noteId") { type = NavType.LongType })) { entry ->
            Text("Note detail screen. ID: ${entry.arguments?.getLong("noteId")}", modifier = Modifier.padding(24.dp))
        }
    }
}

@Composable
private fun NotesScreen(onOpen: (Long) -> Unit, vm: NotesViewModel = hiltViewModel()) {
    val notes by vm.notes.collectAsState()
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Seminar 16 — Dependency Injection with Hilt", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(title, { title = it }, label = { Text("Note title") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(body, { body = it }, label = { Text("Note body") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { if (title.isNotBlank()) { vm.add(title, body); title = ""; body = "" } }) { Text("Save note") }
        Text("Saved notes", style = MaterialTheme.typography.titleMedium)
        LazyColumn { items(notes) { note -> ListItem(headlineContent = { Text(note.title) }, supportingContent = { Text(note.body) }, modifier = Modifier.fillMaxWidth()) } }
    }
}

package com.manekelsa.app.ui

import android.content.Intent
import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.manekelsa.app.R
import java.util.UUID
import com.manekelsa.app.data.Worker
import com.manekelsa.app.data.WorkerRepository
import com.manekelsa.app.ui.theme.ManeKelsaTheme

private enum class AppMode { RESIDENT, WORKER }

@Composable
fun ManeKelsaApp() {
    ManeKelsaTheme {
        val repository = remember { WorkerRepository() }
        val context = LocalContext.current
        var appMode by rememberSaveable { mutableStateOf(AppMode.RESIDENT) }
        var selectedArea by rememberSaveable { mutableStateOf("") }
        var workers by remember { mutableStateOf(emptyList<Worker>()) }

        DisposableEffect(selectedArea) {
            val listener = repository.observeWorkers(selectedArea) { workers = it }
            onDispose { repository.removeListener(listener) }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.directory_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.directory_subtitle),
                fontSize = 18.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { appMode = AppMode.RESIDENT },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text(
                        text = stringResource(R.string.resident_mode),
                        fontSize = 20.sp
                    )
                }
                Button(
                    onClick = { appMode = AppMode.WORKER },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text(
                        text = stringResource(R.string.worker_mode),
                        fontSize = 20.sp
                    )
                }
            }

            when (appMode) {
                AppMode.RESIDENT -> ResidentScreen(
                    selectedArea = selectedArea,
                    onAreaChanged = { selectedArea = it },
                    workers = workers,
                    onCallClick = { phone -> openDialer(context, phone) },
                    onThumbsUp = { workerId -> repository.addThumbsUp(workerId) }
                )

                AppMode.WORKER -> WorkerScreen(
                    onSave = { repository.saveWorkerProfile(it) },
                    onAvailabilityChanged = { id, available ->
                        repository.setAvailability(id, available)
                    }
                )
            }
        }
    }
}

@Composable
private fun ResidentScreen(
    selectedArea: String,
    onAreaChanged: (String) -> Unit,
    workers: List<Worker>,
    onCallClick: (String) -> Unit,
    onThumbsUp: (String) -> Unit
) {
    val availableWorkers = workers.filter { it.isAvailableToday }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = selectedArea,
            onValueChange = onAreaChanged,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.enter_area)) }
        )
        Text(
            text = stringResource(R.string.available_workers),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        if (availableWorkers.isEmpty()) {
            Text(
                text = stringResource(R.string.no_available_workers),
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(availableWorkers, key = { it.id }) { worker ->
                    WorkerCard(
                        worker = worker,
                        onCallClick = onCallClick,
                        onThumbsUp = onThumbsUp
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkerScreen(
    onSave: (Worker) -> Unit,
    onAvailabilityChanged: (String, Boolean) -> Unit
) {
    var workerId by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var skill by rememberSaveable { mutableStateOf("") }
    var photoUrl by rememberSaveable { mutableStateOf("") }
    var dailyRate by rememberSaveable { mutableStateOf("") }
    var area by rememberSaveable { mutableStateOf("") }
    var isAvailableToday by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.worker_profile),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = workerId,
            onValueChange = { workerId = it },
            label = { Text(stringResource(R.string.worker_id)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.worker_name)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text(stringResource(R.string.phone_number)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = skill,
            onValueChange = { skill = it },
            label = { Text(stringResource(R.string.skill_type)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = photoUrl,
            onValueChange = { photoUrl = it },
            label = { Text(stringResource(R.string.photo_url)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = dailyRate,
            onValueChange = { dailyRate = it.filter { c -> c.isDigit() } },
            label = { Text(stringResource(R.string.daily_rate)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = area,
            onValueChange = { area = it },
            label = { Text(stringResource(R.string.area_name)) },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.available_today),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Switch(
                checked = isAvailableToday,
                onCheckedChange = {
                    isAvailableToday = it
                    onAvailabilityChanged(workerId, it)
                }
            )
        }

        Button(
            onClick = {
                val id = workerId.trim().ifBlank { UUID.randomUUID().toString() }
                workerId = id
                val profile = Worker(
                    id = id,
                    name = name.trim(),
                    phone = phone.trim(),
                    skill = skill.trim(),
                    photoUrl = photoUrl.trim(),
                    dailyRate = dailyRate.toIntOrNull() ?: 0,
                    area = area.trim(),
                    isAvailableToday = isAvailableToday
                )
                onSave(profile)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = stringResource(R.string.save_profile),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WorkerCard(
    worker: Worker,
    onCallClick: (String) -> Unit,
    onThumbsUp: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (worker.photoUrl.isNotBlank()) {
                    AsyncImage(
                        model = worker.photoUrl,
                        contentDescription = worker.name,
                        modifier = Modifier.size(64.dp)
                    )
                }
                Column {
                    Text(
                        text = worker.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${worker.skill} | ${worker.area}",
                        fontSize = 17.sp
                    )
                    Text(
                        text = "INR ${worker.dailyRate}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = if (worker.isAvailableToday) {
                    stringResource(R.string.available_now)
                } else {
                    stringResource(R.string.not_available)
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onCallClick(worker.phone) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(
                        text = stringResource(R.string.call_now),
                        fontSize = 19.sp
                    )
                }
                Button(
                    onClick = { onThumbsUp(worker.id) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(
                        text = "${stringResource(R.string.thumbs_up)} ${worker.thumbsUpCount}",
                        fontSize = 19.sp
                    )
                }
            }
        }
    }
}

private fun openDialer(context: Context, phone: String) {
    val cleaned = phone.filter { it.isDigit() || it == '+' }
    if (cleaned.isBlank()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
    context.startActivity(intent)
}

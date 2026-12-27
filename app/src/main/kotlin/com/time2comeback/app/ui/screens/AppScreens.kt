package com.time2comeback.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.time2comeback.app.R
import com.time2comeback.app.domain.model.AddSubjectResult
import com.time2comeback.app.domain.model.StudySubject
import com.time2comeback.app.domain.repository.GeminiConnectionResult
import com.time2comeback.app.domain.repository.ThemeMode
import com.time2comeback.app.domain.repository.TutorAnswer
import com.time2comeback.app.domain.repository.TutorTurn
import com.time2comeback.app.ui.components.T2CCard
import com.time2comeback.app.ui.components.T2CEmptyState
import com.time2comeback.app.ui.components.T2CPageTitle
import com.time2comeback.app.ui.components.T2CPrimaryButton
import com.time2comeback.app.ui.components.T2CSectionHeader
import com.time2comeback.app.ui.navigation.AppDestination
import com.time2comeback.app.ui.state.AppUiState
import com.time2comeback.app.ui.state.AppViewModel
import com.time2comeback.app.ui.state.OnboardingError
import com.time2comeback.app.ui.state.PlannerViewModel
import com.time2comeback.app.ui.state.TutorViewModel
import com.time2comeback.app.ui.theme.LocalT2CExtendedColors
import java.time.LocalDate

@Composable
fun OnboardingScreen(
    viewModel: AppViewModel,
    onSaved: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var school by rememberSaveable { mutableStateOf("") }
    var grade by rememberSaveable { mutableStateOf("") }
    var board by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf("EN") }
    var subjectInput by rememberSaveable { mutableStateOf("") }
    var localSubjectError by remember { mutableStateOf(false) }
    val subjects = remember { mutableStateListOf<String>() }
    val error by viewModel.onboardingError.collectAsState()
    val addSubjectAccessibilityLabel = stringResource(R.string.add_subject)

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        T2CPageTitle(
            title = stringResource(R.string.welcome_title),
            subtitle = stringResource(R.string.welcome_body)
        )

        T2CCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(stringResource(R.string.student_profile), style = MaterialTheme.typography.titleLarge)
                T2CTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = stringResource(R.string.profile_name_label),
                    hint = stringResource(R.string.profile_name_hint),
                    singleLine = true
                )
                T2CTextField(
                    value = school,
                    onValueChange = { school = it },
                    label = stringResource(R.string.profile_school_label),
                    hint = stringResource(R.string.profile_school_hint),
                    singleLine = true
                )
                T2CTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = stringResource(R.string.grade_label),
                    hint = stringResource(R.string.grade_hint),
                    singleLine = true
                )
                T2CTextField(
                    value = board,
                    onValueChange = { board = it },
                    label = stringResource(R.string.board_label),
                    hint = stringResource(R.string.board_hint),
                    singleLine = true
                )
            }
        }

        T2CCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.language_title), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = language == "EN",
                        onClick = { language = "EN" },
                        label = { Text(stringResource(R.string.language_english)) }
                    )
                    FilterChip(
                        selected = language == "HI",
                        onClick = { language = "HI" },
                        label = { Text(stringResource(R.string.language_hindi)) }
                    )
                }
            }
        }

        T2CCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.subjects_title), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.onboarding_subject_hint),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subjectInput,
                        onValueChange = { subjectInput = it; localSubjectError = false },
                        modifier = Modifier.weight(1f),
                        label = { Text(stringResource(R.string.subject_name_label)) },
                        placeholder = { Text(stringResource(R.string.subject_name_hint)) },
                        singleLine = true
                    )
                    IconButton(
                        onClick = {
                            val clean = subjectInput.trim()
                            if (clean.isBlank() || subjects.any { it.equals(clean, ignoreCase = true) }) {
                                localSubjectError = true
                            } else {
                                subjects.add(clean)
                                subjectInput = ""
                            }
                        },
                        modifier = Modifier.size(52.dp).semantics {
                            contentDescription = addSubjectAccessibilityLabel
                        }
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                if (localSubjectError) {
                    Text(stringResource(R.string.subject_duplicate_error), color = MaterialTheme.colorScheme.error)
                }
                if (subjects.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        subjects.forEach { subject ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(subject, style = MaterialTheme.typography.bodyLarge)
                                IconButton(onClick = { subjects.remove(subject) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.subject_removed))
                                }
                            }
                        }
                    }
                }
            }
        }

        error?.let { onboardingError ->
            val message = when (onboardingError) {
                OnboardingError.NameRequired -> stringResource(R.string.name_required)
                OnboardingError.GradeRequired -> stringResource(R.string.grade_required)
                OnboardingError.BoardRequired -> stringResource(R.string.board_required)
                OnboardingError.SubjectRequired -> stringResource(R.string.subject_minimum)
                OnboardingError.DuplicateSubject -> stringResource(R.string.subject_duplicate_error)
                OnboardingError.SaveFailed -> stringResource(R.string.onboarding_save_error)
            }
            Text(message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 4.dp))
        }
        T2CPrimaryButton(
            text = stringResource(R.string.finish_setup),
            onClick = {
                viewModel.saveOnboarding(name, school, grade, board, language, subjects.toList(), onSaved)
            },
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            stringResource(R.string.offline_note),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun HomeScreen(
    state: AppUiState,
    onNavigate: (AppDestination) -> Unit,
    viewModel: AppViewModel
) {
    var showAddSubject by rememberSaveable { mutableStateOf(false) }
    var subjectInput by rememberSaveable { mutableStateOf("") }
    var subjectMessage by remember { mutableStateOf<String?>(null) }
    val subjectAddedText = stringResource(R.string.subject_added)
    val subjectDuplicateText = stringResource(R.string.subject_duplicate_error)
    val subjectRequiredText = stringResource(R.string.subject_required)
    val subjectSaveErrorText = stringResource(R.string.subject_save_error)
    val profile = state.profile
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.home_greeting), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(profile?.name.orEmpty(), style = MaterialTheme.typography.headlineSmall)
            }
            IconButton(
                onClick = { onNavigate(AppDestination.PROFILE) },
                modifier = Modifier.size(48.dp).clip(CircleShape)
            ) {
                Icon(Icons.Outlined.PersonOutline, contentDescription = stringResource(R.string.home_profile_action))
            }
        }

        T2CCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.home_focus_title), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.home_focus_body),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = { onNavigate(AppDestination.PLANNER) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.planner_title))
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Outlined.ArrowForward, contentDescription = null)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.home_subjects_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { showAddSubject = true }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.home_add_subject))
                }
            }
            if (state.subjects.isEmpty()) {
                T2CCard {
                    T2CEmptyState(
                        title = stringResource(R.string.home_empty_subjects),
                        body = stringResource(R.string.subjects_body),
                        actionLabel = stringResource(R.string.home_add_subject),
                        onAction = { showAddSubject = true }
                    )
                }
            } else {
                state.subjects.forEach { subject ->
                    SubjectCard(subject = subject, onClick = { onNavigate(AppDestination.SUBJECT_DETAIL) })
                }
            }
            subjectMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        }

        T2CCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.route_api_key), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(if (state.apiKeyConfigured) R.string.key_configured_label else R.string.key_not_configured_label),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                TextButton(onClick = { onNavigate(AppDestination.API_KEY) }) { Text(stringResource(R.string.settings_title)) }
            }
        }
    }

    if (showAddSubject) {
        AlertDialog(
            onDismissRequest = { showAddSubject = false; subjectInput = "" },
            title = { Text(stringResource(R.string.add_subject)) },
            text = {
                T2CTextField(
                    value = subjectInput,
                    onValueChange = { subjectInput = it },
                    label = stringResource(R.string.subject_name_label),
                    hint = stringResource(R.string.subject_name_hint),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.addSubject(subjectInput) { result ->
                            when (result) {
                                AddSubjectResult.ADDED -> {
                                    subjectMessage = subjectAddedText
                                    showAddSubject = false
                                    subjectInput = ""
                                }
                                AddSubjectResult.DUPLICATE -> subjectMessage = subjectDuplicateText
                                AddSubjectResult.EMPTY -> subjectMessage = subjectRequiredText
                                AddSubjectResult.FAILED -> subjectMessage = subjectSaveErrorText
                            }
                        }
                    }
                ) { Text(stringResource(R.string.add_subject)) }
            },
            dismissButton = { TextButton(onClick = { showAddSubject = false }) { Text(stringResource(R.string.back)) } }
        )
    }
}

@Composable
private fun SubjectCard(subject: StudySubject, onClick: () -> Unit) {
    T2CCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(subject.name, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.route_syllabus), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onClick) {
                Text(stringResource(R.string.continue_label))
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Outlined.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
fun PlannerScreen(viewModel: PlannerViewModel) {
    val tasks by viewModel.tasks.collectAsState()
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        T2CPageTitle(
            title = stringResource(R.string.planner_title),
            subtitle = stringResource(R.string.planner_subtitle)
        )
        T2CCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(LocalDate.now().toString(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.task_count, tasks.size), style = MaterialTheme.typography.titleLarge)
                if (tasks.isNotEmpty()) {
                    val completed = tasks.count { it.done }
                    Text(
                        stringResource(R.string.task_done) + " · $completed/${tasks.size}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (tasks.isEmpty()) {
            T2CCard {
                T2CEmptyState(
                    title = stringResource(R.string.task_empty_title),
                    body = stringResource(R.string.task_empty_body),
                    actionLabel = stringResource(R.string.add_task),
                    onAction = { showAddDialog = true }
                )
            }
        } else {
            tasks.forEach { task ->
                T2CCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = task.done, onCheckedChange = { viewModel.toggle(task.id, it) })
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(task.title, style = MaterialTheme.typography.titleMedium)
                            task.durationMinutes?.let { Text(stringResource(R.string.task_duration_minutes, it), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                        IconButton(onClick = { viewModel.remove(task.id) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.remove_task))
                        }
                    }
                }
            }
            T2CPrimaryButton(text = stringResource(R.string.add_task), onClick = { showAddDialog = true })
        }
    }

    if (showAddDialog) {
        var title by rememberSaveable { mutableStateOf("") }
        var duration by rememberSaveable { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(stringResource(R.string.add_task)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    T2CTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = stringResource(R.string.task_title_label),
                        hint = stringResource(R.string.task_title_hint),
                        singleLine = true
                    )
                    T2CTextField(
                        value = duration,
                        onValueChange = { duration = it.filter(Char::isDigit) },
                        label = stringResource(R.string.task_duration_label),
                        hint = stringResource(R.string.task_duration_hint),
                        keyboardType = KeyboardType.Number,
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.addTask(title, duration.toIntOrNull())
                        showAddDialog = false
                    },
                    enabled = title.isNotBlank()
                ) { Text(stringResource(R.string.add_task)) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text(stringResource(R.string.back)) } }
        )
    }
}

@Composable
fun TutorScreen(
    state: AppUiState,
    viewModel: TutorViewModel,
    onConfigureKey: () -> Unit
) {
    val tutorState by viewModel.state.collectAsState()
    var message by rememberSaveable { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        T2CPageTitle(
            title = stringResource(R.string.tutor_welcome_title),
            subtitle = stringResource(R.string.tutor_welcome_body)
        )
        Text(
            stringResource(R.string.tutor_privacy_notice),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        if (!state.apiKeyConfigured) {
            T2CCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.tutor_missing_key), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    T2CPrimaryButton(stringResource(R.string.tutor_configure_key), onConfigureKey)
                }
            }
        }
        if (tutorState.turns.isEmpty()) {
            T2CCard {
                T2CEmptyState(
                    title = stringResource(R.string.tutor_welcome_title),
                    body = stringResource(R.string.tutor_welcome_body)
                )
            }
        } else {
            tutorState.turns.forEach { turn -> TutorMessage(turn) }
        }
        when (val result = tutorState.lastAnswer) {
            TutorAnswer.MissingApiKey -> InlineNotice(stringResource(R.string.tutor_missing_key), isError = true)
            TutorAnswer.Offline -> InlineNotice(stringResource(R.string.tutor_request_failed), isError = true)
            TutorAnswer.EmptyResponse -> InlineNotice(stringResource(R.string.tutor_empty_response), isError = true)
            is TutorAnswer.ServiceError -> InlineNotice(stringResource(R.string.tutor_service_error, result.statusCode), isError = true)
            is TutorAnswer.Success, null -> Unit
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                enabled = state.apiKeyConfigured && !tutorState.isSending,
                placeholder = { Text(stringResource(R.string.tutor_message_hint)) },
                shape = RoundedCornerShape(24.dp),
                maxLines = 3
            )
            Button(
                onClick = {
                    viewModel.send(message, state.preferences.uiLanguage)
                    message = ""
                },
                enabled = state.apiKeyConfigured && message.isNotBlank() && !tutorState.isSending,
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                if (tutorState.isSending) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Outlined.ArrowForward, contentDescription = stringResource(R.string.tutor_send))
                }
            }
        }
        Text(stringResource(R.string.offline_note), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TutorMessage(turn: TutorTurn) {
    val isStudent = turn.role == "user"
    T2CCard {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(if (isStudent) R.string.student_profile else R.string.nav_tutor),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(turn.text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun SettingsScreen(state: AppUiState, viewModel: AppViewModel, onProfile: () -> Unit, onApi: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        T2CPageTitle(stringResource(R.string.settings_title), stringResource(R.string.settings_subtitle))
        T2CCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.appearance_title), style = MaterialTheme.typography.titleLarge)
                ThemeMode.entries.forEach { mode ->
                    val label = when (mode) {
                        ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                        ThemeMode.DARK -> stringResource(R.string.theme_dark)
                        ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = state.preferences.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) }
                        )
                        Text(label, modifier = Modifier.weight(1f))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.reduce_motion), modifier = Modifier.weight(1f))
                    Switch(
                        checked = state.preferences.reduceMotion,
                        onCheckedChange = viewModel::setReduceMotion
                    )
                }
            }
        }
        T2CCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.language_title_settings), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = state.preferences.uiLanguage == "EN",
                        onClick = { viewModel.setLanguage("EN") },
                        label = { Text(stringResource(R.string.language_english)) }
                    )
                    FilterChip(
                        selected = state.preferences.uiLanguage == "HI",
                        onClick = { viewModel.setLanguage("HI") },
                        label = { Text(stringResource(R.string.language_hindi)) }
                    )
                }
            }
        }
        T2CActionCard(
            title = stringResource(R.string.profile_title),
            body = stringResource(R.string.home_profile_action),
            action = stringResource(R.string.continue_label),
            onClick = onProfile
        )
        T2CActionCard(
            title = stringResource(R.string.route_api_key),
            body = stringResource(if (state.apiKeyConfigured) R.string.api_key_saved_status else R.string.api_key_not_saved_status),
            action = stringResource(R.string.gemini_title),
            onClick = onApi
        )
    }
}

@Composable
fun ApiKeyScreen(state: AppUiState, viewModel: AppViewModel) {
    // Keep the secret only in composition memory; never serialize it into saved instance state.
    var key by remember { mutableStateOf("") }
    var showKey by rememberSaveable { mutableStateOf(false) }
    val result by viewModel.apiKeyResult.collectAsState()
    val saveSucceeded by viewModel.apiKeySaveSucceeded.collectAsState()
    val busy by viewModel.apiKeyBusy.collectAsState()
    DisposableEffect(Unit) {
        onDispose { key = "" }
    }
    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        T2CPageTitle(stringResource(R.string.gemini_title), stringResource(R.string.api_setup_subtitle))
        T2CCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    stringResource(if (state.apiKeyConfigured) R.string.api_key_saved_status else R.string.api_key_not_saved_status),
                    color = if (state.apiKeyConfigured) LocalT2CExtendedColors.current.success else MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it; viewModel.clearApiKeyResult() },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.gemini_key_label)) },
                    placeholder = { Text(stringResource(R.string.gemini_key_hint)) },
                    singleLine = true,
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { showKey = !showKey }) {
                            Text(stringResource(if (showKey) R.string.hide_key else R.string.show_key))
                        }
                    }
                )
                Text(stringResource(R.string.api_key_privacy), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                T2CPrimaryButton(
                    text = stringResource(R.string.save_key),
                    onClick = { if (key.isNotBlank()) viewModel.saveApiKey(key) },
                    enabled = key.isNotBlank(),
                    loading = busy
                )
                Button(
                    onClick = { if (key.isNotBlank()) viewModel.testApiKey(key) },
                    enabled = key.isNotBlank() && !busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text(stringResource(R.string.test_connection)) }
                if (state.apiKeyConfigured) {
                    TextButton(
                        onClick = {
                            viewModel.removeApiKey()
                            key = ""
                            showKey = false
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(stringResource(R.string.clear_key), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        saveSucceeded?.let { success ->
            InlineNotice(
                text = stringResource(if (success) R.string.api_save_success else R.string.api_save_error),
                isError = !success
            )
        }
        when (val connection = result) {
            GeminiConnectionResult.Success -> InlineNotice(stringResource(R.string.api_test_success), isError = false)
            GeminiConnectionResult.InvalidKey -> InlineNotice(stringResource(R.string.api_invalid_key), isError = true)
            GeminiConnectionResult.Offline -> InlineNotice(stringResource(R.string.api_offline), isError = true)
            is GeminiConnectionResult.ServiceError -> InlineNotice(stringResource(R.string.api_service_error, connection.statusCode), isError = true)
            null -> Unit
        }
    }
}

@Composable
fun ProfileScreen(state: AppUiState, viewModel: AppViewModel) {
    val profile = state.profile
    var name by rememberSaveable(profile?.name) { mutableStateOf(profile?.name.orEmpty()) }
    var school by rememberSaveable(profile?.school) { mutableStateOf(profile?.school.orEmpty()) }
    var grade by rememberSaveable(profile?.grade) { mutableStateOf(profile?.grade.orEmpty()) }
    var board by rememberSaveable(profile?.board) { mutableStateOf(profile?.board.orEmpty()) }
    var saved by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        T2CPageTitle(stringResource(R.string.profile_title), stringResource(R.string.profile_edit_title))
        T2CCard {
            Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                T2CTextField(name, { name = it; saved = false }, stringResource(R.string.profile_name_label), stringResource(R.string.profile_name_hint))
                T2CTextField(school, { school = it; saved = false }, stringResource(R.string.profile_school_label), stringResource(R.string.profile_school_hint))
                T2CTextField(grade, { grade = it; saved = false }, stringResource(R.string.grade_label), stringResource(R.string.grade_hint))
                T2CTextField(board, { board = it; saved = false }, stringResource(R.string.board_label), stringResource(R.string.board_hint))
                T2CPrimaryButton(
                    text = stringResource(R.string.profile_save),
                    onClick = { viewModel.updateProfile(name, school, grade, board); saved = true },
                    enabled = name.isNotBlank() && grade.isNotBlank() && board.isNotBlank()
                )
            }
        }
        if (saved) Text(stringResource(R.string.profile_saved), color = LocalT2CExtendedColors.current.success)
        T2CSectionHeader(stringResource(R.string.home_subjects_title))
        state.subjects.forEach { subject ->
            T2CCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(subject.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { viewModel.removeSubject(subject.id) }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.subject_removed))
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        T2CPageTitle(stringResource(R.string.about_title), stringResource(R.string.tagline))
        T2CCard { Text(stringResource(R.string.about_body), style = MaterialTheme.typography.bodyLarge) }
        T2CCard { Text(stringResource(R.string.offline_note), color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
fun UnavailableDestinationScreen(title: String, onHome: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        T2CPageTitle(title)
        T2CCard {
            T2CEmptyState(
                title = stringResource(R.string.feature_unavailable_title),
                body = stringResource(R.string.feature_unavailable_body),
                actionLabel = stringResource(R.string.feature_unavailable_action),
                onAction = onHome
            )
        }
    }
}

@Composable
private fun T2CTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    hint: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(hint) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Composable
private fun InlineNotice(text: String, isError: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun T2CActionCard(title: String, body: String, action: String, onClick: () -> Unit) {
    T2CCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(action) }
        }
    }
}

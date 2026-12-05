package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ExamLanguage
import com.example.data.model.StudentProfile
import com.example.ui.components.SkyBlueGradientBanner
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SkyBlueBright
import com.example.ui.theme.SkyBlueMuted
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StudentRegistrationScreen(
    initialName: String,
    initialSemester: String,
    initialRoll: String,
    initialLanguage: ExamLanguage,
    existingStudents: List<StudentProfile>,
    activeStudentId: String,
    onSelectExistingStudent: (String) -> Unit,
    onSave: (fullName: String, semester: String, rollNumber: String, language: ExamLanguage, asNewStudent: Boolean) -> Unit,
    onSwitchRole: () -> Unit,
    isCloudConnected: Boolean = false
) {
    BackHandler { onSwitchRole() }

    var fullName by remember(initialName, activeStudentId) { mutableStateOf(initialName) }
    var semester by remember(initialSemester, activeStudentId) {
        mutableStateOf(initialSemester.ifBlank { "Semester 1" })
    }
    var rollNumber by remember(initialRoll, activeStudentId) { mutableStateOf(initialRoll) }
    var selectedLang by remember(initialLanguage, activeStudentId) { mutableStateOf(initialLanguage) }
    var registerAsNew by remember(activeStudentId) { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val semesterPresets = listOf(
        "Semester 1", "Semester 2", "Semester 3", "Semester 4",
        "Semester 5", "Semester 6", "Class XI", "Class XII"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Student Registration",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = onSwitchRole,
                    modifier = Modifier.testTag("registration_switch_role_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = "Switch Role",
                        tint = SkyBluePrimary
                    )
                    Text(" Switch Role", color = SkyBlueBright)
                }
            }

            SkyBlueGradientBanner(
                badge = "VIDYASAGAR INSTITUTE",
                title = "Enter Scholar Details",
                subtitle = "No sign-in needed. Your Full Name and Semester appear on exam sheets and Merit Lists."
            )

            if (!isCloudConnected && existingStudents.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Quick Switch Registered Scholar",
                        style = MaterialTheme.typography.labelMedium,
                        color = SkyBlueBright
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        existingStudents.forEach { s ->
                            FilterChip(
                                selected = !registerAsNew && s.userId == activeStudentId,
                                onClick = {
                                    registerAsNew = false
                                    onSelectExistingStudent(s.userId)
                                },
                                label = { Text("${s.fullName} (${s.semester})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SkyBlueMuted,
                                    selectedLabelColor = SkyBlueBright
                                )
                            )
                        }
                        FilterChip(
                            selected = registerAsNew,
                            onClick = {
                                registerAsNew = true
                                fullName = ""
                                rollNumber = ""
                            },
                            label = { Text("+ New Student") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SkyBlueMuted,
                                selectedLabelColor = SkyBlueBright
                            )
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; validationError = null },
                        label = { Text("Full Name *") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SkyBluePrimary,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedLabelColor = SkyBlueBright
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_full_name_input")
                    )

                    OutlinedTextField(
                        value = semester,
                        onValueChange = { semester = it; validationError = null },
                        label = { Text("Semester / Class *") },
                        leadingIcon = { Icon(Icons.Filled.School, contentDescription = null) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SkyBluePrimary,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedLabelColor = SkyBlueBright
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_semester_input")
                    )

                    Text(
                        text = "Quick Select Semester",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        semesterPresets.chunked(4).forEach { rowItems ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowItems.forEach { sem ->
                                    FilterChip(
                                        selected = semester == sem,
                                        onClick = { semester = sem },
                                        label = {
                                            Text(
                                                text = sem.replace("Semester ", "Sem "),
                                                maxLines = 1
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SkyBlueMuted,
                                            selectedLabelColor = SkyBlueBright
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = rollNumber,
                        onValueChange = { rollNumber = it },
                        label = { Text("Roll / Registration No. (Optional)") },
                        leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SkyBluePrimary,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedLabelColor = SkyBlueBright
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_roll_input")
                    )

                    Text(
                        text = "Preferred Exam Language",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ExamLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = selectedLang == lang,
                                onClick = { selectedLang = lang },
                                label = { Text("${lang.displayName} (${lang.nativeLabel})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SkyBlueMuted,
                                    selectedLabelColor = SkyBlueBright
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (validationError != null) {
                        Text(
                            text = validationError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            if (fullName.trim().isEmpty()) {
                                validationError = "Please enter your Full Name."
                                return@Button
                            }
                            if (semester.trim().isEmpty()) {
                                validationError = "Please enter your Semester."
                                return@Button
                            }
                            onSave(fullName, semester, rollNumber, selectedLang, registerAsNew)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SkyBluePrimary,
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("student_register_submit_button")
                    ) {
                        Text(
                            text = "Continue to Student Dashboard",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

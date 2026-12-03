package com.example.studentrecords.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studentrecords.StudentViewModel
import com.example.studentrecords.data.Student
import com.example.studentrecords.util.validateStudent

@Composable
fun EditStudentScreen(viewModel: StudentViewModel, studentId: Int, onDone: () -> Unit) {
    var student by remember { mutableStateOf<Student?>(null) }
    var name by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var yearText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(studentId) {
        viewModel.getStudent(studentId)?.let {
            student = it
            name = it.name
            course = it.course
            yearText = it.yearLevel.toString()
        }
    }

    Column(
        modifier = Modifier.systemBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Edit student", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = course,
            onValueChange = { course = it },
            label = { Text("Course") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = yearText,
            onValueChange = { yearText = it },
            label = { Text("Year level") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val message = validateStudent(name, course, yearText)
                if (message != null) {
                    error = message
                } else {
                    student?.let {
                        viewModel.updateStudent(
                            it.copy(
                                name = name.trim(),
                                course = course.trim(),
                                yearLevel = yearText.trim().toInt()
                            )
                        )
                    }
                    onDone()
                }
            }) { Text("Save") }

            OutlinedButton(onClick = onDone) { Text("Cancel") }

            OutlinedButton(onClick = { showDelete = true }) { Text("Delete") }
        }
    }

    if (showDelete) {
        DeleteConfirmDialog(
            studentName = name,
            onConfirm = {
                student?.let { viewModel.deleteStudent(it) }
                showDelete = false
                onDone()
            },
            onDismiss = { showDelete = false }
        )
    }
}
package com.example.lab7

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

class CourseDetailsActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "Course List",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color(0xFF4CAF50)
                                )
                            )
                        }
                    ) { innerPadding ->
                        Column(modifier = Modifier.padding(innerPadding)) {
                            Text(
                                text = "Danh sách khóa học",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                textAlign = TextAlign.Center,
                                style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            )

                            val courseList = remember { mutableStateListOf<Course>() }
                            val context = LocalContext.current
                            LaunchedEffect(Unit) {
                                fetchCoursesFromFirebase(context, courseList)
                            }

                            FirebaseUI(context, courseList)
                        }
                    }
                }
            }
        }
    }

    private fun fetchCoursesFromFirebase(context: Context, courseList: SnapshotStateList<Course>) {
        val db = FirebaseFirestore.getInstance()
        db.collection("Courses")
            .get()
            .addOnSuccessListener { querySnapshot ->
                courseList.clear()
                if (!querySnapshot.isEmpty) {
                    for (document in querySnapshot.documents) {
                        val course = document.toObject(Course::class.java)
                        if (course != null) {
                            course.courseID = document.id
                            courseList.add(course)
                        }
                    }
                } else {
                    Toast.makeText(context, "Không có dữ liệu trong Firestore", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Lỗi tải dữ liệu: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("Firebase", "Lỗi: ", e)
            }
    }

    @Composable
    fun FirebaseUI(context: Context, courseList: SnapshotStateList<Course>) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn {
                itemsIndexed(courseList) { _, course ->
                    Card(
                        onClick = {
                            val intent = Intent(context, UpdateCourse::class.java)
                            intent.putExtra("courseName", course.courseName)
                            intent.putExtra("courseDuration", course.courseDuration)
                            intent.putExtra("courseDescription", course.courseDescription)
                            intent.putExtra("courseID", course.courseID)
                            context.startActivity(intent)
                        },
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = course.courseName,
                                color = Color(0xFF4CAF50),
                                style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Thời lượng: ${course.courseDuration}",
                                style = TextStyle(fontSize = 15.sp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Mô tả: ${course.courseDescription}",
                                style = TextStyle(fontSize = 15.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

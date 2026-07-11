package com.example.taskscheduler

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.work.Data
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var taskDatabase: TaskDatabase
    private lateinit var adapter: ArrayAdapter<String>
    private val taskList = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        taskDatabase = TaskDatabase.getDatabase(this)
        
        requestNotificationPermission()

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val etInterval = findViewById<EditText>(R.id.etInterval)
        val btnSchedule = findViewById<Button>(R.id.btnSchedule)
        val lvTasks = findViewById<ListView>(R.id.lvTasks)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, taskList)
        lvTasks.adapter = adapter

        // Fetch Tasks from database
        lifecycleScope.launch {
            taskDatabase.taskDao().getAllTasksFlow().collectLatest { tasks ->
                taskList.clear()
                for (task in tasks) {
                    taskList.add("${task.title} (Every ${task.intervalMinutes} min)\n${task.description}")
                }
                adapter.notifyDataSetChanged()
            }
        }

        btnSchedule.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDescription.text.toString().trim()
            val intervalStr = etInterval.text.toString().trim()

            if (title.isEmpty() || desc.isEmpty() || intervalStr.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intervalMinutes = intervalStr.toIntOrNull() ?: 15
            if (intervalMinutes < 15) {
                // Android WorkManager enforces a minimum periodic work interval of 15 minutes
                Toast.makeText(this, "Minimum interval allowed is 15 minutes", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val task = Task(title = title, description = desc, intervalMinutes = intervalMinutes)
            
            lifecycleScope.launch {
                taskDatabase.taskDao().insertTask(task)
                scheduleWorkManagerTask(task)
                
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Task automated successfully!", Toast.LENGTH_SHORT).show()
                    etTitle.text.clear()
                    etDescription.text.clear()
                    etInterval.text.clear()
                }
            }
        }
    }

    private fun scheduleWorkManagerTask(task: Task) {
        val workManager = WorkManager.getInstance(applicationContext)

        val inputData = Data.Builder()
            .putString("task_title", task.title)
            .putString("task_desc", task.description)
            .build()

        // Create periodic task
        val workRequest = PeriodicWorkRequestBuilder<TaskWorker>(
            task.intervalMinutes.toLong(),
            TimeUnit.MINUTES
        )
            .setInputData(inputData)
            .build()

        // Enqueue unique periodic work to avoid duplicate schedules
        workManager.enqueueUniquePeriodicWork(
            "task_${task.id}",
            androidx.work.ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
    }
}

package com.budgettracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.budgettracker.adapter.ExpenseAdapter
import com.budgettracker.data.Budget
import com.budgettracker.utils.VoiceInputParser
import com.budgettracker.viewmodel.BudgetViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: BudgetViewModel
    private lateinit var expenseAdapter: ExpenseAdapter

    // UI Components
    private lateinit var fabVoiceInput: FloatingActionButton
    private lateinit var recyclerViewExpenses: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var tvDailySpent: TextView
    private lateinit var tvWeeklySpent: TextView
    private lateinit var tvMonthlySpent: TextView
    private lateinit var progressDaily: ProgressBar
    private lateinit var progressWeekly: ProgressBar
    private lateinit var progressMonthly: ProgressBar

    // Voice input launcher
    private val voiceInputLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) {
                processVoiceInput(matches[0])
            }
        }
    }

    // Permission launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startVoiceInput()
        } else {
            Toast.makeText(this, R.string.permission_required, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Setup toolbar
        setSupportActionBar(findViewById(R.id.toolbar))

        // Initialize UI components
        initializeViews()

        // Setup ViewModel
        viewModel = ViewModelProvider(this)[BudgetViewModel::class.java]

        // Setup RecyclerView
        setupRecyclerView()

        // Observe LiveData
        observeData()

        // Setup FAB click listener
        fabVoiceInput.setOnClickListener {
            checkPermissionAndStartVoiceInput()
        }
    }

    private fun initializeViews() {
        fabVoiceInput = findViewById(R.id.fabVoiceInput)
        recyclerViewExpenses = findViewById(R.id.recyclerViewExpenses)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        tvDailySpent = findViewById(R.id.tvDailySpent)
        tvWeeklySpent = findViewById(R.id.tvWeeklySpent)
        tvMonthlySpent = findViewById(R.id.tvMonthlySpent)
        progressDaily = findViewById(R.id.progressDaily)
        progressWeekly = findViewById(R.id.progressWeekly)
        progressMonthly = findViewById(R.id.progressMonthly)
    }

    private fun setupRecyclerView() {
        expenseAdapter = ExpenseAdapter()
        recyclerViewExpenses.apply {
            adapter = expenseAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun observeData() {
        // Observe expenses
        viewModel.allExpenses.observe(this) { expenses ->
            expenseAdapter.submitList(expenses)
            tvEmptyState.visibility = if (expenses.isEmpty()) View.VISIBLE else View.GONE
            recyclerViewExpenses.visibility = if (expenses.isEmpty()) View.GONE else View.VISIBLE
        }

        // Observe budget and spending
        viewModel.budget.observe(this) { budget ->
            budget?.let { updateBudgetDisplay(it) }
        }

        viewModel.dailySpending.observe(this) {
            viewModel.budget.value?.let { budget -> updateBudgetDisplay(budget) }
        }

        viewModel.weeklySpending.observe(this) {
            viewModel.budget.value?.let { budget -> updateBudgetDisplay(budget) }
        }

        viewModel.monthlySpending.observe(this) {
            viewModel.budget.value?.let { budget -> updateBudgetDisplay(budget) }
        }

        // Observe budget status for warnings
        viewModel.budgetStatus.observe(this) { status ->
            status?.let { checkBudgetWarnings(it) }
        }
    }

    private fun updateBudgetDisplay(budget: Budget) {
        val daily = viewModel.dailySpending.value ?: 0.0
        val weekly = viewModel.weeklySpending.value ?: 0.0
        val monthly = viewModel.monthlySpending.value ?: 0.0

        tvDailySpent.text = "${VoiceInputParser.formatAmount(daily)} / ${VoiceInputParser.formatAmount(budget.dailyLimit)}"
        tvWeeklySpent.text = "${VoiceInputParser.formatAmount(weekly)} / ${VoiceInputParser.formatAmount(budget.weeklyLimit)}"
        tvMonthlySpent.text = "${VoiceInputParser.formatAmount(monthly)} / ${VoiceInputParser.formatAmount(budget.monthlyLimit)}"

        progressDaily.progress = ((daily / budget.dailyLimit) * 100).toInt().coerceIn(0, 100)
        progressWeekly.progress = ((weekly / budget.weeklyLimit) * 100).toInt().coerceIn(0, 100)
        progressMonthly.progress = ((monthly / budget.monthlyLimit) * 100).toInt().coerceIn(0, 100)
    }

    private fun checkBudgetWarnings(status: BudgetViewModel.BudgetStatus) {
        // Show warnings when budget is exceeded or at threshold
        viewModel.budget.value?.let { budget ->
            if (budget.notificationsEnabled) {
                when {
                    status.isOverDailyBudget -> {
                        // Budget exceeded
                    }
                    status.dailyPercentage >= budget.warningThreshold * 100 -> {
                        // Warning threshold reached
                    }
                }
            }
        }
    }

    private fun checkPermissionAndStartVoiceInput() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED -> {
                startVoiceInput()
            }
            else -> {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    private fun startVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_input_hint))
        }

        try {
            voiceInputLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Voice input not supported on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun processVoiceInput(input: String) {
        val expense = VoiceInputParser.parseVoiceInput(input)

        if (expense != null) {
            viewModel.insertExpense(expense)
            Toast.makeText(
                this,
                "${getString(R.string.expense_added)}: ${expense.description} - ${VoiceInputParser.formatAmount(expense.amount)}",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(this, R.string.error_processing_voice, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                showBudgetSettingsDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showBudgetSettingsDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_budget_settings, null)
        val etDailyLimit = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etDailyLimit)
        val etWeeklyLimit = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etWeeklyLimit)
        val etMonthlyLimit = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etMonthlyLimit)

        viewModel.budget.value?.let { budget ->
            etDailyLimit.setText(budget.dailyLimit.toString())
            etWeeklyLimit.setText(budget.weeklyLimit.toString())
            etMonthlyLimit.setText(budget.monthlyLimit.toString())
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.set_budget)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val daily = etDailyLimit.text.toString().toDoubleOrNull() ?: 50.0
                val weekly = etWeeklyLimit.text.toString().toDoubleOrNull() ?: 300.0
                val monthly = etMonthlyLimit.text.toString().toDoubleOrNull() ?: 1200.0

                viewModel.updateBudget(
                    Budget(
                        dailyLimit = daily,
                        weeklyLimit = weekly,
                        monthlyLimit = monthly
                    )
                )
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}

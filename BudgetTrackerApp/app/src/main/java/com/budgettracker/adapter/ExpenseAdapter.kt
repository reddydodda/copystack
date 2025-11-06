package com.budgettracker.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.budgettracker.R
import com.budgettracker.data.Expense
import com.budgettracker.utils.VoiceInputParser
import java.text.SimpleDateFormat
import java.util.*

class ExpenseAdapter : ListAdapter<Expense, ExpenseAdapter.ExpenseViewHolder>(ExpenseDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDescription: TextView = itemView.findViewById(R.id.tvExpenseDescription)
        private val tvCategory: TextView = itemView.findViewById(R.id.tvExpenseCategory)
        private val tvDate: TextView = itemView.findViewById(R.id.tvExpenseDate)
        private val tvAmount: TextView = itemView.findViewById(R.id.tvExpenseAmount)

        fun bind(expense: Expense) {
            tvDescription.text = expense.description
            tvCategory.text = expense.category
            tvAmount.text = VoiceInputParser.formatAmount(expense.amount)
            tvDate.text = formatDate(expense.date)
        }

        private fun formatDate(timestamp: Long): String {
            val calendar = Calendar.getInstance()
            val expenseCalendar = Calendar.getInstance()
            expenseCalendar.timeInMillis = timestamp

            return when {
                isSameDay(calendar, expenseCalendar) -> {
                    "Today, ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))}"
                }
                isYesterday(calendar, expenseCalendar) -> {
                    "Yesterday, ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))}"
                }
                else -> {
                    SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(timestamp))
                }
            }
        }

        private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
            return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                    cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
        }

        private fun isYesterday(today: Calendar, other: Calendar): Boolean {
            val yesterday = today.clone() as Calendar
            yesterday.add(Calendar.DAY_OF_YEAR, -1)
            return isSameDay(yesterday, other)
        }
    }

    class ExpenseDiffCallback : DiffUtil.ItemCallback<Expense>() {
        override fun areItemsTheSame(oldItem: Expense, newItem: Expense): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Expense, newItem: Expense): Boolean {
            return oldItem == newItem
        }
    }
}

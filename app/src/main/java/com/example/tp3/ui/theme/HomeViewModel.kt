package com.example.tp3.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tp3.data.Transaction
import com.example.tp3.data.TransactionRepository
import com.example.tp3.data.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val balance: Long = 0,
    val totalIncome: Long = 0,
    val totalExpense: Long = 0,
    val transactions: List<Transaction> = emptyList()
)

data class FormState(
    val isOpen: Boolean = false,
    val type: TransactionType = TransactionType.DEPENSE,
    val amount: String = "",
    val label: String = ""
) {
    // Enregistrer actif seulement si montant > 0 et libellé non vide
    val canSave: Boolean
        get() = (amount.toLongOrNull() ?: 0L) > 0L && label.isNotBlank()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    // Le solde est calculé ICI (MVVM), pas dans l'écran
    val uiState: StateFlow<HomeUiState> = combine(
        repository.latest,
        repository.totalIncome,
        repository.totalExpense
    ) { latest, income, expense ->
        HomeUiState(
            balance = income - expense,
            totalIncome = income,
            totalExpense = expense,
            transactions = latest
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    // Formulaire : conservé après rotation car stocké dans le ViewModel
    private val _form = MutableStateFlow(FormState())
    val form: StateFlow<FormState> = _form.asStateFlow()

    fun openForm() = _form.update { FormState(isOpen = true) }

    fun closeForm() = _form.update { FormState() }

    fun onTypeChange(type: TransactionType) = _form.update { it.copy(type = type) }

    // Ne garde que les chiffres (12 max pour éviter un dépassement de Long)
    fun onAmountChange(raw: String) =
        _form.update { it.copy(amount = raw.filter { c -> c.isDigit() }.take(12)) }

    fun onLabelChange(label: String) = _form.update { it.copy(label = label.take(40)) }

    fun save() {
        val current = _form.value
        if (!current.canSave) return
        viewModelScope.launch {
            repository.add(
                Transaction(
                    type = current.type,
                    amount = current.amount.toLong(),
                    label = current.label.trim(),
                    date = System.currentTimeMillis()
                )
            )
            closeForm()
        }
    }
}
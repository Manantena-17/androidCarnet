package com.example.tp3.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tp3.data.TransactionType

/**
 * Formulaire "Nouvelle transaction", affiché par-dessus l'écran d'accueil.
 *
 * Cette fonction ne garde aucun état : elle affiche ce que contient [form]
 * (stocké dans le ViewModel) et signale chaque action de l'utilisateur
 * par les fonctions reçues en paramètres.
 *
 * @param form état actuel du formulaire (type, montant, libellé)
 * @param onTypeChange appelée quand l'utilisateur choisit Entrée ou Dépense
 * @param onAmountChange appelée à chaque modification du montant
 * @param onLabelChange appelée à chaque modification du libellé
 * @param onCancel appelée au clic sur "Annuler" ou en touchant à côté du formulaire
 * @param onSave appelée au clic sur "Enregistrer"
 */
@Composable
fun NewTransactionDialog(
    form: FormState,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onLabelChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Nouvelle transaction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // Choix du type : un seul des deux est sélectionné à la fois
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = form.type == TransactionType.ENTREE,
                        onClick = { onTypeChange(TransactionType.ENTREE) },
                        label = { Text("Entrée") }
                    )
                    FilterChip(
                        selected = form.type == TransactionType.DEPENSE,
                        onClick = { onTypeChange(TransactionType.DEPENSE) },
                        label = { Text("Dépense") }
                    )
                }

                // Montant : clavier numérique (le ViewModel garde seulement les chiffres)
                OutlinedTextField(
                    value = form.amount,
                    onValueChange = onAmountChange,
                    label = { Text("Montant (Ar)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Libellé : la touche "Terminé" du clavier ferme la saisie
                OutlinedTextField(
                    value = form.label,
                    onValueChange = onLabelChange,
                    label = { Text("Libellé") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        // "Enregistrer" reste grisé tant que le montant est vide ou nul, ou que le libellé est vide
        confirmButton = {
            TextButton(onClick = onSave, enabled = form.canSave) { Text("Enregistrer") }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Annuler") }
        }
    )
}
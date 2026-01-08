package com.example.procalc

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import net.objecthunter.exp4j.ExpressionBuilder
import java.text.DecimalFormat

data class CalculatorState(
    val expression: String = "",
    val result: String = "",
    val history: List<HistoryItem> = emptyList()
)

data class HistoryItem(
    val expression: String,
    val result: String
)

class CalculatorViewModel : ViewModel() {
    var state by mutableStateOf(CalculatorState())
        private set

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> append(action.number)
            is CalculatorAction.Symbol -> append(action.symbol)
            is CalculatorAction.Clear -> {
                state = state.copy(expression = "", result = "")
            }
            is CalculatorAction.Delete -> {
                if (state.expression.isNotEmpty()) {
                    state = state.copy(expression = state.expression.dropLast(1))
                }
            }
            is CalculatorAction.Calculate -> calculate()
            is CalculatorAction.ClearHistory -> {
                state = state.copy(history = emptyList())
            }
        }
    }

    private fun append(char: String) {
        state = state.copy(expression = state.expression + char)
    }

    private fun calculate() {
        if (state.expression.isEmpty()) return

        try {
            // Replace UI symbols with Math symbols for exp4j
            val expressionStr = state.expression
                .replace("×", "*")
                .replace("÷", "/")
                .replace("√", "sqrt")
                .replace("%", "/100")
            
            // Handle square root parenthesis logic simply for this demo
            // If user typed √9, we convert to sqrt(9) roughly or let user type parenthesis
            // To keep it robust, we assume user uses brackets for functions like sqrt(
            // But let's fix common case: replace "sqrt" with "sqrt(" automatically if needed? 
            // For safety in this generated code, we rely on standard behavior.
            
            // A quick fix for % acting as operator
            // exp4j doesn't support % as standard modulo/percent in the way calculators do directly without config
            // We replaced % with /100 above which works for "50%" -> "50/100" = 0.5
            
            val expression = ExpressionBuilder(expressionStr).build()
            val result = expression.evaluate()
            
            val df = DecimalFormat("#.##########") // Remove trailing zeros
            val formattedResult = df.format(result)
            
            val newHistory = listOf(HistoryItem(state.expression, formattedResult)) + state.history
            
            state = state.copy(
                result = formattedResult,
                history = newHistory
            )
            
        } catch (e: Exception) {
            state = state.copy(result = "Error")
        }
    }
}

sealed class CalculatorAction {
    data class Number(val number: String) : CalculatorAction()
    data class Symbol(val symbol: String) : CalculatorAction()
    object Clear : CalculatorAction()
    object Delete : CalculatorAction()
    object Calculate : CalculatorAction()
    object ClearHistory : CalculatorAction()
}
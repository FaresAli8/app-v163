package com.example.procalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.procalc.ui.theme.ProCalcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProCalcTheme {
                val viewModel = viewModels<CalculatorViewModel>().value
                CalculatorScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel) {
    val state = viewModel.state
    var showHistory by remember { mutableStateOf(false) }
    
    if (showHistory) {
        ModalBottomSheet(onDismissRequest = { showHistory = false }) {
            HistorySheet(
                history = state.history,
                onClear = { viewModel.onAction(CalculatorAction.ClearHistory) }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top Bar Area
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = { showHistory = true },
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "History",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Display Area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = state.expression,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.End,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.result,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                maxLines = 1
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
        Spacer(modifier = Modifier.height(16.dp))

        // Keypad
        val buttonSpacing = 12.dp
        
        Column(verticalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            // Advanced Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                CalcButton(text = "C", color = MaterialTheme.colorScheme.errorContainer, textColor = MaterialTheme.colorScheme.onErrorContainer) {
                    viewModel.onAction(CalculatorAction.Clear)
                }
                CalcButton(text = "(", color = MaterialTheme.colorScheme.secondaryContainer) {
                    viewModel.onAction(CalculatorAction.Symbol("("))
                }
                CalcButton(text = ")", color = MaterialTheme.colorScheme.secondaryContainer) {
                    viewModel.onAction(CalculatorAction.Symbol(")"))
                }
                CalcButton(text = "÷", color = MaterialTheme.colorScheme.secondaryContainer) {
                    viewModel.onAction(CalculatorAction.Symbol("/")) // Mapping logic handles symbol
                }
            }

            // Row 7 8 9 X
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                CalcButton(text = "7") { viewModel.onAction(CalculatorAction.Number("7")) }
                CalcButton(text = "8") { viewModel.onAction(CalculatorAction.Number("8")) }
                CalcButton(text = "9") { viewModel.onAction(CalculatorAction.Number("9")) }
                CalcButton(text = "×", color = MaterialTheme.colorScheme.secondaryContainer) {
                    viewModel.onAction(CalculatorAction.Symbol("*"))
                }
            }

            // Row 4 5 6 -
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                CalcButton(text = "4") { viewModel.onAction(CalculatorAction.Number("4")) }
                CalcButton(text = "5") { viewModel.onAction(CalculatorAction.Number("5")) }
                CalcButton(text = "6") { viewModel.onAction(CalculatorAction.Number("6")) }
                CalcButton(text = "-", color = MaterialTheme.colorScheme.secondaryContainer) {
                    viewModel.onAction(CalculatorAction.Symbol("-"))
                }
            }

            // Row 1 2 3 +
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                CalcButton(text = "1") { viewModel.onAction(CalculatorAction.Number("1")) }
                CalcButton(text = "2") { viewModel.onAction(CalculatorAction.Number("2")) }
                CalcButton(text = "3") { viewModel.onAction(CalculatorAction.Number("3")) }
                CalcButton(text = "+", color = MaterialTheme.colorScheme.secondaryContainer) {
                    viewModel.onAction(CalculatorAction.Symbol("+"))
                }
            }

            // Row . 0 DEL =
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                CalcButton(text = ".") { viewModel.onAction(CalculatorAction.Symbol(".")) }
                CalcButton(text = "0") { viewModel.onAction(CalculatorAction.Number("0")) }
                CalcButton(icon = Icons.Default.Backspace, color = MaterialTheme.colorScheme.secondaryContainer) {
                    viewModel.onAction(CalculatorAction.Delete)
                }
                CalcButton(text = "=", color = MaterialTheme.colorScheme.primary, textColor = MaterialTheme.colorScheme.onPrimary) {
                    viewModel.onAction(CalculatorAction.Calculate)
                }
            }
            
            // Extra Sci Row
             Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
            ) {
                 CalcButton(text = "√", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.tertiaryContainer) {
                    viewModel.onAction(CalculatorAction.Symbol("sqrt("))
                }
                 CalcButton(text = "^", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.tertiaryContainer) {
                    viewModel.onAction(CalculatorAction.Symbol("^"))
                }
                 CalcButton(text = "%", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.tertiaryContainer) {
                    viewModel.onAction(CalculatorAction.Symbol("%"))
                }
            }
        }
    }
}

@Composable
fun RowScope.CalcButton(
    text: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceVariant,
    textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .weight(1f)
            .aspectRatio(1.3f) // Slightly wider than tall
            .clip(RoundedCornerShape(24.dp))
            .background(color)
            .clickable { onClick() }
    ) {
        if (text != null) {
            Text(
                text = text,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor
            )
        }
    }
}

@Composable
fun HistorySheet(history: List<HistoryItem>, onClear: () -> Unit) {
    Column(modifier = Modifier.padding(16.dp).fillMaxHeight(0.5f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.history_title),
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = onClear) {
                Text(stringResource(R.string.clear_history))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        
        if (history.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.no_history),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn {
                items(history) { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = item.expression,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "= ${item.result}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Divider(modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}
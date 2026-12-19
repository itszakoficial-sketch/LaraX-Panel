package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ChromeLight
import com.example.ui.theme.ChromeMid
import com.example.ui.theme.Exo2FontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VoidBlack

/**
 * Full-screen Login layout matching image 1 pixel-for-pixel:
 * Pure black backdrop + chamfered Key... input + chamfered CONFIRMAR button.
 */
@Composable
fun LoginScreen(
    keyInput: String,
    loginError: Boolean = false,
    onKeyChange: (String) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // Chamfered Key... input field
            CyberChromeFrame(
                height = 60.dp,
                cutSize = 14.dp,
                doubleBevel = false,
                isAccent = loginError,
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KeyIcon(
                        tint = PureWhite,
                        modifier = Modifier.size(30.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .width(1.2.dp)
                            .height(26.dp)
                            .background(PureWhite.copy(alpha = 0.85f)),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (keyInput.isEmpty()) {
                            Text(
                                text = "Key...",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = Color(0xFF9E9E9E),
                                    fontFamily = Exo2FontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 20.sp,
                                ),
                            )
                        }
                        BasicTextField(
                            value = keyInput,
                            onValueChange = onKeyChange,
                            singleLine = true,
                            cursorBrush = SolidColor(PureWhite),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = PureWhite,
                                fontFamily = Exo2FontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 19.sp,
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onConfirm() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("key_input_field"),
                        )
                    }
                }
            }

            // Chamfered CONFIRMAR button
            CyberChromeFrame(
                height = 64.dp,
                cutSize = 16.dp,
                doubleBevel = false,
                isAccent = true,
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_key_button"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 24.dp),
                ) {
                    CheckCircleIcon(
                        tint = PureWhite,
                        modifier = Modifier.size(34.dp),
                    )
                    Spacer(modifier = Modifier.width(18.dp))
                    Text(
                        text = "CONFIRMAR",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = Exo2FontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 22.sp,
                            letterSpacing = 0.8.sp,
                            color = PureWhite,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Single continuous chamfered outer frame containing 6 evenly spaced digit boxes
 * matching the bottom of Image 2.
 */
@Composable
fun PinDigitInputRow(
    digits: List<String>,
    selectedIndex: Int,
    onDigitChanged: (Int, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequesters = remember { List(6) { FocusRequester() } }

    CyberChromeFrame(
        modifier = modifier,
        height = 66.dp,
        cutSize = 15.dp,
        doubleBevel = false,
        isAccent = false,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (i in 0 until 6) {
                val boxShape = RoundedCornerShape(8.dp)
                val isFocused = i == selectedIndex
                val hasValue = digits[i].isNotEmpty()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(boxShape)
                        .background(Color(0xFF040404))
                        .border(
                            width = if (isFocused || hasValue) 1.5.dp else 1.2.dp,
                            color = if (isFocused) PureWhite else if (hasValue) ChromeLight else ChromeMid,
                            shape = boxShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicTextField(
                        value = digits[i],
                        onValueChange = { newVal ->
                            val clean = newVal.filter { it.isDigit() }
                            if (clean.isEmpty()) {
                                onDigitChanged(i, "")
                            } else {
                                onDigitChanged(i, clean.last().toString())
                                if (i < 5) {
                                    focusRequesters[i + 1].requestFocus()
                                }
                            }
                        },
                        singleLine = true,
                        cursorBrush = SolidColor(PureWhite),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = if (i < 5) ImeAction.Next else ImeAction.Done,
                        ),
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            color = PureWhite,
                            fontFamily = Exo2FontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            textAlign = TextAlign.Center,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequesters[i])
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown &&
                                    event.key == Key.Backspace &&
                                    digits[i].isEmpty() &&
                                    i > 0
                                ) {
                                    focusRequesters[i - 1].requestFocus()
                                    onDigitChanged(i - 1, "")
                                    true
                                } else {
                                    false
                                }
                            }
                            .testTag("pin_digit_$i"),
                    )
                }
            }
        }
    }
}

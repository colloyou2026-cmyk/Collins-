package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FormLevel
import com.example.ui.ActiveFlashcardSession
import com.example.ui.ActiveQuizSession
import com.example.ui.StudyDashboardState
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenContainer
import com.example.ui.theme.IncorrectRed
import com.example.ui.theme.IncorrectRedContainer
import com.example.ui.theme.OnParchment

@Composable
fun PracticeHubScreen(
    state: StudyDashboardState,
    activeQuiz: ActiveQuizSession?,
    activeFlashcards: ActiveFlashcardSession?,
    onStartQuiz: (FormLevel?) -> Unit,
    onSelectQuizOption: (Int) -> Unit,
    onSubmitQuizAnswer: () -> Unit,
    onNextQuizQuestion: () -> Unit,
    onCloseQuiz: () -> Unit,
    onStartFlashcards: (FormLevel?) -> Unit,
    onFlipFlashcard: () -> Unit,
    onRateFlashcard: (Boolean) -> Unit,
    onCloseFlashcards: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        activeQuiz != null -> {
            BackHandler(onBack = onCloseQuiz)
            ActiveQuizView(
                session = activeQuiz,
                onSelectOption = onSelectQuizOption,
                onSubmit = onSubmitQuizAnswer,
                onNext = onNextQuizQuestion,
                onClose = onCloseQuiz
            )
        }
        activeFlashcards != null -> {
            BackHandler(onBack = onCloseFlashcards)
            ActiveFlashcardsView(
                session = activeFlashcards,
                onFlip = onFlipFlashcard,
                onRate = onRateFlashcard,
                onClose = onCloseFlashcards
            )
        }
        else -> {
            PracticeOverview(
                state = state,
                onStartQuiz = onStartQuiz,
                onStartFlashcards = onStartFlashcards,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun PracticeOverview(
    state: StudyDashboardState,
    onStartQuiz: (FormLevel?) -> Unit,
    onStartFlashcards: (FormLevel?) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ElevatedCard(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_quiz_trophy_1796804384678),
                            contentDescription = "Study Lab flashcards and hourglass",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Exam & Flashcard Lab",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Mastered ${state.masteredFlashcardsCount} of ${state.totalFlashcards} flashcards • ${state.quizAttempts.size} exams completed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Practice Exams",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PracticeLaunchCard(
                        title = "Combined Form 3 & 4 Mock Exam",
                        subtitle = "10 mixed multiple-choice questions with detailed marking scheme explanations.",
                        icon = Icons.Outlined.Quiz,
                        buttonLabel = "Start Combined Quiz",
                        onClick = { onStartQuiz(null) },
                        testTag = "start_combined_quiz_button"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactDeckCard(
                            title = "Form 3 Quiz",
                            subtitle = "9 exam questions",
                            onClick = { onStartQuiz(FormLevel.FORM_THREE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_f3_quiz_button")
                        )
                        CompactDeckCard(
                            title = "Form 4 Quiz",
                            subtitle = "9 exam questions",
                            onClick = { onStartQuiz(FormLevel.FORM_FOUR) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_f4_quiz_button")
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Active Recall Flashcards",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PracticeLaunchCard(
                        title = "All Form 3 & 4 Flashcards",
                        subtitle = "Flip cards to test dates, treaties, constitutional facts, and liberation movements.",
                        icon = Icons.Outlined.Style,
                        buttonLabel = "Study Full Deck",
                        onClick = { onStartFlashcards(null) },
                        testTag = "start_all_flashcards_button"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactDeckCard(
                            title = "Form 3 Deck",
                            subtitle = "8 core cards",
                            onClick = { onStartFlashcards(FormLevel.FORM_THREE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_f3_flashcards_button")
                        )
                        CompactDeckCard(
                            title = "Form 4 Deck",
                            subtitle = "8 core cards",
                            onClick = { onStartFlashcards(FormLevel.FORM_FOUR) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_f4_flashcards_button")
                        )
                    }
                }
            }

            if (state.quizAttempts.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Quiz Scores",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                items(state.quizAttempts.take(5), key = { it.id }) { attempt ->
                    val pct = if (attempt.totalQuestions > 0) {
                        (attempt.score * 100) / attempt.totalQuestions
                    } else 0
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(attempt.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${attempt.formLabel} • ${attempt.score}/${attempt.totalQuestions} correct",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PracticeLaunchCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    buttonLabel: String,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(testTag)
            ) {
                Text(buttonLabel)
            }
        }
    }
}

@Composable
private fun CompactDeckCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .heightIn(min = 84.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveQuizView(
    session: ActiveQuizSession,
    onSelectOption: (Int) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(session.title, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_quiz_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit quiz")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (session.isFinished) {
                val pct = if (session.questions.isNotEmpty()) {
                    (session.correctCount * 100) / session.questions.size
                } else 0
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EmojiEvents,
                        contentDescription = "Quiz completed",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Exam Completed!",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${session.correctCount} / ${session.questions.size} ($pct%)",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your score has been saved to your local study history.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("finish_quiz_done_button")
                    ) {
                        Text("Back to Study Lab")
                    }
                }
            } else {
                val question = session.questions[session.currentIndex]
                val progress = (session.currentIndex + 1).toFloat() / session.questions.size.toFloat()

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Question ${session.currentIndex + 1} of ${session.questions.size}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "Score: ${session.correctCount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                        }
                    }

                    item {
                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }

                    question.options.forEachIndexed { idx, optionText ->
                        item(key = "${question.id}_opt_$idx") {
                            val isSelected = session.selectedOptionIndex == idx
                            val isCorrectOption = idx == question.correctIndex
                            val containerColor = when {
                                !session.isAnswerSubmitted && isSelected -> MaterialTheme.colorScheme.primaryContainer
                                session.isAnswerSubmitted && isCorrectOption -> CorrectGreenContainer
                                session.isAnswerSubmitted && isSelected && !isCorrectOption -> IncorrectRedContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerLowest
                            }
                            val borderColor = when {
                                !session.isAnswerSubmitted && isSelected -> MaterialTheme.colorScheme.primary
                                session.isAnswerSubmitted && isCorrectOption -> CorrectGreen
                                session.isAnswerSubmitted && isSelected && !isCorrectOption -> IncorrectRed
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }

                            val contentColor = when {
                                session.isAnswerSubmitted && (isCorrectOption || isSelected) -> OnParchment
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(
                                    containerColor = containerColor,
                                    contentColor = contentColor
                                ),
                                border = BorderStroke(if (isSelected || (session.isAnswerSubmitted && isCorrectOption)) 2.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .clickable(enabled = !session.isAnswerSubmitted) {
                                        onSelectOption(idx)
                                    }
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "${'A' + idx}.",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (session.isAnswerSubmitted && isCorrectOption) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = CorrectGreen)
                                    } else if (session.isAnswerSubmitted && isSelected && !isCorrectOption) {
                                        Icon(Icons.Default.Close, contentDescription = "Incorrect", tint = IncorrectRed)
                                    }
                                }
                            }
                        }
                    }

                    if (session.isAnswerSubmitted) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = MaterialTheme.shapes.large,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Marking Scheme Explanation",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = question.explanation,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    item {
                        if (!session.isAnswerSubmitted) {
                            Button(
                                onClick = onSubmit,
                                enabled = session.selectedOptionIndex != null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("submit_quiz_answer_button")
                            ) {
                                Text("Check Answer")
                            }
                        } else {
                            Button(
                                onClick = onNext,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("next_quiz_question_button")
                            ) {
                                Text(
                                    if (session.currentIndex + 1 >= session.questions.size) "Finish Exam"
                                    else "Next Question"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveFlashcardsView(
    session: ActiveFlashcardSession,
    onFlip: () -> Unit,
    onRate: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    var showHint by remember(session.currentIndex) { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(session.title, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_flashcards_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit flashcards")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (session.isFinished) {
                Column(
                    modifier = Modifier.widthIn(max = 520.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Deck finished",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(64.dp)
                    )
                    Text("Deck Review Complete!", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "You reviewed all ${session.cards.size} cards in this deck.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("finish_flashcards_done_button")
                    ) {
                        Text("Return to Study Lab")
                    }
                }
            } else {
                val card = session.cards[session.currentIndex]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Card ${session.currentIndex + 1} of ${session.cards.size} • ${card.formLevel.shortLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ElevatedCard(
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = if (session.isFlipped) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 260.dp)
                            .clickable(onClick = onFlip)
                            .testTag("flashcard_surface")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 260.dp)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedContent(
                                targetState = session.isFlipped,
                                label = "flashcard_flip"
                            ) { flipped ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = if (flipped) "ANSWER" else "QUESTION",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (flipped) card.back else card.front,
                                        style = if (flipped) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.headlineSmall,
                                        textAlign = TextAlign.Center
                                    )
                                    if (!flipped && showHint) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            Text(
                                                text = "Hint: ${card.hint}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = { showHint = !showHint },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("flashcard_hint_button")
                        ) {
                            Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showHint) "Hide Hint" else "Show Hint")
                        }
                        FilledTonalButton(
                            onClick = onFlip,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("flashcard_flip_button")
                        ) {
                            Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (session.isFlipped) "Show Question" else "Reveal Answer")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onRate(false) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("flashcard_review_again_button")
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Review Again")
                        }
                        Button(
                            onClick = { onRate(true) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("flashcard_mastered_button")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Got It")
                        }
                    }
                }
            }
        }
    }
}

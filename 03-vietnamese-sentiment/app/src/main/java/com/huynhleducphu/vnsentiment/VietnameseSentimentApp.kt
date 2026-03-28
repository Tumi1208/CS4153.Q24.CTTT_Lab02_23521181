package com.huynhleducphu.vnsentiment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage

private const val ROUTE_ANALYZER = "analyzer"
private const val ROUTE_COMPARE = "compare"

@Composable
fun VietnameseSentimentApp() {
    val navController = rememberNavController()
    val viewModel: SentimentViewModel = viewModel(factory = SentimentViewModel.factory())

    VietnameseSentimentTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_ANALYZER,
            ) {
                composable(ROUTE_ANALYZER) {
                    AnalyzerScreen(
                        viewModel = viewModel,
                        onOpenCompare = { navController.navigate(ROUTE_COMPARE) },
                    )
                }
                composable(ROUTE_COMPARE) {
                    CompareScreen(
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun AnalyzerScreen(
    viewModel: SentimentViewModel,
    onOpenCompare: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val result = uiState.result
    val resultColor = when (result?.label) {
        "Positive" -> Color(0xFF16B26B)
        "Negative" -> Color(0xFF9E2336)
        else -> Color(0xFFCF8C29)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Vietnamese Sentiment") },
                actions = {
                    IconButton(onClick = onOpenCompare) {
                        Icon(imageVector = Icons.Rounded.CompareArrows, contentDescription = "Compare")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFF5FBF5), Color(0xFFEAF1F9)),
                    ),
                )
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF12324A)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        AsyncImage(
                            model = R.drawable.ducphu_profile,
                            contentDescription = "Huỳnh Lê Đức Phú",
                            modifier = Modifier
                                .height(88.dp)
                                .width(88.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "PhoBERT-ready analyzer",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "This Android app is ready to call a PhoBERT-compatible API through Retrofit and still stays testable with a local fallback.",
                                color = Color(0xFFDCEBFF),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = uiState.status,
                            fontWeight = FontWeight.Bold,
                        )
                        OutlinedTextField(
                            value = uiState.sentence,
                            onValueChange = viewModel::onSentenceChanged,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Vietnamese sentence") },
                            placeholder = { Text("Ví dụ: Hôm nay mình rất vui vì app chạy mượt.") },
                            minLines = 3,
                        )
                        OutlinedTextField(
                            value = uiState.huggingFaceToken,
                            onValueChange = viewModel::onTokenChanged,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Hugging Face token (optional)") },
                            placeholder = { Text("Enter token for real PhoBERT inference") },
                            minLines = 1,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = viewModel::analyze,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16B26B)),
                            ) {
                                Icon(imageVector = Icons.Rounded.Analytics, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (uiState.isLoading) "Analyzing..." else "Analyze")
                            }
                            OutlinedButton(onClick = viewModel::clear) {
                                Text("Clear")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(resultColor.copy(alpha = 0.14f))
                                    .padding(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Psychology,
                                    contentDescription = null,
                                    tint = resultColor,
                                )
                            }
                            Text(
                                text = "Result",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }

                        if (result == null) {
                            Text("No result yet. Submit a sentence to see the sentiment label and confidence.")
                        } else {
                            Text(
                                text = result.label,
                                color = resultColor,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text("Confidence: ${result.confidencePercent}%")
                            Text("Provider: ${result.provider}")
                            Text(result.reason)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun CompareScreen(
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Compare with Lab 1") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        containerColor = Color(0xFFF4F7FB),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ComparisonCard(
                    title = "Lab 1 baseline",
                    body = "Your Lab 1 sentiment exercise can be treated as the baseline UX and result contract for comparison.",
                )
            }
            item {
                ComparisonCard(
                    title = "Lab 2 direction",
                    body = "This version is wired for PhoBERT-compatible inference through Retrofit. If no token is available yet, it still provides a fallback so the emulator flow remains testable.",
                )
            }
            item {
                ComparisonCard(
                    title = "Next real backend step",
                    body = "Replace the optional Hugging Face token flow with your own PhoBERT API endpoint once that backend is ready.",
                )
            }
        }
    }
}

@Composable
private fun ComparisonCard(
    title: String,
    body: String,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun VietnameseSentimentTheme(
    content: @Composable () -> Unit,
) {
    val colors = androidx.compose.material3.lightColorScheme(
        primary = Color(0xFF16B26B),
        secondary = Color(0xFF12324A),
        tertiary = Color(0xFFCF8C29),
        background = Color(0xFFF4F7FB),
        surface = Color.White,
        onPrimary = Color.White,
        onSurface = Color(0xFF142433),
    )

    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography,
        content = content,
    )
}

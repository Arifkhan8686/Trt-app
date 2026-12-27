package com.example.cartoon

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavySurface
import com.example.ui.theme.ProGold
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class CartoonScriptLine(
    val speakerName: String,
    val dialogue: String,
    val expression: CartoonExpression,
    val estimatedDurationMs: Long,
)

/**
 * Ready-made multi-speaker Hindi/Hinglish cartoon story scripts with matching background,
 * weather VFX, and lighting mood presets.
 */
enum class CartoonScriptPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val backgroundStyle: CartoonBackgroundStyle,
    val weatherFx: CartoonWeatherFx,
    val lightingMood: CartoonLightingMood,
    val transition: CartoonSceneTransition,
    val scriptText: String,
    val accentArgb: Long,
) {
    VILLAGE_COMEDY(
        id = "village_comedy",
        title = "Village Comedy",
        subtitle = "Raju & Chintu funny chai chat",
        backgroundStyle = CartoonBackgroundStyle.VILLAGE_HILLS,
        weatherFx = CartoonWeatherFx.SUNBEAMS,
        lightingMood = CartoonLightingMood.GOLDEN_HOUR,
        transition = CartoonSceneTransition.CIRCLE_IRIS,
        accentArgb = 0xFF4CAF50L,
        scriptText = """
            Raju: Arre Chintu! Aaj subah se neend nahi aa rahi?
            Chintu: (laugh) Haan bhai, murga mere sir pe baith gaya tha!
            Raju: (surprised) Kya baat kar raha hai! Chai pi aur has!
            Chintu: (happy) Wah bhai, teri chai sabse best hai!
        """.trimIndent(),
    ),
    DUKAAN_BARGAIN(
        id = "dukaan_bargain",
        title = "Dukaan Bargain",
        subtitle = "Customer vs Shopkeeper banter",
        backgroundStyle = CartoonBackgroundStyle.DUKAAN_SHOP,
        weatherFx = CartoonWeatherFx.NONE,
        lightingMood = CartoonLightingMood.NORMAL,
        transition = CartoonSceneTransition.SLIDE_CURTAIN,
        accentArgb = 0xFFF59E0BL,
        scriptText = """
            Customer: Bhaiyya, yeh aam kitne rupaye kilo hain?
            Shopkeeper: (happy) Sirf sau rupaye kilo, bilkul taza hain!
            Customer: (surprised) Arre itne mehnge! Pachas laga lo na!
            Shopkeeper: (laugh) Chalo chalo, dost ke liye assi rupaye!
        """.trimIndent(),
    ),
    GHOST_PRANK(
        id = "ghost_prank",
        title = "Ghost Night Prank",
        subtitle = "Spooky storm & funny reveal",
        backgroundStyle = CartoonBackgroundStyle.FOREST_JUNGLE,
        weatherFx = CartoonWeatherFx.LIGHTNING,
        lightingMood = CartoonLightingMood.HORROR_DARK,
        transition = CartoonSceneTransition.FADE_BLACK,
        accentArgb = 0xFFEF4444L,
        scriptText = """
            Bunty: (scared) Yaar yahan bahut andhera aur bijli chamak rahi hai!
            Raju: (scared) Peeche dekho... koi hawa mein ud raha hai!
            Chintu: (laugh) Daro mat! Main safed chadar pehen ke aaya tha!
            Bunty: (angry) Ruko abhi batata hoon tujhe!
        """.trimIndent(),
    ),
    RAINY_RESCUE(
        id = "rainy_rescue",
        title = "Rainy Day Story",
        subtitle = "Heavy rain friendship scene",
        backgroundStyle = CartoonBackgroundStyle.CITY_STREET,
        weatherFx = CartoonWeatherFx.RAIN,
        lightingMood = CartoonLightingMood.NIGHT_BLUE,
        transition = CartoonSceneTransition.FADE_BLACK,
        accentArgb = 0xFF38BDF8L,
        scriptText = """
            Meera: (sad) Oh no, meri chhatri toot gayi aur tez baarish hai!
            Aman: (happy) Chinta mat karo Meera, mere paas badi chhatri hai!
            Meera: (happy) Thank you Aman! Tum sach mein acche dost ho!
        """.trimIndent(),
    ),
    HOLI_RANG(
        id = "holi_rang",
        title = "Holi Celebration",
        subtitle = "Colorful festival party mood",
        backgroundStyle = CartoonBackgroundStyle.HOUSE_YARD,
        weatherFx = CartoonWeatherFx.CONFETTI_RANG,
        lightingMood = CartoonLightingMood.GOLDEN_HOUR,
        transition = CartoonSceneTransition.FLASH_WHITE,
        accentArgb = 0xFFF472B6L,
        scriptText = """
            Raju: (happy) Happy Holi sabko! Aaj sab pe rang lagega!
            Meera: (laugh) Bura na mano Holi hai, yeh lo gulal!
            Chintu: (surprised) Arre mujhe pehle hi poora neela kar diya!
        """.trimIndent(),
    ),
    SCHOOL_SURPRISE(
        id = "school_surprise",
        title = "School Surprise",
        subtitle = "Classroom quiz comedy moment",
        backgroundStyle = CartoonBackgroundStyle.CLASSROOM,
        weatherFx = CartoonWeatherFx.NONE,
        lightingMood = CartoonLightingMood.NORMAL,
        transition = CartoonSceneTransition.CIRCLE_IRIS,
        accentArgb = 0xFF00897BL,
        scriptText = """
            Teacher: Chintu, batao duniya ka sabse tez janwar kaun hai?
            Chintu: (thinking) Sir... jo homework chhod ke bhaag jaye!
            Teacher: (surprised) Kya? Poori class hass rahi hai!
            Chintu: (laugh) Mazaak tha sir, Cheetah sahi jawab hai!
        """.trimIndent(),
    ),
    HAUNTED_HAVELI(
        id = "haunted_haveli",
        title = "Haunted Haveli",
        subtitle = "Horror story inside spooky mansion",
        backgroundStyle = CartoonBackgroundStyle.HAUNTED_MANSION,
        weatherFx = CartoonWeatherFx.FOG_MIST,
        lightingMood = CartoonLightingMood.HORROR_DARK,
        transition = CartoonSceneTransition.FADE_BLACK,
        accentArgb = 0xFFEF4444L,
        scriptText = """
            Raju: (scared) Yeh purani haveli 50 saal se band padi hai!
            Chintu: (scared) Upar khidki mein dekho... koi humein dekh raha hai!
            Ghost: (angry) Kaun aaya hai meri haveli mein raat ke 12 baje?
            Raju: (scared) Bhaago Chintu! Yeh sach mein bhoot hai!
        """.trimIndent(),
    ),
    GRAVEYARD_MIDNIGHT(
        id = "graveyard_midnight",
        title = "Graveyard Night",
        subtitle = "Blood moon & lightning horror tale",
        backgroundStyle = CartoonBackgroundStyle.GRAVEYARD_NIGHT,
        weatherFx = CartoonWeatherFx.LIGHTNING,
        lightingMood = CartoonLightingMood.HORROR_DARK,
        transition = CartoonSceneTransition.CIRCLE_IRIS,
        accentArgb = 0xFFDC2626L,
        scriptText = """
            Aman: (scared) Iss kabristan se ajeeb awaazein aa rahi hain!
            Meera: (scared) Mera haath pakdo... chaand laal ho gaya hai!
            Witch: (angry) Aaj raat yahan se koi wapas nahi jayega!
            Aman: (surprised) Jaldi darwaze ki taraf bhaago!
        """.trimIndent(),
    ),
    SHADOW_HALLWAY(
        id = "shadow_hallway",
        title = "Dark Corridor",
        subtitle = "Flickering bulb mystery horror",
        backgroundStyle = CartoonBackgroundStyle.DARK_CORRIDOR,
        weatherFx = CartoonWeatherFx.FOG_MIST,
        lightingMood = CartoonLightingMood.NIGHT_BLUE,
        transition = CartoonSceneTransition.FLASH_WHITE,
        accentArgb = 0xFFB91C1CL,
        scriptText = """
            Bunty: (scared) Bulb baar baar band ho raha hai...
            Raju: (thinking) Peeche kisi ke kadmon ki awaaz aa rahi hai!
            Skeleton: (surprised) Tumne mera raasta kyun roka?
            Bunty: (scared) Bachao! Yahan se niklo!
        """.trimIndent(),
    );
}

/**
 * Parses natural `Speaker: (optional emotion) dialogue` scripts into timed CartoonScriptLine items.
 */
object CartoonScriptParser {

    private val emotionRegex = Regex("^\\(([^)]+)\\)\\s*")

    fun parse(rawScript: String): List<CartoonScriptLine> {
        val lines = rawScript.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (lines.isEmpty()) return emptyList()

        return lines.mapIndexed { idx, line ->
            val colonIdx = line.indexOf(':')
            val rawSpeaker: String
            val rawBody: String
            if (colonIdx in 1..28) {
                rawSpeaker = line.substring(0, colonIdx).trim()
                rawBody = line.substring(colonIdx + 1).trim()
            } else {
                rawSpeaker = if (idx % 2 == 0) "Hero" else "Friend"
                rawBody = line
            }

            val emotionMatch = emotionRegex.find(rawBody)
            val explicitTag = emotionMatch?.groupValues?.getOrNull(1)?.lowercase()?.trim().orEmpty()
            val cleanDialogue = if (emotionMatch != null) {
                rawBody.removeRange(emotionMatch.range).trim()
            } else {
                rawBody
            }.ifBlank { "..." }

            val expr = detectExpression(explicitTag, cleanDialogue)
            val wordCount = cleanDialogue.split(Regex("\\s+")).count { it.isNotBlank() }.coerceAtLeast(1)
            val durationMs = (1_600L + wordCount * 360L).coerceIn(2_000L, 6_000L)

            CartoonScriptLine(
                speakerName = rawSpeaker.ifBlank { "Character ${idx + 1}" },
                dialogue = cleanDialogue,
                expression = expr,
                estimatedDurationMs = durationMs,
            )
        }
    }

    private fun detectExpression(explicitTag: String, dialogue: String): CartoonExpression {
        val combined = "$explicitTag ${dialogue.lowercase()}"
        return when {
            explicitTag.contains("laugh") || explicitTag.contains("has") || combined.contains("haha") -> CartoonExpression.LAUGHING
            explicitTag.contains("angry") || explicitTag.contains("gussa") || explicitTag.contains("mad") -> CartoonExpression.ANGRY
            explicitTag.contains("scared") || explicitTag.contains("fear") || explicitTag.contains("dar") || combined.contains("bhoot") -> CartoonExpression.SCARED
            explicitTag.contains("cry") || explicitTag.contains("rona") -> CartoonExpression.CRYING
            explicitTag.contains("sad") || explicitTag.contains("dukhi") -> CartoonExpression.SAD
            explicitTag.contains("sleep") || explicitTag.contains("neend") -> CartoonExpression.SLEEPY
            explicitTag.contains("think") || explicitTag.contains("hmm") || dialogue.trimEnd().endsWith("?") -> CartoonExpression.THINKING
            explicitTag.contains("surpris") || explicitTag.contains("shock") || dialogue.contains("!") && explicitTag.isNotEmpty() -> CartoonExpression.SURPRISED
            explicitTag.contains("happy") || explicitTag.contains("khush") || explicitTag.contains("smile") -> CartoonExpression.HAPPY
            else -> CartoonExpression.TALKING
        }
    }
}

/**
 * Dedicated Story Script Studio Panel: converts multi-speaker dialogue scripts into a complete
 * animated 2D cartoon scene with positioned characters, sequenced speech bubbles, lip-sync talking
 * windows, expression keyframes, matching weather VFX, lighting mood, and optional TTS voiceover.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartoonScriptBuilderPanel(
    onBuildScene: (scriptText: String, preset: CartoonScriptPreset?, autoVoice: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedPreset by remember { mutableStateOf<CartoonScriptPreset?>(CartoonScriptPreset.VILLAGE_COMEDY) }
    var scriptText by remember { mutableStateOf(CartoonScriptPreset.VILLAGE_COMEDY.scriptText) }
    var autoGenerateVoice by remember { mutableStateOf(true) }

    val parsedLines = remember(scriptText) { CartoonScriptParser.parse(scriptText) }
    val uniqueSpeakers = remember(parsedLines) { parsedLines.map { it.speakerName }.distinct() }
    val totalDurationSec = remember(parsedLines) {
        (parsedLines.sumOf { it.estimatedDurationMs } + 600L) / 1000f
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cartoon_script_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Story Script → Auto Cartoon Builder",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
            Text(
                text = "Write lines as Speaker: (happy/angry/laugh/scared) dialogue",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }

        // Ready-made Hindi/Hinglish Story Script Presets
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cartoon_script_presets_row"),
        ) {
            items(CartoonScriptPreset.entries, key = { it.id }) { preset ->
                val isSelected = selectedPreset == preset
                val accent = Color(preset.accentArgb)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) accent.copy(alpha = 0.22f) else NavyCard,
                    border = BorderStroke(1.dp, if (isSelected) accent else NavyBorder),
                    modifier = Modifier
                        .width(152.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            selectedPreset = preset
                            scriptText = preset.scriptText
                        }
                        .testTag("cartoon_script_preset_${preset.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = preset.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) accent else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = preset.subtitle,
                            fontSize = 10.sp,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = scriptText,
            onValueChange = {
                scriptText = it
                selectedPreset = null
            },
            label = { Text("Cartoon Dialogue Script") },
            minLines = 4,
            maxLines = 8,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = NavySurface,
                unfocusedContainerColor = NavySurface,
                focusedBorderColor = ElectricBlueBright,
                unfocusedBorderColor = NavyBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedLabelColor = ElectricCyan,
                unfocusedLabelColor = TextSecondary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cartoon_script_input"),
        )

        // Parsed summary chips
        if (parsedLines.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NavySurface,
                border = BorderStroke(1.dp, NavyBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${parsedLines.size} Lines · ${uniqueSpeakers.size} Speakers · ~${String.format(java.util.Locale.US, "%.1f", totalDurationSec)}s",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ProGold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        parsedLines.take(6).forEach { line ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ElectricBlueContainer.copy(alpha = 0.7f),
                            ) {
                                Text(
                                    text = "${line.expression.badge} ${line.speakerName}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Auto Voiceover toggle
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = NavyCard,
            border = BorderStroke(1.dp, NavyBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = StatusEmerald, modifier = Modifier.size(18.dp))
                    Column {
                        Text("Auto Text-to-Audio Voiceover", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Generates synced lip-sync speech tracks", fontSize = 10.sp, color = TextMuted)
                    }
                }
                Switch(
                    checked = autoGenerateVoice,
                    onCheckedChange = { autoGenerateVoice = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NavyCard,
                        checkedTrackColor = StatusEmerald,
                    ),
                    modifier = Modifier.testTag("cartoon_script_voice_toggle"),
                )
            }
        }

        Button(
            onClick = {
                if (parsedLines.isNotEmpty()) {
                    onBuildScene(scriptText, selectedPreset, autoGenerateVoice)
                }
            },
            enabled = parsedLines.isNotEmpty(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("cartoon_script_build_button"),
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Build Animated Scene from Script", fontWeight = FontWeight.Bold)
        }
    }
}
